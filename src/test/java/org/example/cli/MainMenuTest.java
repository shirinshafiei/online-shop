package org.example.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Shows that the CLI can be tested without a real console and that a new Menu needs no change in MainMenu. */
class MainMenuTest {

    /** A console that reads nothing and remembers what was printed. */
    private static class FakeConsole implements ConsoleIO {
        final List<String> printed = new ArrayList<>();

        @Override
        public String readLine(String prompt) {
            return "";
        }

        @Override
        public void println(String message) {
            printed.add(message);
        }
    }

    private static class StubMenu implements Menu {
        private final boolean applies;
        private final int exitAfter;
        int shown;

        StubMenu(boolean applies, int exitAfter) {
            this.applies = applies;
            this.exitAfter = exitAfter;
        }

        @Override
        public boolean appliesTo() {
            return applies;
        }

        @Override
        public boolean show() {
            shown++;
            return shown < exitAfter;
        }
    }

    @Test
    void onlyTheMenuThatAppliesIsShownUntilItAsksToExit() {
        StubMenu other = new StubMenu(false, 1);
        StubMenu fitting = new StubMenu(true, 3);
        FakeConsole console = new FakeConsole();
        new MainMenu(console, List.of(other, fitting)).run();
        assertEquals(0, other.shown);
        assertEquals(3, fitting.shown);
        assertEquals("Goodbye!", console.printed.get(console.printed.size() - 1));
    }

    @Test
    void theProgramStopsWhenNoMenuFitsTheVisitor() {
        FakeConsole console = new FakeConsole();
        new MainMenu(console, List.of(new StubMenu(false, 1))).run();
        assertTrue(console.printed.contains("Goodbye!"));
    }

    @Test
    void consoleDefaultMethodsWorkOnTopOfReadLineAndPrintln() {
        FakeConsole console = new FakeConsole();
        console.runSafely(() -> {
            throw new IllegalStateException("boom");
        });
        assertEquals("Error: boom", console.printed.get(0));
    }
}
