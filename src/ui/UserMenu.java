package ui;

import java.util.Scanner;
import model.User;
import storage.DataStore;

/** My Profile menu. Owner: Person 6. */
public class UserMenu extends BaseMenu {
    public UserMenu(Scanner in, DataStore store, User currentUser) { super(in, store, currentUser); }

    @Override
    public void show() {
        System.out.println("\n--- My Profile ---");
        System.out.println("(not implemented yet - Person 6)");
    }
}
