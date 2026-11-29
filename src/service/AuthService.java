package service;

import model.User;
import storage.DataStore;
import util.PasswordUtil;

/** Minimal login so the skeleton runs. Person 6 owns and extends this class. */
public class AuthService {
    private final DataStore store;

    public AuthService(DataStore store) { this.store = store; }

    /** Returns the user if credentials match, otherwise null. */
    public User login(String username, String password) {
        String hash = PasswordUtil.hash(password);
        for (User u : store.getUsers()) {
            if (u.getUsername().equalsIgnoreCase(username) && u.getPasswordHash().equals(hash)) return u;
        }
        return null;
    }
}
