package ui;

import java.util.Scanner;
import model.Feature;
import model.User;
import storage.DataStore;

/** Role-aware main menu. Only features the user's role may access are shown. */
public class MainMenu extends BaseMenu {

    public MainMenu(Scanner in, DataStore store, User currentUser) { super(in, store, currentUser); }

    @Override
    public void show() {
        while (true) {
            System.out.println("\n=== Gym Membership Management ===");
            System.out.println("Logged in as: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
            if (allowed(Feature.MEMBERS))     System.out.println("1) Members, Trainers & Plans");
            if (allowed(Feature.MEMBERSHIPS)) System.out.println("2) Memberships");
            if (allowed(Feature.SESSIONS))    System.out.println("3) Training Sessions");
            if (allowed(Feature.REPORTS))     System.out.println("4) Reports");
            if (allowed(Feature.PROFILE))     System.out.println("5) My Profile");
            System.out.println("0) Logout");

            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> open(Feature.MEMBERS, new AdminMenu(in, store, currentUser));
                case 2 -> open(Feature.MEMBERSHIPS, new MembershipMenu(in, store, currentUser));
                case 3 -> open(Feature.SESSIONS, new ScheduleMenu(in, store, currentUser));
                case 4 -> open(Feature.REPORTS, new ReportMenu(in, store, currentUser));
                case 5 -> open(Feature.PROFILE, new UserMenu(in, store, currentUser));
                case 0 -> { System.out.println("Logged out."); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private boolean allowed(Feature f) { return currentUser.getRole().canAccess(f); }

    /** Permission check happens here, so no menu can be opened by typing its number. */
    private void open(Feature f, BaseMenu menu) {
        if (!allowed(f)) {
            System.out.println("Access denied.");
            return;
        }
        menu.show();
        store.save();
    }
}
