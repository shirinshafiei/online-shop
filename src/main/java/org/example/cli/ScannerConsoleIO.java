package org.example.cli;

import java.util.NoSuchElementException;
import java.util.Scanner;

/** The real console: reads from System.in and writes to System.out. */
public class ScannerConsoleIO implements ConsoleIO {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("End of input");
        }
        return scanner.nextLine().trim();
    }

    @Override
    public void println(String message) {
        System.out.println(message);
    }
}
