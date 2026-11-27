package com.buraksenyurt.training.dp.command.begin;

import com.buraksenyurt.training.dp.command.common.GameBoard;
import com.buraksenyurt.training.dp.command.common.Position;

public class Main {

    public static void main(String[] args) {
        System.out.println("Command öncesi: undo, 'son işlem' alanları ve if-else ile yapılıyor.");
        System.out.println("GameController sınıfını inceleyin...");
        System.out.println();

        GameBoard board = new GameBoard();
        board.addUnit("Knight", new Position(0, 0), 100);
        board.addUnit("Orc", new Position(3, 0), 80);
        GameController controller = new GameController(board);
        System.out.println("Başlangıç      : " + board);

        controller.move("Knight", 2, 0);
        controller.attack("Knight", "Orc", 35);
        System.out.println("Hamleler sonrası: " + board);

        System.out.println("1. undo (" + controller.undo() + ")  : " + board);
        // İkinci undo hareketi geri almalıydı ama tek seviyelik hafıza yüzünden hiçbir şey olmuyor.
        System.out.println("2. undo (" + controller.undo() + ") : " + board);
    }
}
