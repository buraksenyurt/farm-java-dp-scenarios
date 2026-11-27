package com.buraksenyurt.training.dp.command.end;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.buraksenyurt.training.dp.command.common.GameBoard;
import com.buraksenyurt.training.dp.command.common.Position;

class CommandHistoryTest {

    private final GameBoard board = createBoard();
    private final CommandHistory history = new CommandHistory();

    @Test
    void everyMoveCanBeUndoneNotJustTheLastOne() {
        history.execute(new MoveUnitCommand(board, "Knight", 2, 0));
        history.execute(new AttackCommand(board, "Knight", "Orc", 35));

        assertTrue(history.undo());
        assertTrue(history.undo());
        assertFalse(history.undo());

        assertEquals(new Position(0, 0), board.positionOf("Knight"));
        assertEquals(80, board.hpOf("Orc"));
    }

    @Test
    void redoReappliesUndoneMoves() {
        history.execute(new MoveUnitCommand(board, "Knight", 2, 0));
        history.execute(new AttackCommand(board, "Knight", "Orc", 35));
        history.undo();
        history.undo();

        history.redo();
        history.redo();

        assertEquals(new Position(2, 0), board.positionOf("Knight"));
        assertEquals(45, board.hpOf("Orc"));
    }

    @Test
    void newMoveAfterUndoClearsRedoHistory() {
        history.execute(new MoveUnitCommand(board, "Knight", 2, 0));
        history.undo();

        history.execute(new MoveUnitCommand(board, "Knight", 0, 1));

        assertFalse(history.redo());
        assertEquals(new Position(0, 1), board.positionOf("Knight"));
    }

    // Aynı nesne iki kez çalıştırılsaydı ikinci çalıştırma ilk hamlenin "önceki konum" kaydını ezerdi:
    // 0 -> 2 -> 4 hareketinden sonra iki undo birimi 0'a değil 2'ye götürürdü.
    @Test
    void sameCommandObjectCannotBeExecutedTwice() {
        MoveUnitCommand move = new MoveUnitCommand(board, "Knight", 2, 0);
        history.execute(move);

        assertThrows(IllegalArgumentException.class, () -> history.execute(move));
        assertEquals(new Position(2, 0), board.positionOf("Knight"));

        assertTrue(history.undo());
        assertFalse(history.undo());
        assertEquals(new Position(0, 0), board.positionOf("Knight"));
    }

    // Değer eşitliği tanımlayan (record) komutlar: eşit değerli iki ayrı nesne iki ayrı hamledir.
    @Test
    void equalButDistinctCommandsAreBothAccepted() {
        history.execute(new Nudge(board, "Knight"));
        history.execute(new Nudge(board, "Knight"));
        assertEquals(new Position(2, 0), board.positionOf("Knight"));

        assertTrue(history.undo());
        assertEquals(new Position(1, 0), board.positionOf("Knight"));
        assertTrue(history.undo());
        assertEquals(new Position(0, 0), board.positionOf("Knight"));
    }

    // Birimi bir kare sağa iten, değer eşitliğine sahip basit bir komut.
    private record Nudge(GameBoard board, String unit) implements Command {
        @Override
        public void execute() {
            board.moveTo(unit, board.positionOf(unit).translate(1, 0));
        }

        @Override
        public void undo() {
            board.moveTo(unit, board.positionOf(unit).translate(-1, 0));
        }

        @Override
        public String description() {
            return unit + " bir kare ilerledi";
        }
    }

    // Geri alınmış bir komut yeniden çalıştırılabilir; geri alma kaydı yeniden alınır.
    @Test
    void undoneCommandCanBeExecutedAgain() {
        MoveUnitCommand move = new MoveUnitCommand(board, "Knight", 2, 0);
        history.execute(move);
        history.undo();

        history.execute(move);
        history.undo();

        assertEquals(new Position(0, 0), board.positionOf("Knight"));
    }

    // undo sırasında hata veren komut geçmişten düşmez; tekrar denenebilir.
    @Test
    void failedUndoKeepsCommandInHistory() {
        int[] failuresLeft = {1};
        Command flaky = new Command() {
            @Override
            public void execute() {
            }

            @Override
            public void undo() {
                if (failuresLeft[0]-- > 0) {
                    throw new IllegalStateException("Sunucuya ulaşılamadı");
                }
            }

            @Override
            public String description() {
                return "Kaydedilen hamle";
            }
        };
        history.execute(flaky);

        assertThrows(IllegalStateException.class, history::undo);
        assertEquals(List.of("Kaydedilen hamle"), history.log());

        assertTrue(history.undo());
        assertEquals(List.of(), history.log());
        assertTrue(history.redo());
    }

    // redo sırasında hata veren komut redo yığınında kalır.
    @Test
    void failedRedoKeepsCommandForRetry() {
        int[] executions = {0};
        Command flaky = new Command() {
            @Override
            public void execute() {
                executions[0]++;
                if (executions[0] == 2) {
                    throw new IllegalStateException("Geçici hata");
                }
            }

            @Override
            public void undo() {
            }

            @Override
            public String description() {
                return "Kaydedilen hamle";
            }
        };
        history.execute(flaky);
        history.undo();

        assertThrows(IllegalStateException.class, history::redo);
        assertTrue(history.redo());
        assertEquals(List.of("Kaydedilen hamle"), history.log());
    }

    // Can 0'ın altına düşmediği için "hasarı geri ekle" yaklaşımı burada 35 üretirdi.
    @Test
    void undoRestoresExactHpEvenAfterOverkill() {
        board.setHp("Orc", 20);
        history.execute(new AttackCommand(board, "Knight", "Orc", 35));
        assertEquals(0, board.hpOf("Orc"));

        history.undo();

        assertEquals(20, board.hpOf("Orc"));
    }

    // Yeni bir hamle türü CommandHistory değişmeden eklenebilir.
    @Test
    void newCommandTypeWorksWithoutChangingHistory() {
        Command heal = new Command() {
            private int before;

            @Override
            public void execute() {
                before = board.hpOf("Knight");
                board.setHp("Knight", before + 20);
            }

            @Override
            public void undo() {
                board.setHp("Knight", before);
            }

            @Override
            public String description() {
                return "Knight iyileşti";
            }
        };

        history.execute(heal);
        assertEquals(120, board.hpOf("Knight"));
        assertEquals(List.of("Knight iyileşti"), history.log());

        history.undo();
        assertEquals(100, board.hpOf("Knight"));
    }

    private static GameBoard createBoard() {
        GameBoard board = new GameBoard();
        board.addUnit("Knight", new Position(0, 0), 100);
        board.addUnit("Orc", new Position(3, 0), 80);
        return board;
    }
}
