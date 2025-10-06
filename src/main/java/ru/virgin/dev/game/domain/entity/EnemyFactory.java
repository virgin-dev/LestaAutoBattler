package ru.virgin.dev.game.domain.entity;

import ru.virgin.dev.game.domain.Stats;
import ru.virgin.dev.game.domain.enums.EnemyType;

public final class EnemyFactory {
    private EnemyFactory() {}

    public static Enemy create(EnemyType enemyType, int level) {
        Stats stats = enemyType.newStats();
        int maxHp = enemyType.getBaseHp() + stats.getStamina();
        int baseDamage = enemyType.getBaseDamage();
        return new Enemy(enemyType.getname(), stats, level, maxHp, baseDamage, enemyType.getTrait(), enemyType.getDrop());
    }

    public static Enemy create(EnemyType enemyType) {
        return create(enemyType, 1);
    }
}
