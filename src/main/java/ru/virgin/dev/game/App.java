package ru.virgin.dev.game;

import ru.virgin.dev.game.battle.BattleEngine;
import ru.virgin.dev.game.domain.Stats;
import ru.virgin.dev.game.domain.entity.Enemy;
import ru.virgin.dev.game.domain.entity.EnemyFactory;
import ru.virgin.dev.game.domain.entity.Player;
import ru.virgin.dev.game.domain.enums.EnemyType;
import ru.virgin.dev.game.domain.enums.PlayerClass;
import ru.virgin.dev.game.domain.enums.Weapon;
import ru.virgin.dev.game.utils.InputUtils;
import ru.virgin.dev.game.utils.Logger;

import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

public class App {
    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            InputUtils utils = new InputUtils(scanner, System.out);

            System.out.println("Auto battler (prototype)");

            boolean exit = false;
            while (!exit) {
                System.out.println(" ");
                System.out.println("1) New game");
                System.out.println("2) Exit");

                int choice = utils.askInt("Choice: ", 1, 2);

                switch (choice) {
                    case 1 -> startNewGame(utils);
                    case 2 -> {
                        exit = true;
                        System.out.println("Bye bye");
                    }
                }
            }
        }
    }

    private static void startNewGame(InputUtils utils) {
        System.out.println("\n[Новая игра] выберите класс: \n 1) Разбойник \n 2) Воин \n 3) Варвар");
        int choose = utils.askInt("Введите от 1 до 3: ", 1, 3);

        PlayerClass playerClass = switch (choose) {
            case 1 -> PlayerClass.ROGUE;
            case 2 -> PlayerClass.WARRIOR;
            case 3 -> PlayerClass.BARBARIAN;
            default -> throw new IllegalStateException("Unexpected value: " + choose);
        };

        Stats rolled = Stats.roll1to3();
        Player player = new Player("Player", rolled, playerClass);
        int winsInRow = 0;

        gameLoop:
        while (true) {
            EnemyType type = randomEnemyType();
            Enemy enemy = EnemyFactory.create(type, 1);
            Logger.battle("Появился враг: %s (статы: %s, перк: %s, дроп: %s, HP %d/%d)",
                    enemy.getName(), enemy.getStats(), enemy.getPerk(), enemy.getDroppedWeapon(),
                    enemy.getCurrentHp(), enemy.getMaxHp());

            BattleEngine.Outcome outcome = BattleEngine.autoFighter(player, enemy);

            if (outcome == BattleEngine.Outcome.PLAYER_WON) {
                winsInRow++;
                player.healFull();
                Logger.progression("Победа! Побед подряд: %d", winsInRow);

                if (enemy.getDroppedWeapon() != null) {
                    offerWeaponSwap(utils, player, enemy.getDroppedWeapon());
                }

                if (player.getTotalLevel() < 3) {
                    System.out.println("\nВыберите класс для повышения уровня:");
                    System.out.println("1) Разбойник  2) Воин  3) Варвар");
                    int c = utils.askInt("Введите 1..3: ", 1, 3);
                    PlayerClass chosen = switch (c) {
                        case 1 -> PlayerClass.ROGUE;
                        case 2 -> PlayerClass.WARRIOR;
                        case 3 -> PlayerClass.BARBARIAN;
                        default -> throw new IllegalStateException();
                    };
                    player.gainLevel(chosen);
                    Logger.progression("Апнут класс %s. Итоговый уровень=%d. HP %d/%d. Статы: %s",
                            chosen.getName(), player.getTotalLevel(),
                            player.getCurrentHp(), player.getMaxHp(), player.getStats());
                }

                if (winsInRow >= 5) {
                    Logger.system("Поздравляем! Вы победили 5 монстров подряд. Игра пройдена!");
                    break gameLoop;
                }

            } else {
                Logger.system("Поражение... Создать нового персонажа и начать заново.");
                break gameLoop;
            }
        }

    }

    private static EnemyType randomEnemyType() {
        EnemyType[] values = EnemyType.values();
        return values[ThreadLocalRandom.current().nextInt(values.length)];
    }

    private static void offerWeaponSwap(InputUtils utils, Player player, Weapon drop) {
        Logger.loot("Выпало оружие: %s (урон=%d, тип=%s). Ваше текущее: %s",
                drop, drop.getDamageAmount(), drop.getTypeDamage(), player.getCurrentWeapon());

        boolean take = askYesNo(utils, "Заменить текущее оружие? (1=Да, 2=Нет): ");
        if (take) {
            player.setWeapon(drop);
            Logger.loot("Оружие заменено. Теперь у вас: %s", player.getCurrentWeapon());
        } else {
            Logger.loot("Вы оставили своё оружие: %s", player.getCurrentWeapon());
        }
    }

    private static boolean askYesNo(InputUtils utils, String prompt) {
        int v = utils.askInt(prompt, 1, 2);
        return v == 1;
    }
}
