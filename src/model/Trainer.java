package model;

import util.Csv;

public class Trainer implements Identifiable {
    private int id;
    private String name;
    private String specialty;
    private String phone;

    public Trainer(int id, String name, String specialty, String phone) {
        this.id = id; this.name = name; this.specialty = specialty; this.phone = phone;
    }

    @Override public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String s) { this.specialty = s; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String toCsv() { return Csv.join(id, name, specialty, phone); }

    public static Trainer fromCsv(String line) {
        String[] f = Csv.split(line);
        return new Trainer(Integer.parseInt(f[0]), f[1], f[2], f[3]);
    }

    @Override public String toString() {
        return String.format("Trainer#%d | %s | %s | %s", id, name, specialty, phone);
    }
}
