package ru.virgin.dev.game.domain.entity;

import ru.virgin.dev.game.domain.CharacterBase;
import ru.virgin.dev.game.domain.Stats;
import ru.virgin.dev.game.domain.enums.Perk;
import ru.virgin.dev.game.domain.enums.Weapon;

public class Enemy extends CharacterBase {

    private final int damageAmount;
    private final Perk perk;
    private final Weapon droppedWeapon;

    protected Enemy(String name, Stats stats,int level, int maxHp, int damageAmount, Perk perk, Weapon droppedWeapon) {
        super(name, stats, level, maxHp);
        this.damageAmount = damageAmount;
        this.perk = perk;
        this.droppedWeapon = droppedWeapon;
    }

    public int getDamageAmount() {
        return damageAmount;
    }

    public Weapon getDroppedWeapon() {
        return droppedWeapon;
    }

    public Perk getPerk() {
        return perk;
    }

    @Override
    public int calculateBaseDamage() {
        return damageAmount + getStats().getStrenght();
    }

    @Override
    public String toString() {
        return "Противник =  " + name +
                " урон =" + damageAmount +
                ", Перк =" + perk +
                ", Выпадаемое оружие =" + droppedWeapon +
                ", Статы =" + stats.toString() +
                ", ХП: =" + currentHp + "/" + maxHp ;
    }
}
