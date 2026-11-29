package model;

import util.Csv;

public class MembershipPlan implements Identifiable {
    private int id;
    private String name;
    private double price;
    private int durationDays;

    public MembershipPlan(int id, String name, double price, int durationDays) {
        this.id = id; this.name = name; this.price = price; this.durationDays = durationDays;
    }

    @Override public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int d) { this.durationDays = d; }

    public String toCsv() { return Csv.join(id, name, price, durationDays); }

    public static MembershipPlan fromCsv(String line) {
        String[] f = Csv.split(line);
        return new MembershipPlan(Integer.parseInt(f[0]), f[1], Double.parseDouble(f[2]), Integer.parseInt(f[3]));
    }

    @Override public String toString() {
        return String.format("Plan#%d | %s | %.2f | %d days", id, name, price, durationDays);
    }
}
