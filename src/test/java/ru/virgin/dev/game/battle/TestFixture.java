package ru.virgin.dev.game.battle;

import ru.virgin.dev.game.domain.Stats;
import ru.virgin.dev.game.domain.entity.Enemy;
import ru.virgin.dev.game.domain.entity.EnemyFactory;
import ru.virgin.dev.game.domain.entity.Player;
import ru.virgin.dev.game.domain.enums.EnemyType;
import ru.virgin.dev.game.domain.enums.Perk;
import ru.virgin.dev.game.domain.enums.PlayerClass;
import ru.virgin.dev.game.domain.enums.Weapon;

final class TestFixtures {

    static Player playerWith(PlayerClass pc, int str, int agi, int vit, Weapon weapon, Perk... extraPerks) {
        Player p = new Player("P", new Stats(str, agi, vit), pc);
        if (weapon != null) p.setWeapon(weapon);
        if (extraPerks != null) {
            for (Perk perk : extraPerks) {
                if (perk != null) p.getActivePerks().add(perk);
            }
        }
        return p;
    }

    static Enemy enemyOf(EnemyType type) {
        return EnemyFactory.create(type, 1);
    }

    static BattleState statePlayerTurns(int playerTurns) {
        BattleState st = new BattleState();
        st.playerTurns = playerTurns;
        return st;
    }

    static BattleState stateEnemyTurns(int enemyTurns) {
        BattleState st = new BattleState();
        st.playersTurn = false;
        st.enemyTurns = enemyTurns;
        return st;
    }
}
