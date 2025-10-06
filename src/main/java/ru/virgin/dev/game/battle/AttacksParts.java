package ru.virgin.dev.game.battle;

public class AttacksParts {
    int weaponPart;
    int strengthPart;
    int bonusPart;
    int total() { return Math.max(0, weaponPart + strengthPart + bonusPart); }
}
