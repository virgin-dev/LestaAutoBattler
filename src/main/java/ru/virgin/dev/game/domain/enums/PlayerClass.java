package ru.virgin.dev.game.domain.enums;

import java.util.Arrays;

public enum PlayerClass {
    ROGUE("Разбойник", 4, Weapon.DAGGER, new Perk[]{Perk.SNEAK_ATTACK, null, Perk.POISON}, StatBonus.AGILITY),
    WARRIOR("Воин", 5, Weapon.SWORD, new Perk[]{Perk.IMPULSE_TO_ACTION, Perk.SHIELD, null}, StatBonus.STRENGHT),
    BARBARIAN("Варвар", 6, Weapon.CLUB, new Perk[]{Perk.RAGE, Perk.STONE_SKIN, null}, StatBonus.STAMINA);

    private final String name;
    private final int hpPerLevel;
    private final Weapon startedWeapon;
    private final Perk[] pearksByLevel;
    private final StatBonus statBonuses;

    PlayerClass(String name, int hpPerLevel, Weapon startedWeapon, Perk[] pearksByLevel, StatBonus statBonuses) {
        this.name = name;
        this.hpPerLevel = hpPerLevel;
        this.startedWeapon = startedWeapon;
        this.pearksByLevel = pearksByLevel;
        this.statBonuses = statBonuses;
    }

    public String getName() {
        return name;
    }

    public Weapon getStartedWeapon() {
        return startedWeapon;
    }

    public StatBonus getStatBonuses() {
        return statBonuses;
    }

    public Perk[] getPearksByLevel() {
        return pearksByLevel;
    }

    public int getHpPerLevel() {
        return hpPerLevel;
    }

    public Perk perkAtLevel(int classLevel) {
        if (classLevel < 1|| classLevel > 3) {
            throw new IllegalArgumentException("classLevel must be 1..3, got " + classLevel);
        }
        return pearksByLevel[classLevel - 1];
    }



    @Override
    public String toString() {
        return "PlayerClass{" +
                "name='" + name + '\'' +
                ", hpPerLevel=" + hpPerLevel +
                ", startedWeapon=" + startedWeapon +
                ", pearksByLevel=" + Arrays.toString(pearksByLevel) +
                ", statBonuses=" + statBonuses +
                '}';
    }

}
