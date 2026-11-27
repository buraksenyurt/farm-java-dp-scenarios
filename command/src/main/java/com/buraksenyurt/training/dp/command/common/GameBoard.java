package com.buraksenyurt.training.dp.command.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/*
    Sıra tabanlı bir strateji oyununun tahtası (receiver).
    Birimlerin konumunu ve can puanını tutar; geri alma / yineleme hakkında hiçbir şey bilmez.
 */
public class GameBoard {

    private final Map<String, Position> positions = new LinkedHashMap<>();
    private final Map<String, Integer> healthPoints = new LinkedHashMap<>();

    public void addUnit(String name, Position position, int hp) {
        positions.put(name, position);
        healthPoints.put(name, hp);
    }

    public Position positionOf(String unit) {
        return positions.get(unit);
    }

    public void moveTo(String unit, Position position) {
        positions.put(unit, position);
    }

    public int hpOf(String unit) {
        return healthPoints.get(unit);
    }

    public void setHp(String unit, int hp) {
        healthPoints.put(unit, Math.max(0, hp));
    }

    @Override
    public String toString() {
        return positions.keySet().stream()
                .map(unit -> "%s@(%d,%d) hp=%d".formatted(
                        unit, positions.get(unit).x(), positions.get(unit).y(), healthPoints.get(unit)))
                .collect(Collectors.joining(" | "));
    }
}
