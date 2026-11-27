package com.buraksenyurt.training.dp.command.end;

import com.buraksenyurt.training.dp.command.common.GameBoard;
import com.buraksenyurt.training.dp.command.common.Position;

/*
    Command sonrası: her hamle, kendini geri almayı da bilen bir nesne.

    Fark nedir? begin paketinde yalnızca son hamle geri alınabiliyordu ve redo yoktu.
    Burada sınırsız undo / redo var ve CommandHistory hamle türlerini hiç tanımıyor.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Command sonrası: her hamle kendini geri almayı bilen bir nesne.");
        System.out.println();

        GameBoard board = new GameBoard();
        board.addUnit("Knight", new Position(0, 0), 100);
        board.addUnit("Orc", new Position(3, 0), 80);
        CommandHistory history = new CommandHistory();
        System.out.println("Başlangıç       : " + board);

        history.execute(new MoveUnitCommand(board, "Knight", 2, 0));
        history.execute(new AttackCommand(board, "Knight", "Orc", 35));
        System.out.println("Hamleler sonrası: " + board);
        System.out.println("Günlük          : " + history.log());

        history.undo();
        System.out.println("1. undo         : " + board);
        history.undo();
        System.out.println("2. undo         : " + board);

        history.redo();
        history.redo();
        System.out.println("2 x redo        : " + board);
    }
}
