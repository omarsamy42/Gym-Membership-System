package ui;

import java.util.Scanner;
import model.User;
import storage.DataStore;

/** Membership menu. Owner: Person 3. */
public class MembershipMenu extends BaseMenu {
    public MembershipMenu(Scanner in, DataStore store, User currentUser) { super(in, store, currentUser); }

    @Override
    public void show() {
        System.out.println("\n--- Membership ---");
        System.out.println("(not implemented yet - Person 3)");
    }
}
