package ru.virgin.dev.game.domain;

public abstract class CharacterBase {
    protected final String name;
    protected final Stats stats;

    protected int level;
    protected int maxHp;
    protected int currentHp;


    protected CharacterBase(String name, Stats stats, int level, int maxHp) {
        this.name = name;
        this.stats = stats;
        this.maxHp = maxHp;
        this.level = level;
        this.currentHp = maxHp;
    }

    public String getName() {return name;}

    public int getLevel() {return level;}

    public int getMaxHp() {return maxHp;}

    public int getCurrentHp() {return currentHp;}

    public boolean isDead() { return currentHp <= 0;}

    public void takeDamage(int damage) {
        if (damage < 0) return;
        currentHp = Math.max(0, currentHp - damage);
    }

    public void healFull() {currentHp = maxHp;}

    public void healAmount(int heal) {
        if (heal <= 0 || currentHp == maxHp) return;
        currentHp = Math.min(maxHp, currentHp + heal);
    }

    public Stats getStats() {
        return stats;
    }

    public abstract int calculateBaseDamage();

    @Override
    public String toString() {
        return "%s [lvl=%d, HP=%d/%d, %s]".formatted(name, level, currentHp, maxHp, stats);
    }
}
