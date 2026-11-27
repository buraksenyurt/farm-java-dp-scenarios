package com.buraksenyurt.training.dp.command.end;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/*
    Invoker: Komutları çalıştırır ve geçmişini tutar.
    Hangi komutun ne yaptığını bilmez; yalnızca execute / undo çağırır.
    Bu yüzden yeni bir komut türü eklendiğinde bu sınıf değişmez.
 */
public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void execute(Command command) {
        // Komut nesnesi geri alma bilgisini (ör. önceki konum) kendi alanında tutar.
        // Aynı nesne yığında iki kez bulunursa ikinci çalıştırma ilkinin kaydını ezer ve
        // undo yanlış konuma döner. Bu yüzden her hamle için yeni bir komut nesnesi gerekir.
        // Karşılaştırma referansla (==) yapılır, equals ile değil: değer eşitliği tanımlayan bir komut
        // (ör. record) için eşit değerli iki ayrı hamle de kabul edilmeli.
        if (isAlreadyApplied(command)) {
            throw new IllegalArgumentException(
                    "Bu komut nesnesi zaten uygulanmış durumda; her hamle için yeni bir komut oluşturun: "
                            + command.description());
        }
        command.execute();
        undoStack.push(command);
        // Yeni bir hamle yapıldığında "gelecek" geçersiz olur (editörlerdeki davranışla aynı).
        redoStack.clear();
    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        // Önce peek: komut hata fırlatırsa yığında kalır ve tekrar denenebilir.
        // Önce pop yapılsaydı başarısız bir undo, hamleyi geçmişten sessizce silerdi.
        Command command = undoStack.peek();
        command.undo();
        undoStack.pop();
        redoStack.push(command);
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        Command command = redoStack.peek();
        command.execute();
        redoStack.pop();
        undoStack.push(command);
        return true;
    }

    // Yapılan hamlelerin kaydı (en eskiden en yeniye): replay ya da savaş günlüğü için.
    public List<String> log() {
        return undoStack.reversed().stream().map(Command::description).toList();
    }

    private boolean isAlreadyApplied(Command command) {
        return undoStack.stream().anyMatch(applied -> applied == command);
    }
}
