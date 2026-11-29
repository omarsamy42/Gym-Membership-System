package ui;

import java.util.Scanner;
import model.User;
import storage.DataStore;

/** Base class for every menu: shared Scanner, DataStore, current user and safe input helpers. */
public abstract class BaseMenu {
    protected final Scanner in;
    protected final DataStore store;
    protected final User currentUser;

    protected BaseMenu(Scanner in, DataStore store, User currentUser) {
        this.in = in; this.store = store; this.currentUser = currentUser;
    }

    /** Runs the menu loop; returns when the user goes back. */
    public abstract void show();

    protected String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    protected int readInt(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
