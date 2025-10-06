package ru.virgin.dev.game.domain;

import java.util.concurrent.ThreadLocalRandom;

public final class Stats {
    private int strength;
    private int agility;
    private int stamina;


    public Stats(int strength, int agility, int stamina) {
        this.strength = strength;
        this.agility = agility;
        this.stamina = stamina;
    }

    public int getAgility() {
        return agility;
    }

    public int getStamina() {
        return stamina;
    }

    public int getStrenght() {
        return strength;
    }

    public void incStrength(int by) { this.strength += by; }
    public void incAgility(int by)  { this.agility  += by; }
    public void incStamina(int by)  { this.stamina  += by; }

    public static Stats roll1to3() {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        return new Stats(r.nextInt(1, 4), r.nextInt(1, 4), r.nextInt(1, 4));
    }


    public Stats plus(int dStr, int dAgi, int dSta) {
        return new Stats(strength + dStr, agility + dAgi, stamina + dSta);
    }

    @Override
    public String toString() {
        return "STR=" + strength + ", AGI=" + agility + ", VIT=" + stamina;
    }
}
