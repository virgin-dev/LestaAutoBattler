package ru.virgin.dev.game.domain.enums;

public enum Weapon {
    DAGGER("Кинжал",2,TypeDamage.PRICKING),
    SWORD("Меч",3,TypeDamage.CHOPPING),
    CLUB("Дубина",3, TypeDamage.CRUSHING),
    AXE("Топор",4, TypeDamage.CHOPPING),
    SPEAR("Копье",3,TypeDamage.PRICKING),
    LEGENDARY("Легендарный меч",10,TypeDamage.CHOPPING);

    private final String name;
    private final int damageAmount;
    private final TypeDamage typeDamage;


    Weapon(String name, int damageAmount, TypeDamage typeDamage) {
        this.name = name;
        this.damageAmount = damageAmount;
        this.typeDamage = typeDamage;
    }

    public int getDamageAmount() {
        return damageAmount;
    }

    public String getName() {
        return name;
    }

    public TypeDamage getTypeDamage() {
        return typeDamage;
    }

    @Override
    public String toString() {
        return this.getName() + ", урон: " + this.getDamageAmount() + ",  тип урона: " + this.getTypeDamage().toString();
    }
}
