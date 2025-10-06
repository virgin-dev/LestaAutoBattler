package ru.virgin.dev.game.utils;

import java.io.PrintStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class Logger {

    public enum Channel {
        BATTLE,
        PROGRESSION,
        LOOT,
        SYSTEM
    }

    private static final String RED    = "\u001B[31m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN   = "\u001B[36m";
    private static final String RESET  = "\u001B[0m";

    private static final DateTimeFormatter T = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static volatile boolean enabled = true;
    private static volatile boolean colored = true;
    private static volatile PrintStream out = System.out;

    private Logger() {}

    public static void setEnabled(boolean v) { enabled = v; }
    public static void setColored(boolean v) { colored = v; }
    public static void setOut(PrintStream ps) { if (ps != null) out = ps; }


    public static void log(Channel ch, String fmt, Object... args) {
        if (!enabled) return;
        String msg = fmt.formatted(args);
        String time = LocalTime.now().format(T);
        String tag  = switch (ch) {
            case BATTLE      -> color("[BATTLE]", RED);
            case PROGRESSION -> color("[LVL/HEAL]", GREEN);
            case LOOT        -> color("[LOOT]", YELLOW);
            case SYSTEM      -> color("[SYS]", CYAN);
        };
        out.println("%s %s %s".formatted(time, tag, msg));
    }

    // шорткаты
    public static void battle(String fmt, Object... args)      { log(Channel.BATTLE, fmt, args); }
    public static void progression(String fmt, Object... args) { log(Channel.PROGRESSION, fmt, args); }
    public static void loot(String fmt, Object... args)        { log(Channel.LOOT, fmt, args); }
    public static void system(String fmt, Object... args)      { log(Channel.SYSTEM, fmt, args); }

    // Иногда удобны “без времени”
    public static void battleLine(String fmt, Object... args)      { raw(Channel.BATTLE, fmt, args); }
    public static void progressionLine(String fmt, Object... args) { raw(Channel.PROGRESSION, fmt, args); }
    public static void lootLine(String fmt, Object... args)        { raw(Channel.LOOT, fmt, args); }
    public static void systemLine(String fmt, Object... args)      { raw(Channel.SYSTEM, fmt, args); }

    private static void raw(Channel ch, String fmt, Object... args) {
        if (!enabled) return;
        String msg = fmt.formatted(args);
        String tag  = switch (ch) {
            case BATTLE      -> color("[BATTLE]", RED);
            case PROGRESSION -> color("[LVL/HEAL]", GREEN);
            case LOOT        -> color("[LOOT]", YELLOW);
            case SYSTEM      -> color("[SYS]", CYAN);
        };
        out.println("%s %s".formatted(tag, msg));
    }

    private static String color(String s, String code) {
        if (!colored) return s;
        return code + s + RESET;
    }
}
