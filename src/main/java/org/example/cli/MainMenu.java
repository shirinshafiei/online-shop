package org.example.cli;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * The main loop of the console app. It does not know any role: it asks every {@link Menu} whether it fits
 * the current visitor, so a new kind of user needs only a new Menu class (Open-Closed Principle).
 */
public class MainMenu {

    private final ConsoleIO io;
    private final List<Menu> menus;

    public MainMenu(ConsoleIO io, List<Menu> menus) {
        this.io = io;
        this.menus = menus;
    }

    public void run() {
        io.println("=== Online Shop ===");
        try {
            boolean running = true;
            while (running) {
                Optional<Menu> menu = menus.stream().filter(Menu::appliesTo).findFirst();
                running = menu.isPresent() && menu.get().show();
            }
        } catch (NoSuchElementException e) {
            io.println("");
        }
        io.println("Goodbye!");
    }
}
