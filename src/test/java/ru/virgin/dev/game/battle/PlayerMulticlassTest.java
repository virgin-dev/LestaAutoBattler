package ru.virgin.dev.game.battle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import ru.virgin.dev.game.domain.Stats;
import ru.virgin.dev.game.domain.entity.Player;
import ru.virgin.dev.game.domain.enums.Perk;
import ru.virgin.dev.game.domain.enums.PlayerClass;
import ru.virgin.dev.game.domain.enums.Weapon;

class PlayerMulticlassTest {

    @Test
    void initialState_hasLevel1InStartingClass_andPerkAtLvl1_andCorrectHp() {
        Player p = new Player("P", new Stats(2, 2, 2), PlayerClass.ROGUE);

        assertEquals(1, p.getLevel());
        assertEquals(1, p.getLevelIn(PlayerClass.ROGUE));
        assertEquals(0, p.getLevelIn(PlayerClass.WARRIOR));
        assertEquals(0, p.getLevelIn(PlayerClass.BARBARIAN));

        assertTrue(p.getActivePerks().contains(Perk.SNEAK_ATTACK));

        assertEquals(Weapon.DAGGER, p.getCurrentWeapon());

        assertEquals(6, p.getMaxHp());
        assertEquals(6, p.getCurrentHp());
    }

    @Test
    void multiclass_addsClassLevelAndPerkOrStatBonus_andRecalculatesHp() {
        Player p = new Player("P", new Stats(2, 2, 2), PlayerClass.ROGUE);

        p.gainLevel(PlayerClass.WARRIOR);
        assertEquals(2, p.getLevel());
        assertEquals(1, p.getLevelIn(PlayerClass.ROGUE));
        assertEquals(1, p.getLevelIn(PlayerClass.WARRIOR));
        assertTrue(p.getActivePerks().contains(Perk.IMPULSE_TO_ACTION));

        assertEquals(11, p.getMaxHp());
        assertEquals(11, p.getCurrentHp());

        int agiBefore = p.getStats().getAgility();
        p.gainLevel(PlayerClass.ROGUE);
        assertEquals(3, p.getLevel());
        assertEquals(2, p.getLevelIn(PlayerClass.ROGUE));
        assertEquals(1, p.getLevelIn(PlayerClass.WARRIOR));
        assertEquals(agiBefore + 1, p.getStats().getAgility());

        assertEquals(15, p.getMaxHp());
        assertEquals(15, p.getCurrentHp());
    }

    @Test
    void capAtThreeTotalLevels_healsButDoesNotIncreaseLevelsOrHp() {
        Player p = new Player("P", new Stats(2, 2, 2), PlayerClass.ROGUE);
        p.gainLevel(PlayerClass.WARRIOR);
        p.gainLevel(PlayerClass.ROGUE);
        assertEquals(3, p.getLevel());
        int hpBefore = p.getMaxHp();

        p.gainLevel(PlayerClass.BARBARIAN);

        assertEquals(3, p.getLevel());
        assertEquals(hpBefore, p.getMaxHp());
        assertEquals(p.getMaxHp(), p.getCurrentHp());
    }

    @Test
    void barbarianLevel3_givesStaminaPlusOne_andHpGrowsFromStaminaAndHpPerLevel() {
        Player p = new Player("B", new Stats(2, 1, 2), PlayerClass.BARBARIAN);

        p.gainLevel(PlayerClass.BARBARIAN);
        assertTrue(p.getActivePerks().contains(Perk.RAGE));
        assertTrue(p.getActivePerks().contains(Perk.STONE_SKIN));
        assertEquals(14, p.getMaxHp());

        int vitBefore = p.getStats().getStamina();
        p.gainLevel(PlayerClass.BARBARIAN);
        assertEquals(vitBefore + 1, p.getStats().getStamina());

        assertEquals(21, p.getMaxHp());
        assertEquals(21, p.getCurrentHp());
    }

    @Test
    void warriorLevel3_givesStrengthPlusOne_andCorrectHp() {
        Player p = new Player("W", new Stats(2, 1, 2), PlayerClass.WARRIOR);

        p.gainLevel(PlayerClass.WARRIOR);
        assertTrue(p.getActivePerks().contains(Perk.IMPULSE_TO_ACTION));
        assertTrue(p.getActivePerks().contains(Perk.SHIELD));
        assertEquals(12, p.getMaxHp());

        int strBefore = p.getStats().getStrenght();
        p.gainLevel(PlayerClass.WARRIOR);
        assertEquals(strBefore + 1, p.getStats().getStrenght());

        assertEquals(17, p.getMaxHp());
        assertEquals(17, p.getCurrentHp());
    }

    @Test
    void rogueLevel2_givesAgilityPlusOne_andCorrectHp() {
        Player p = new Player("R", new Stats(2, 2, 2), PlayerClass.ROGUE);

        int agiBefore = p.getStats().getAgility();
        p.gainLevel(PlayerClass.ROGUE);
        assertEquals(agiBefore + 1, p.getStats().getAgility());

        assertTrue(p.getActivePerks().contains(Perk.SNEAK_ATTACK));
        assertFalse(p.getActivePerks().contains(Perk.POISON));

        assertEquals(10, p.getMaxHp());
    }
}
