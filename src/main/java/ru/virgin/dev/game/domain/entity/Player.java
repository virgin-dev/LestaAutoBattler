package ru.virgin.dev.game.domain.entity;

import ru.virgin.dev.game.domain.CharacterBase;
import ru.virgin.dev.game.domain.Stats;
import ru.virgin.dev.game.domain.enums.Perk;
import ru.virgin.dev.game.domain.enums.PlayerClass;
import ru.virgin.dev.game.domain.enums.StatBonus;
import ru.virgin.dev.game.domain.enums.Weapon;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class Player extends CharacterBase {

    private final PlayerClass playerClass;
    private final PlayerClass startingClass;
    private Weapon weapon;
    private final Set<Perk> activePerks = new LinkedHashSet<>();
    private final Map<PlayerClass, Integer> classLevels = new EnumMap<>(PlayerClass.class);

    public Player(String name, Stats stats, PlayerClass playerClass) {
        super(name, stats, 1, 0);
        this.playerClass = playerClass;
        this.startingClass = playerClass;
        this.weapon = playerClass.getStartedWeapon();

        for (PlayerClass pc : PlayerClass.values()) classLevels.put(pc, 0);
        classLevels.put(playerClass, 1);

        setCalculatedMaxHp();
        healFull();

        Perk perkOnFirstLevel = playerClass.perkAtLevel(1);
        if (perkOnFirstLevel != null) activePerks.add(perkOnFirstLevel);
    }

    public PlayerClass getPlayerClass() { return playerClass; }
    public Weapon getCurrentWeapon() { return weapon; }
    public Set<Perk> getActivePerks() { return activePerks; }
    public void setWeapon(Weapon weapon) { if (weapon != null) this.weapon = weapon; }

    public int getTotalLevel() {
        int sum = 0;
        for (int v : classLevels.values()) sum += v;
        return sum;
    }

    public int getLevelIn(PlayerClass pc) {
        return classLevels.getOrDefault(pc, 0);
    }

    public void gainLevel(PlayerClass chosen) {
        if (getTotalLevel() >= 3) {
            System.out.println("Max level be defined (3)");
            healFull();
            return;
        }

        this.level++;

        int newClassLvl = getLevelIn(chosen) + 1;
        classLevels.put(chosen, newClassLvl);

        Perk perk = chosen.perkAtLevel(newClassLvl);
        if (perk != null) {
            activePerks.add(perk);
        } else {
            updateBonus(chosen.getStatBonuses());
        }

        setCalculatedMaxHp();
        healFull();
    }

    private void updateBonus(StatBonus statBonus) {
        switch (statBonus) {
            case AGILITY -> getStats().incAgility(1);
            case STAMINA -> getStats().incStamina(1);
            case STRENGHT -> getStats().incStrength(1);
        }
    }

    private void setCalculatedMaxHp() {
        int hpFromClasses = 0;
        for (var entry : classLevels.entrySet()) {
            PlayerClass pc = entry.getKey();
            int lvlInClass = entry.getValue();
            hpFromClasses += lvlInClass * pc.getHpPerLevel();
        }
        this.maxHp = hpFromClasses + getStats().getStamina();
        this.currentHp = Math.min(this.currentHp, this.maxHp);
    }

    @Override
    public int calculateBaseDamage() {
        int weaponPart = weapon.getDamageAmount();
        int strengthPart = stats.getStrenght();
        return weaponPart + strengthPart;
    }
}
