package ui;

import java.util.Scanner;
import model.User;
import storage.DataStore;

/** Administrative menu. Owner: Person 2. */
public class AdminMenu extends BaseMenu {
    public AdminMenu(Scanner in, DataStore store, User currentUser) { super(in, store, currentUser); }

    @Override
    public void show() {
        System.out.println("\n--- Administrative ---");
        System.out.println("(not implemented yet - Person 2)");
    }
}
