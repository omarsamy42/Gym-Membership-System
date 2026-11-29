package model;

import util.Csv;

public class User implements Identifiable {
    private int id;
    private String username;
    private String passwordHash;
    private Role role;
    private String fullName;
    private String phone;
    private String email;

    public User(int id, String username, String passwordHash, Role role,
                String fullName, String phone, String email) {
        this.id = id; this.username = username; this.passwordHash = passwordHash;
        this.role = role; this.fullName = fullName; this.phone = phone; this.email = email;
    }

    @Override public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String h) { this.passwordHash = h; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getFullName() { return fullName; }
    public void setFullName(String n) { this.fullName = n; }
    public String getPhone() { return phone; }
    public void setPhone(String p) { this.phone = p; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }

    public String toCsv() { return Csv.join(id, username, passwordHash, role, fullName, phone, email); }

    public static User fromCsv(String line) {
        String[] f = Csv.split(line);
        return new User(Integer.parseInt(f[0]), f[1], f[2], Role.valueOf(f[3]), f[4], f[5], f[6]);
    }

    @Override public String toString() { return "User#" + id + " " + username + " (" + role + ")"; }
}
