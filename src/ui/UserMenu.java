package ui;

import java.util.Scanner;
import model.Role;
import model.User;
import service.AuthService;
import storage.DataStore;

/** My Profile menu. Owner: Kareem Amr. */
public class UserMenu extends BaseMenu {
    private final AuthService auth;

    public UserMenu(Scanner in, DataStore store, User currentUser) {
        super(in, store, currentUser);
        this.auth = new AuthService(store);
    }

    @Override
    public void show() {
        while (true) {
            System.out.println("\n--- My Profile ---");
            System.out.println("1) View my profile");
            System.out.println("2) Update my profile");
            System.out.println("3) Change my password");
            if (isAdmin()) {
                System.out.println("4) List users");
                System.out.println("5) Add user");
                System.out.println("6) Delete user");
            }
            System.out.println("0) Back");

            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> viewProfile();
                    case 2 -> updateProfile();
                    case 3 -> changePassword();
                    case 4 -> listUsers();
                    case 5 -> addUser();
                    case 6 -> deleteUser();
                    case 0 -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private boolean isAdmin() {
        return currentUser.getRole() == Role.ADMIN;
    }

    //  everyone 

    private void viewProfile() {
        System.out.println();
        System.out.println("ID:        " + currentUser.getId());
        System.out.println("Username:  " + currentUser.getUsername());
        System.out.println("Role:      " + currentUser.getRole());
        System.out.println("Full name: " + currentUser.getFullName());
        System.out.println("Phone:     " + currentUser.getPhone());
        System.out.println("Email:     " + currentUser.getEmail());
    }

    private void updateProfile() {
        System.out.println("Press Enter to keep the current value.");
        String name = readLine("Full name [" + currentUser.getFullName() + "]: ");
        String phone = readLine("Phone [" + currentUser.getPhone() + "]: ");
        String email = readLine("Email [" + currentUser.getEmail() + "]: ");

        if (name.isEmpty()) name = currentUser.getFullName();
        if (phone.isEmpty()) phone = currentUser.getPhone();
        if (email.isEmpty()) email = currentUser.getEmail();

        auth.updateProfile(currentUser, name, phone, email);
        System.out.println("Profile updated.");
    }

    private void changePassword() {
        String oldPass = readPassword("Current password: ");
        String newPass = readPassword("New password: ");
        String again = readPassword("Repeat new password: ");

        if (!newPass.equals(again)) {
            System.out.println("The two new passwords are not the same.");
            return;
        }
        auth.changePassword(currentUser, oldPass, newPass);
        System.out.println("Password changed.");
    }

    //  admin only 

    private void listUsers() {
        auth.requireAdmin(currentUser);
        System.out.println();
        System.out.println(String.format("%-4s %-15s %-9s %-22s %-14s %s",
                "ID", "Username", "Role", "Full name", "Phone", "Email"));
        System.out.println("-".repeat(85));
        for (User u : auth.getAllUsers()) {
            System.out.println(String.format("%-4d %-15s %-9s %-22s %-14s %s",
                    u.getId(), u.getUsername(), u.getRole(), u.getFullName(), u.getPhone(), u.getEmail()));
        }
    }

    private void addUser() {
        auth.requireAdmin(currentUser);

        String username = readLine("Username: ");
        String password = readPassword("Password (at least 6 characters): ");

        Role[] roles = Role.values();
        for (int i = 0; i < roles.length; i++) {
            System.out.println((i + 1) + ") " + roles[i]);
        }
        int r = readInt("Role: ");
        if (r < 1 || r > roles.length) {
            throw new IllegalArgumentException("Invalid role.");
        }

        String name = readLine("Full name: ");
        String phone = readLine("Phone (optional): ");
        String email = readLine("Email (optional): ");

        User created = auth.addUser(username, password, roles[r - 1], name, phone, email);
        System.out.println("User created with ID " + created.getId() + ".");
    }

    private void deleteUser() {
        auth.requireAdmin(currentUser);

        int id = readInt("ID of the user to delete: ");
        User target = auth.findById(id);
        if (target == null) {
            throw new IllegalArgumentException("User not found.");
        }

        String sure = readLine("Delete " + target.getUsername() + "? (y/n): ");
        if (!sure.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }
        auth.deleteUser(currentUser, id);
        System.out.println("User deleted.");
    }

    private String readPassword(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine() : "";
    }
}
