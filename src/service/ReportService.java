package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Member;
import model.Membership;
import model.MembershipPlan;
import model.MembershipStatus;
import model.Payment;
import model.SessionStatus;
import model.Trainer;
import model.TrainingSession;
import storage.DataStore;

/** Reporting logic. Returns lines of text; the menu only prints them. */
public class ReportService {
    private final DataStore store;

    public ReportService(DataStore store) {
        this.store = store;
    }

    /** Memberships filtered by effective status; pass null for all. */
    public List<String> membershipReport(MembershipStatus status) {
        List<String> lines = new ArrayList<>();
        int count = 0;
        for (Membership m : store.getMemberships()) {
            if (status == null || m.getEffectiveStatus() == status) {
                lines.add(String.format("ID %d | %s | %s | %s to %s | %s",
                        m.getId(), memberName(m.getMemberId()), planName(m.getPlanId()),
                        m.getStartDate(), m.getEndDate(), m.getEffectiveStatus()));
                count++;
            }
        }
        if (count > 0) {
            String type = (status == null) ? "" : status + " ";
            lines.add("Total: " + count + " " + type + "memberships");
        }
        return lines;
    }

    /** Payments between two dates, inclusive, oldest first, with a total. */
    public List<String> paymentReport(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Both dates are required.");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The 'from' date cannot be after the 'to' date.");
        }
        List<Payment> matches = new ArrayList<>();
        for (Payment p : store.getPayments()) {
            if (!p.getDate().isBefore(from) && !p.getDate().isAfter(to)) {
                matches.add(p);
            }
        }
        matches.sort((a, b) -> a.getDate().compareTo(b.getDate()));

        List<String> lines = new ArrayList<>();
        double total = 0;
        for (Payment p : matches) {
            lines.add(String.format("%s | Payment %d | Membership %d | %.2f",
                    p.getDate(), p.getId(), p.getMembershipId(), p.getAmount()));
            total += p.getAmount();
        }
        if (!matches.isEmpty()) {
            lines.add(String.format("Total: %.2f", total));
        }
        return lines;
    }

    /** Number of non-cancelled sessions per trainer. */
    public List<String> trainingSessionReport() {
        List<String> lines = new ArrayList<>();
        if (store.getTrainers().isEmpty()) {
            return lines;
        }
        lines.add("Sessions counted: SCHEDULED and COMPLETED (cancelled excluded)");
        for (Trainer t : store.getTrainers()) {
            int count = 0;
            for (TrainingSession s : store.getSessions()) {
                if (s.getTrainerId() == t.getId() && s.getStatus() != SessionStatus.CANCELLED) {
                    count++;
                }
            }
            lines.add(String.format("ID %d | %s | Sessions: %d", t.getId(), t.getName(), count));
        }
        return lines;
    }

    private String memberName(int id) {
        for (Member m : store.getMembers()) {
            if (m.getId() == id) {
                return m.getName();
            }
        }
        return "Unknown member";
    }

    private String planName(int id) {
        for (MembershipPlan p : store.getPlans()) {
            if (p.getId() == id) {
                return p.getName();
            }
        }
        return "Unknown plan";
    }
}
