package com.buraksenyurt.training.dp.command.end;

import com.buraksenyurt.training.dp.command.common.GameBoard;
import com.buraksenyurt.training.dp.command.common.Position;

public class MoveUnitCommand implements Command {

    private final GameBoard board;
    private final String unit;
    private final int dx;
    private final int dy;
    private Position previous;

    public MoveUnitCommand(GameBoard board, String unit, int dx, int dy) {
        this.board = board;
        this.unit = unit;
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void execute() {
        previous = board.positionOf(unit);
        board.moveTo(unit, previous.translate(dx, dy));
    }

    // Yapılışı ve geri alınışı aynı sınıfta, yan yana.
    @Override
    public void undo() {
        board.moveTo(unit, previous);
    }

    @Override
    public String description() {
        return "%s (%+d,%+d) hareket etti".formatted(unit, dx, dy);
    }
}
