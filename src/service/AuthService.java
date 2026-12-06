package service;

import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;
import storage.DataStore;
import util.PasswordUtil;

/* Login, user accounts, profile and password rules. Owner: Kareem Amr. */
public class AuthService {
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final DataStore store;

    public AuthService(DataStore store) {
        this.store = store;
    }

    // login 

    /* Returns the user if the credentials match, otherwise null. */
    public User login(String username, String password) {
        if (username == null || password == null) return null;

        User user = findByUsername(username.trim());
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            return null;
        }

        // account from before salting: re-save the password in the new format
        if (PasswordUtil.isOldFormat(user.getPasswordHash())) {
            user.setPasswordHash(PasswordUtil.hash(password));
            store.save();
        }
        return user;
    }

    // access check 

    /* Call before any admin-only action. */
    public void requireAdmin(User actor) {
        if (actor == null || actor.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Access denied");
        }
    }

    // users 

    public List<User> getAllUsers() {
        return new ArrayList<>(store.getUsers());
    }

    public User findByUsername(String username) {
        for (User u : store.getUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    public User findById(int id) {
        for (User u : store.getUsers()) {
            if (u.getId() == id) return u;
        }
        return null;
    }

    public User addUser(String username, String password, Role role,
                        String fullName, String phone, String email) {
        username = clean(username);
        phone = clean(phone);
        email = clean(email);

        if (username.isEmpty() || username.contains(" ")) {
            throw new IllegalArgumentException("Username cannot be empty or contain spaces.");
        }
        if (findByUsername(username) != null) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        checkPassword(password);
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        checkProfile(fullName, phone, email);

        User user = new User(store.nextId(store.getUsers()), username,
                PasswordUtil.hash(password), role, clean(fullName), phone, email);
        store.getUsers().add(user);
        store.save();
        return user;
    }

    public void deleteUser(int userId) {
        User target = findById(userId);
        if (target == null) {
            throw new IllegalArgumentException("User not found.");
        }
        if (target.getRole() == Role.ADMIN && countAdmins() == 1) {
            throw new IllegalArgumentException("Cannot delete the last admin.");
        }
        store.getUsers().remove(target);
        store.save();
    }

    /* Same as deleteUser(int) but also checks the person doing it. */
    public void deleteUser(User actor, int userId) {
        requireAdmin(actor);
        if (actor.getId() == userId) {
            throw new IllegalArgumentException("You cannot delete the account you are logged in with.");
        }
        deleteUser(userId);
    }

    // profile and password 

    /* ID, username and role are not touched here on purpose. */
    public void updateProfile(User user, String fullName, String phone, String email) {
        phone = clean(phone);
        email = clean(email);
        checkProfile(fullName, phone, email);

        user.setFullName(clean(fullName));
        user.setPhone(phone);
        user.setEmail(email);
        store.save();
    }

    public void changePassword(User user, String oldPassword, String newPassword) {
        if (!PasswordUtil.verify(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is wrong.");
        }
        checkPassword(newPassword);
        if (oldPassword.equals(newPassword)) {
            throw new IllegalArgumentException("New password must be different from the current one.");
        }
        user.setPasswordHash(PasswordUtil.hash(newPassword));
        store.save();
    }

    // helpers 

    private int countAdmins() {
        int count = 0;
        for (User u : store.getUsers()) {
            if (u.getRole() == Role.ADMIN) count++;
        }
        return count;
    }

    private void checkPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    private void checkProfile(String fullName, String phone, String email) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (!phone.isEmpty() && !phone.matches("[0-9+\\- ]{6,20}")) {
            throw new IllegalArgumentException("Phone can only contain digits, +, - and spaces.");
        }
        if (!email.isEmpty() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Email is not valid, example: name@mail.com");
        }
    }

    private String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
