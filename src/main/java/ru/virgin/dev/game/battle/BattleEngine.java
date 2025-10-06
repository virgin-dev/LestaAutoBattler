package ru.virgin.dev.game.battle;

import ru.virgin.dev.game.domain.CharacterBase;
import ru.virgin.dev.game.domain.entity.Enemy;
import ru.virgin.dev.game.domain.entity.Player;
import ru.virgin.dev.game.domain.enums.Perk;
import ru.virgin.dev.game.domain.enums.TypeDamage;
import ru.virgin.dev.game.utils.Logger;

import java.util.concurrent.ThreadLocalRandom;

public final class BattleEngine {

    public enum Outcome {PLAYER_WON, ENEMY_WON}

    private static boolean isMiss(int attackerAgility, int defenderAgility) {
        int sum = Math.max(1, attackerAgility + defenderAgility);
        int roll = 1 + ThreadLocalRandom.current().nextInt(sum);
        boolean miss = roll <= defenderAgility;
        Logger.battle("Промах? roll=%d vs agility enemy=%d (sum=%d) → %s",
                roll, defenderAgility, sum, miss ? "МИМО" : "ПОПАЛ");
        return roll <= defenderAgility;
    }

    private static boolean goestFirst(int playerAgility, int enemyAgility) {
        boolean first = playerAgility >= enemyAgility;
        Logger.battle("Кто ходит первым? agility [Player]=%d, Agility[Enemy]=%d → %s",
                playerAgility, enemyAgility, first ? "Игрок" : "Враг");
        return first;
    }

    static void applyPoisonTick(CharacterBase characterBase, int stacks) {
        if (stacks <= 0) return;
        Logger.battle("%s под ядом: -%d HP (стаки=%d)",
                characterBase.getName(), stacks, stacks);
        characterBase.takeDamage(stacks);
    }

    static int damagePlayerToEnemy(Player player, Enemy enemy, BattleState battleState) {
        int baseWeapon = player.getCurrentWeapon().getDamageAmount();
        AttacksParts attacksParts = new AttacksParts();

        attacksParts.weaponPart = baseWeapon;
        attacksParts.strengthPart = player.getStats().getStrenght();

        Logger.battle("Игрок атакует: base weapon=%d, strength=%d", baseWeapon, attacksParts.strengthPart);


        //Attack pricols
        if (player.getActivePerks().contains(Perk.IMPULSE_TO_ACTION) && battleState.playerTurns == 0) {
            attacksParts.weaponPart += baseWeapon;
            Logger.battle("Перк игрока: Порыв к действию → +%d к weaponPart", baseWeapon);

        }
        if (player.getActivePerks().contains(Perk.SNEAK_ATTACK) && player.getStats().getAgility() > enemy.getStats().getAgility()) {
            attacksParts.bonusPart += 1;
            Logger.battle("Перк игрока: Скрытая атака → +1 к урону");
        }
        if (player.getActivePerks().contains(Perk.RAGE)) {
            if (battleState.playerTurns < 3) {
                attacksParts.bonusPart += 2;
                Logger.battle("Перк игрока: Ярость (ранние ходы) → +2");
            }
            else {
                attacksParts.bonusPart -= 1;
                Logger.battle("Перк игрока: Ярость (поздние ходы) → -1");
            }
        }

        //Deff pricols
        TypeDamage typeDamage = player.getCurrentWeapon().getTypeDamage();
        if (enemy.getPerk() == Perk.SLIME && typeDamage == TypeDamage.CHOPPING) {
            attacksParts.weaponPart = 0;
            Logger.battle("Черта врага: Слайм → обнулили оружейную часть (рубящее)");
        }
        if (enemy.getPerk() == Perk.SKELETON&& typeDamage == TypeDamage.CRUSHING) {
            attacksParts.weaponPart += baseWeapon;
            Logger.battle("Черта врага: Скелет → ×2 оружейной части (+%d)", baseWeapon);
        }

        int total = attacksParts.total();

        if (enemy.getPerk() == Perk.STONE_SKIN) {
            int cut = enemy.getStats().getStamina();
            total = Math.max(0, total - enemy.getStats().getStamina());
            Logger.battle("Черта врага: Каменная кожа → -%d (итог=%d)", cut, total);
        }
        Logger.battle("Итог урона игрока по врагу: %d (weapon=%d, strength=%d, bonus=%d)",
                total, attacksParts.weaponPart, attacksParts.strengthPart, attacksParts.bonusPart);
        return total;
    }

    static int damageEnemyToPlayer(Enemy enemy, Player player, BattleState battleState) {
        AttacksParts attacksParts = new AttacksParts();

        attacksParts.weaponPart = enemy.getDamageAmount();
        attacksParts.strengthPart = enemy.getStats().getStrenght();

        Logger.battle("Враг атакует: base typeDmg=%d, strength=%d", attacksParts.weaponPart, attacksParts.strengthPart);


        //Attack pricols

        if (enemy.getPerk() == Perk.DRAGON && (battleState.enemyTurns + 1) % 3 == 0) {
            attacksParts.bonusPart +=3;
            Logger.battle("Черта врага: Дракон (каждый 3-й ход) → +3");
        }

        if (enemy.getPerk() == Perk.SNEAK_ATTACK && enemy.getStats().getAgility() > player.getStats().getAgility()) {
            attacksParts.bonusPart += 1;
            Logger.battle("Черта врага: Скрытая атака → +1");
        }

        int total = attacksParts.total();

        //Deffender pricols
        if (player.getActivePerks().contains(Perk.SHIELD) && player.getStats().getStrenght() > enemy.getStats().getStrenght()) {
            total = Math.max(0, total - 3);
            Logger.battle("Перк игрока: Щит (strength игрока > strength врага) → -3 (итог=%d)", total);
        }
        if (player.getActivePerks().contains(Perk.STONE_SKIN)) {
            int cut = player.getStats().getStamina();
            total = Math.max(0, total - player.getStats().getStamina());
            Logger.battle("Перк игрока: Каменная кожа → -%d (итог=%d)", cut, total);

        }
        Logger.battle("Итог урона врага по игроку: %d (type=%d, strength=%d, bonus=%d)",
                total, attacksParts.weaponPart, attacksParts.strengthPart, attacksParts.bonusPart);
        return total;
    }

    private static void applyHit(CharacterBase attacker, CharacterBase defender, int damage) {
        if (damage <= 0) {
            Logger.battle("%s ударил, но урон = 0.", attacker.getName());
            return;
        }
        defender.takeDamage(damage);
        Logger.battle("%s бьёт %s на %d → HP цели: %d/%d",
                attacker.getName(), defender.getName(), damage,
                defender.getCurrentHp(), defender.getMaxHp());
    }

    public static Outcome autoFighter(Player player, Enemy enemy) {
        BattleState battleState = new BattleState();
        battleState.playersTurn = goestFirst(player.getStats().getAgility(), enemy.getStats().getAgility());

        Logger.battle("Бой начался: %s (HP %d/%d) vs %s (HP %d/%d)",
                player.getName(), player.getCurrentHp(), player.getMaxHp(),
                enemy.getName(),  enemy.getCurrentHp(),  enemy.getMaxHp());

        while (!player.isDead() && !enemy.isDead()) {
            Logger.battle("Ход %d: ходит %s --", battleState.numberStep, battleState.playersTurn ? "Игрок" : "Враг");

            if (battleState.playersTurn) {
                applyPoisonTick(player, battleState.posionOnPlayer);
                if (player.isDead()) break;

                boolean miss = isMiss(player.getStats().getAgility(), enemy.getStats().getAgility());
                if (miss) {
                    Logger.battle("Игрок промахнулся.");
                } else {
                    int damage = damagePlayerToEnemy(player, enemy,  battleState);
                    applyHit(player, enemy, damage);
                    if (enemy.isDead()) break;
                }
                if (player.getActivePerks().contains(Perk.POISON)) {
                    battleState.poisonOnEnemy++;
                    Logger.battle("Игрок накладывает яд: стаки на враге = %d", battleState.poisonOnEnemy);
                }
                battleState.playerTurns++;
            } else {
                applyPoisonTick(enemy, battleState.poisonOnEnemy);
                if (enemy.isDead()) break;

                boolean miss = isMiss(enemy.getStats().getAgility(), player.getStats().getAgility());
                if (miss) {
                    Logger.battle("Враг промахнулся.");
                } else {
                    int damage = damageEnemyToPlayer(enemy, player, battleState);
                    applyHit(enemy, player, damage);
                    if (player.isDead()) break;
                }
                if (enemy.getPerk() == Perk.POISON) {
                    battleState.posionOnPlayer++;
                    Logger.battle("Враг накладывает яд: стаки на игроке = %d", battleState.posionOnPlayer);

                }
                battleState.enemyTurns++;
            }
            battleState.playersTurn = !battleState.playersTurn;
            battleState.numberStep++;
        }
        Outcome outcome = player.isDead() ? Outcome.ENEMY_WON : Outcome.PLAYER_WON;
        Logger.battle("Бой окончен. Победил: %s",
                outcome == Outcome.PLAYER_WON ? player.getName() : enemy.getName());
        return outcome;
    }
}
