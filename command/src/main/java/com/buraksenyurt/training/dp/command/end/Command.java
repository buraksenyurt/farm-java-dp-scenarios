package com.buraksenyurt.training.dp.command.end;

/*
    Command: Bir işlemi (ve onu geri almak için gereken bilgiyi) nesne haline getirir.

    İşlem nesne olunca; bir listeye konabilir, geri alınabilir, yinelenebilir,
    sıraya (queue) atılabilir, loglanabilir ya da daha sonra tekrar oynatılabilir.

    Oyun dışındaki karşılıkları:
      - Metin / çizim editörlerinde Ctrl+Z, Ctrl+Y
      - İş kuyrukları ve zamanlanmış görevler (Runnable aslında undo'suz bir Command'dir)
      - CQRS'teki "command" nesneleri ve MediatR IRequest handler'ları (C#)
      - Saga'lardaki telafi (compensation) adımları: undo'nun dağıtık sistemdeki karşılığı
 */
public interface Command {

    void execute();

    void undo();

    String description();
}
