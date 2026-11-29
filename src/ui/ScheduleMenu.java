package ui;

import java.util.Scanner;
import model.User;
import storage.DataStore;

/** Training Schedule menu. Owner: Person 4. */
public class ScheduleMenu extends BaseMenu {
    public ScheduleMenu(Scanner in, DataStore store, User currentUser) { super(in, store, currentUser); }

    @Override
    public void show() {
        System.out.println("\n--- Training Schedule ---");
        System.out.println("(not implemented yet - Person 4)");
    }
}
