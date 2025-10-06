package ru.virgin.dev.game.domain.enums;

public enum TypeDamage {
    CHOPPING("Рубящий"), //Рубящий
    CRUSHING("Дробящий"), //Дробящий
    PRICKING("Колющий"); //Колющий

    private final String name;

    TypeDamage(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}

