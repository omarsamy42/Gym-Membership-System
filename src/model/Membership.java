package model;

import java.time.LocalDate;
import util.Csv;

public class Membership implements Identifiable {
    private int id;
    private int memberId;
    private int planId;
    private LocalDate startDate;
    private LocalDate endDate;
    private MembershipStatus status;

    public Membership(int id, int memberId, int planId, LocalDate startDate,
                      LocalDate endDate, MembershipStatus status) {
        this.id = id; this.memberId = memberId; this.planId = planId;
        this.startDate = startDate; this.endDate = endDate; this.status = status;
    }

    @Override public int getId() { return id; }
    public int getMemberId() { return memberId; }
    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate d) { this.startDate = d; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate d) { this.endDate = d; }
    public MembershipStatus getStatus() { return status; }
    public void setStatus(MembershipStatus s) { this.status = s; }

    /** Never trust the stored status alone: an ended membership is EXPIRED even if stored as ACTIVE. */
    public MembershipStatus getEffectiveStatus() {
        if (status == MembershipStatus.CANCELLED) return MembershipStatus.CANCELLED;
        return endDate.isBefore(LocalDate.now()) ? MembershipStatus.EXPIRED : MembershipStatus.ACTIVE;
    }

    public String toCsv() { return Csv.join(id, memberId, planId, startDate, endDate, status); }

    public static Membership fromCsv(String line) {
        String[] f = Csv.split(line);
        return new Membership(Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2]),
                LocalDate.parse(f[3]), LocalDate.parse(f[4]), MembershipStatus.valueOf(f[5]));
    }

    @Override public String toString() {
        return String.format("Membership#%d | member %d | plan %d | %s -> %s | %s",
                id, memberId, planId, startDate, endDate, getEffectiveStatus());
    }
}
