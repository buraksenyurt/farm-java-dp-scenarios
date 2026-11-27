package com.buraksenyurt.training.dp.command.begin;

import com.buraksenyurt.training.dp.command.common.GameBoard;
import com.buraksenyurt.training.dp.command.common.Position;

/*
    Sorun: Geri alma (undo) desteği, "son yapılan işlem neydi?" bilgisini
    bir avuç alanda tutup if-else ile tersine çevirerek sağlanmaya çalışılmış.

    - Yalnızca son hamle geri alınabiliyor; ikinci undo çağrısı hiçbir şey yapmıyor.
    - Redo (yineleme) yok; eklemek için bir avuç alan ve bir if-else bloğu daha gerekir.
    - Her yeni hamle türü (ör. iyileştirme, büyü) için yeni "last..." alanları ve
      undo metoduna yeni bir dal eklenmeli. Alanların çoğu çoğu zaman anlamsız (null / 0).
    - Hamlenin yapılışı ile geri alınışı farklı metotlarda; biri değişip diğeri unutulabilir.
    - Hamleler nesne olmadığı için kaydedilemez, tekrar oynatılamaz (replay), ağ üzerinden gönderilemez.
 */
public class GameController {

    private final GameBoard board;

    private String lastAction;
    private String lastUnit;
    private Position lastPosition;
    private String lastTarget;
    private int lastTargetHp;

    public GameController(GameBoard board) {
        this.board = board;
    }

    public void move(String unit, int dx, int dy) {
        lastAction = "MOVE";
        lastUnit = unit;
        lastPosition = board.positionOf(unit);
        board.moveTo(unit, lastPosition.translate(dx, dy));
    }

    public void attack(String attacker, String target, int damage) {
        lastAction = "ATTACK";
        lastUnit = attacker;
        lastTarget = target;
        lastTargetHp = board.hpOf(target);
        board.setHp(target, lastTargetHp - damage);
    }

    public boolean undo() {
        if (lastAction == null) {
            return false;
        }
        if (lastAction.equals("MOVE")) {
            board.moveTo(lastUnit, lastPosition);
        } else if (lastAction.equals("ATTACK")) {
            board.setHp(lastTarget, lastTargetHp);
        }
        lastAction = null;
        return true;
    }
}
