package ru.virgin.dev.game.battle;

import org.junit.jupiter.api.Test;
import ru.virgin.dev.game.domain.entity.Enemy;
import ru.virgin.dev.game.domain.entity.Player;
import ru.virgin.dev.game.domain.enums.EnemyType;
import ru.virgin.dev.game.domain.enums.Perk;
import ru.virgin.dev.game.domain.enums.PlayerClass;
import ru.virgin.dev.game.domain.enums.Weapon;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BattleEnginePerksTest {

    @Test
    void playerBaseDamage_isWeaponPlusStrength() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 2, 1, 1, Weapon.SWORD);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GOBLIN);
        int dmg = BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(1));
        assertEquals(5, dmg);
    }

    @Test
    void enemyBaseDamage_isBaseTypePlusStrength() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 2, 1, 1, Weapon.SWORD);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GOBLIN);
        int dmg = BattleEngine.damageEnemyToPlayer(e, p, new BattleState());
        assertEquals(3, dmg);
    }

    @Test
    void impulseToAction_doublesWeaponPart_onPlayersFirstTurnOnly() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 2, 1, 1, Weapon.SWORD);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GOBLIN);

        int dmgFirst = BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(0));
        assertEquals(8, dmgFirst);

        int dmgSecond = BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(1));
        assertEquals(5, dmgSecond);
    }

    @Test
    void sneakAttack_playerGetsPlusOne_whenAgiHigherThanTarget() {
        Player p = TestFixtures.playerWith(PlayerClass.ROGUE, 2, 3, 1, Weapon.DAGGER);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GOBLIN);
        int dmg = BattleEngine.damagePlayerToEnemy(p, e, new BattleState());
        assertEquals(5, dmg);
    }

    @Test
    void rage_givesPlus2FirstThreePlayerTurns_thenMinus1() {
        Player p = TestFixtures.playerWith(PlayerClass.BARBARIAN, 2, 1, 1, Weapon.CLUB);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GOBLIN);

        assertEquals(7, BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(0)));
        assertEquals(7, BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(1)));
        assertEquals(7, BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(2)));

        assertEquals(4, BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(3)));
    }

    @Test
    void dragon_addsPlus3EveryThirdEnemyAttack() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 2, 3, 1, Weapon.SWORD);
        Enemy e  = TestFixtures.enemyOf(EnemyType.DRAGON);

        assertEquals(7, BattleEngine.damageEnemyToPlayer(e, p, TestFixtures.stateEnemyTurns(0)));
        assertEquals(7, BattleEngine.damageEnemyToPlayer(e, p, TestFixtures.stateEnemyTurns(1)));

        assertEquals(10, BattleEngine.damageEnemyToPlayer(e, p, TestFixtures.stateEnemyTurns(2)));
    }

    @Test
    void enemySneakAttack_worksWhenEnemyAgiHigher() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 2, 1, 1, Weapon.SWORD);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GHOST);
        int dmg = BattleEngine.damageEnemyToPlayer(e, p, new BattleState());
        assertEquals(5, dmg);
    }

    @Test
    void stoneSkin_reducesByTargetsStamina_forEnemyAsTarget() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 2, 3, 1, Weapon.SWORD);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GOLEM);
        int dmg = BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(1));
        assertEquals(2, dmg);
    }


    @Test
    void stoneSkin_reducesByTargetsStamina_forPlayerAsTarget() {
        Player p = TestFixtures.playerWith(PlayerClass.BARBARIAN, 2, 1, 3, Weapon.CLUB);
        p.getActivePerks().add(Perk.STONE_SKIN);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GOBLIN);
        int dmg = BattleEngine.damageEnemyToPlayer(e, p, new BattleState());
        assertEquals(0, dmg);
    }

    @Test
    void shield_reducesThree_ifPlayersStrengthHigherThanEnemy() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 3, 1, 1, Weapon.SWORD);
        p.getActivePerks().add(Perk.SHIELD);
        Enemy e  = TestFixtures.enemyOf(EnemyType.GOBLIN);
        int dmg = BattleEngine.damageEnemyToPlayer(e, p, new BattleState());
        assertEquals(0, dmg);
    }

    @Test
    void slime_nullifiesWeaponPart_forChoppingWeapons() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 3, 3, 1, Weapon.SWORD);
        Enemy e  = TestFixtures.enemyOf(EnemyType.SLIME);
        int dmg = BattleEngine.damagePlayerToEnemy(p, e, new BattleState());
        assertEquals(3, dmg);
    }

    @Test
    void skeleton_doublesWeaponPart_forCrushingWeapons() {
        Player p = TestFixtures.playerWith(PlayerClass.WARRIOR, 2, 1, 1, Weapon.CLUB);
        Enemy e  = TestFixtures.enemyOf(EnemyType.SKELETON);
        int dmg = BattleEngine.damagePlayerToEnemy(p, e, TestFixtures.statePlayerTurns(1));
        assertEquals(8, dmg);
    }


    @Test
    void poisonTick_dealsStacksAsDamage() {
        Player p = TestFixtures.playerWith(PlayerClass.ROGUE, 1, 3, 1, Weapon.DAGGER);
        int hpBefore = p.getCurrentHp();
        BattleEngine.applyPoisonTick(p, 3);
        assertEquals(hpBefore - 3, p.getCurrentHp());
    }
}
