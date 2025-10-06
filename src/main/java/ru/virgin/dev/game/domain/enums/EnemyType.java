package ru.virgin.dev.game.domain.enums;

import ru.virgin.dev.game.domain.Stats;

public enum EnemyType {
    GOBLIN  (     "Гоблин",new Stats(1,1,1), 5, 2, null, Weapon.DAGGER),
    SKELETON(   "Скелет",new Stats(2,2,1), 10, 2,   Perk.SKELETON, Weapon.CLUB),
    SLIME   (      "Слайм",new Stats(3,1,2), 8, 1,     Perk.SLIME, Weapon.SPEAR),
    GHOST   (      "Призрак",new Stats(1,3,1), 6, 3, Perk.SNEAK_ATTACK, Weapon.SWORD),
    GOLEM   (      "Голем",new Stats(3,1,3), 10, 1, Perk.STONE_SKIN, Weapon.AXE),
    DRAGON  (     "Дракон",new Stats(3,3,3), 20, 4, Perk.DRAGON, Weapon.LEGENDARY);

    private final String name;
    private final Stats stats;
    private final int baseHp;
    private final int baseDamage;
    private final Perk trait;
    private final Weapon drop;

    EnemyType(String name, Stats stats, int baseHp, int baseDamage, Perk trait, Weapon drop) {
        this.name = name;
        this.stats = stats;
        this.baseHp = baseHp;
        this.baseDamage = baseDamage;
        this.trait = trait;
        this.drop = drop;
    }

    public String getname()   { return name; }
    public int getBaseHp()     { return baseHp; }
    public int getBaseDamage() { return baseDamage; }
    public Perk getTrait()     { return trait; }
    public Weapon getDrop()    { return drop; }
    public Stats getStats() {return stats;}

    public Stats newStats() {
        return new Stats(stats.getStrenght(), stats.getAgility(), stats.getStamina());
    }
}
