package org.example.cli;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;
import org.example.service.exception.ServiceException;

public class ConsoleIO {

    private final Scanner scanner = new Scanner(System.in);

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("End of input");
        }
        return scanner.nextLine().trim();
    }

    public String readLineOrKeep(String prompt, String current) {
        String shown = current == null ? "" : current;
        String input = readLine(prompt + " [" + shown + "]: ");
        return input.isEmpty() ? current : input;
    }

    public int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Please enter a whole number.");
            }
        }
    }

    public long readLong(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                printError("Please enter a whole number.");
            }
        }
    }

    public BigDecimal readMoney(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                printError("Please enter a valid amount, for example 19.99.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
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

    public Long readOptionalLong(String prompt) {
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

    public Integer readOptionalInt(String prompt) {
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

    public BigDecimal readOptionalMoney(String prompt) {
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

    public void println(String message) {
        System.out.println(message);
    }

    public void printError(String message) {
        System.out.println("Error: " + message);
    }

    public void runSafely(Runnable action) {
        try {
            action.run();
        } catch (ServiceException | IllegalArgumentException | IllegalStateException e) {
            printError(e.getMessage());
        }
    }
}
