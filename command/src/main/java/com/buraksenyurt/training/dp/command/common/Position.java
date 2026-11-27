package com.buraksenyurt.training.dp.command.common;

public record Position(int x, int y) {

    public Position translate(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }
}
