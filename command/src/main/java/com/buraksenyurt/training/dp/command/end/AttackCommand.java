package com.buraksenyurt.training.dp.command.end;

import com.buraksenyurt.training.dp.command.common.GameBoard;

public class AttackCommand implements Command {

    private final GameBoard board;
    private final String attacker;
    private final String target;
    private final int damage;
    private int targetHpBefore;

    public AttackCommand(GameBoard board, String attacker, String target, int damage) {
        this.board = board;
        this.attacker = attacker;
        this.target = target;
        this.damage = damage;
    }

    @Override
    public void execute() {
        targetHpBefore = board.hpOf(target);
        board.setHp(target, targetHpBefore - damage);
    }

    // "damage kadar geri ekle" demek yerine önceki değeri saklıyoruz:
    // can 0'ın altına düşmediği için (ör. 20 can, 35 hasar) geri ekleme yanlış sonuç verirdi.
    @Override
    public void undo() {
        board.setHp(target, targetHpBefore);
    }

    @Override
    public String description() {
        return "%s, %s birimine %d hasar verdi".formatted(attacker, target, damage);
    }
}
