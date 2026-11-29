package ui;

import java.util.Scanner;
import model.User;
import storage.DataStore;

/** Reports menu. Owner: Person 5. */
public class ReportMenu extends BaseMenu {
    public ReportMenu(Scanner in, DataStore store, User currentUser) { super(in, store, currentUser); }

    @Override
    public void show() {
        System.out.println("\n--- Reports ---");
        System.out.println("(not implemented yet - Person 5)");
    }
}
