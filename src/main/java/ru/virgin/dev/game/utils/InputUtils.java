package ru.virgin.dev.game.utils;

import java.io.PrintStream;
import java.util.Scanner;

public class InputUtils {

    private final Scanner scanner;
    private final PrintStream printStream;

    public InputUtils(Scanner scanner, PrintStream printStream) {
        this.scanner = scanner;
        this.printStream = printStream;
    }

    public int askInt(String prompt, int min, int max) {
        while (true) {
            printStream.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v < min || v > max) {
                    printStream.printf("Введите число в диапазоне [%d..%d].%n", min, max);
                } else {
                    return v;
                }
            } catch (NumberFormatException e) {
                printStream.println("Это не число, попробуй ещё раз.");
            }
        }
    }
}
