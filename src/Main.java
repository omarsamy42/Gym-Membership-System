import java.util.Scanner;
import model.Role;
import model.User;
import service.AuthService;
import storage.DataStore;
import storage.FileManager;
import ui.MainMenu;
import util.PasswordUtil;

public class Main {
    public static void main(String[] args) {
        DataStore store = new DataStore();
        FileManager files = new FileManager("data");
        files.loadAll(store);
        store.setSaver(() -> files.saveAll(store));

        seedDefaultAdmin(store);

        AuthService auth = new AuthService(store);
        Scanner in = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Welcome ===");
            System.out.println("1) Login");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = in.hasNextLine() ? in.nextLine().trim() : "0";

            if (choice.equals("0")) break;
            if (!choice.equals("1")) { System.out.println("Invalid choice."); continue; }

            User user = null;
            for (int attempt = 1; attempt <= 3 && user == null; attempt++) {
                System.out.print("Username: ");
                String username = in.nextLine().trim();
                System.out.print("Password: ");
                String password = in.nextLine();
                user = auth.login(username, password);
                if (user == null) System.out.println("Wrong username or password (" + attempt + "/3).");
            }
            if (user != null) new MainMenu(in, store, user).show();
        }

        store.save();
        System.out.println("Goodbye!");
    }

    /** First run only: creates admin / admin123 so someone can log in. */
    private static void seedDefaultAdmin(DataStore store) {
        if (!store.getUsers().isEmpty()) return;
        store.getUsers().add(new User(store.nextId(store.getUsers()), "admin",
                PasswordUtil.hash("admin123"), Role.ADMIN, "System Admin", "", ""));
        store.save();
        System.out.println("First run: default login is admin / admin123 (change it!).");
    }
}
