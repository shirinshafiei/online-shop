package org.example.cli;

import org.example.service.exception.ServiceException;

import java.math.BigDecimal;

/**
 * The keyboard and the terminal as the CLI classes see them. Only {@link #readLine(String)} and
 * {@link #println(String)} depend on the real console; everything else is built on top of them, so
 * the CLI can be tested with a fake console (Dependency-Inversion Principle).
 */
public interface ConsoleIO {

    /**
     * Prints the prompt and returns the trimmed line.
     * Throws NoSuchElementException when the input has ended.
     */
    String readLine(String prompt);

    void println(String message);

    default void printError(String message) {
        println("Error: " + message);
    }

    /** Shows the current value in brackets; pressing Enter keeps it. */
    default String readLineOrKeep(String prompt, String current) {
        String shown = current == null ? "" : current;
        String input = readLine(prompt + " [" + shown + "]: ");
        return input.isEmpty() ? current : input;
    }

    default int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                printError("Please enter a whole number.");
            }
        }
    }

    default long readLong(String prompt) {
        while (true) {
            try {
                return Long.parseLong(readLine(prompt));
            } catch (NumberFormatException e) {
                printError("Please enter a whole number.");
            }
        }
    }

    default BigDecimal readMoney(String prompt) {
        while (true) {
            try {
                return new BigDecimal(readLine(prompt));
            } catch (NumberFormatException e) {
                printError("Please enter a valid amount, for example 19.99.");
            }
        }
    }

    default boolean readYesNo(String prompt) {
        while (true) {
            String input = readLine(prompt + " (y/n): ").toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            printError("Please answer y or n.");
        }
    }

    /** Returns null when the user just presses Enter. */
    default Long readOptionalLong(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                return null;
            }
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                printError("Please enter a whole number or press Enter to skip.");
            }
        }
    }

    /** Returns null when the user just presses Enter. */
    default Integer readOptionalInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Please enter a whole number or press Enter to skip.");
            }
        }
    }

    /** Returns null when the user just presses Enter. */
    default BigDecimal readOptionalMoney(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                printError("Please enter a valid amount or press Enter to skip.");
            }
        }
    }

    /** Prints a numbered menu (0 is the zero label) and returns the number the user typed. */
    default int askChoice(String title, String zeroLabel, String... labels) {
        println("");
        println("--- " + title + " ---");
        for (int i = 0; i < labels.length; i++) {
            println((i + 1) + ". " + labels[i]);
        }
        println("0. " + zeroLabel);
        return readInt("Choose: ");
    }

    /** Runs a menu action and prints the message of any business error instead of crashing. */
    default void runSafely(Runnable action) {
        try {
            action.run();
        } catch (ServiceException | IllegalArgumentException | IllegalStateException e) {
            printError(e.getMessage());
        }
    }
}
