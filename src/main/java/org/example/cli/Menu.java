package org.example.cli;

/** One screen of the console app that fits one kind of visitor (guest, customer, admin ...). */
public interface Menu {

    /** True when this menu is the right one for the person who is using the program now. */
    boolean appliesTo();

    /** Shows the menu once and runs the chosen action. Returns false when the user chose to exit the program. */
    boolean show();
}
