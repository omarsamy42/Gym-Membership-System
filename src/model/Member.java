package model;

import java.time.LocalDate;
import util.Csv;

public class Member implements Identifiable {
    private int id;
    private String name;
    private String phone;
    private String email;
    private LocalDate joinDate;

    public Member(int id, String name, String phone, String email, LocalDate joinDate) {
        this.id = id; this.name = name; this.phone = phone; this.email = email; this.joinDate = joinDate;
    }

    @Override public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getJoinDate() { return joinDate; }

    public String toCsv() { return Csv.join(id, name, phone, email, joinDate); }

    public static Member fromCsv(String line) {
        String[] f = Csv.split(line);
        return new Member(Integer.parseInt(f[0]), f[1], f[2], f[3], LocalDate.parse(f[4]));
    }

    @Override public String toString() {
        return String.format("Member#%d | %s | %s | %s | joined %s", id, name, phone, email, joinDate);
    }
}
