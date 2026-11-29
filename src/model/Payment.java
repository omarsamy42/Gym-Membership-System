package model;

import java.time.LocalDate;
import util.Csv;

public class Payment implements Identifiable {
    private int id;
    private int membershipId;
    private double amount;
    private LocalDate date;

    public Payment(int id, int membershipId, double amount, LocalDate date) {
        this.id = id; this.membershipId = membershipId; this.amount = amount; this.date = date;
    }

    @Override public int getId() { return id; }
    public int getMembershipId() { return membershipId; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }

    public String toCsv() { return Csv.join(id, membershipId, amount, date); }

    public static Payment fromCsv(String line) {
        String[] f = Csv.split(line);
        return new Payment(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                Double.parseDouble(f[2]), LocalDate.parse(f[3]));
    }

    @Override public String toString() {
        return String.format("Payment#%d | membership %d | %.2f | %s", id, membershipId, amount, date);
    }
}
