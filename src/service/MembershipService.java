package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Member;
import model.Membership;
import model.MembershipPlan;
import model.MembershipStatus;
import model.Payment;
import storage.DataStore;

/**
 * membership service
 * Owner: Person 3.
 */
public class MembershipService {

    private final DataStore store;

    public MembershipService(DataStore store) {
        this.store = store;
    }

    // Find a member by ID.
    private Member findMember(int memberId) {
        for (Member member : store.getMembers()) {
            if (member.getId() == memberId) {
                return member;
            }
        }

        return null;
    }

        public boolean hasActiveMembership(int memberId) {
        for (Membership m : store.getMemberships())
            if (m.getMemberId() == memberId && m.getEffectiveStatus() == MembershipStatus.ACTIVE)
                return true;
        return false;
    }
    // Find a membership plan by ID.
    private MembershipPlan findPlan(int planId) {
        for (MembershipPlan plan : store.getPlans()) {
            if (plan.getId() == planId) {
                return plan;
            }
        }

        return null;
    }

    // Find a membership by ID.
    public Membership findMembershipById(int membershipId) {
        for (Membership membership : store.getMemberships()) {
            if (membership.getId() == membershipId) {
                return membership;
            }
        }

        return null;
    }

    // Check whether a membership is active.
    public boolean isActive(int membershipId) {
        Membership membership = findMembershipById(membershipId);

        return membership != null
                && membership.getEffectiveStatus() == MembershipStatus.ACTIVE;
    }

    // Register a new membership.
    public Membership registerMembership(int memberId, int planId) {
        Member member = findMember(memberId);

        if (member == null) {
            throw new IllegalArgumentException("Member not found.");
        }

        MembershipPlan plan = findPlan(planId);

        if (plan == null) {
            throw new IllegalArgumentException("Membership plan not found.");
        }

        validatePlan(plan);

        // A member cannot have two active memberships.
        for (Membership membership : store.getMemberships()) {
            if (membership.getMemberId() == memberId
                    && membership.getEffectiveStatus() == MembershipStatus.ACTIVE) {
                throw new IllegalArgumentException(
                        "This member already has an active membership."
                );
            }
        }

        LocalDate today = LocalDate.now();

        Membership membership = new Membership(
                store.nextId(store.getMemberships()),
                memberId,
                planId,
                today,
                today.plusDays(plan.getDurationDays()),
                MembershipStatus.ACTIVE
        );

        store.getMemberships().add(membership);

        // Create a payment for the new membership.
        Payment payment = new Payment(
                store.nextId(store.getPayments()),
                membership.getId(),
                plan.getPrice(),
                today
        );

        store.getPayments().add(payment);
        store.save();

        return membership;
    }

    // Renew an existing membership.
    public Membership renewMembership(int membershipId, int planId) {
        Membership membership = findMembershipById(membershipId);

        if (membership == null) {
            throw new IllegalArgumentException("Membership not found.");
        }

        if (membership.getEffectiveStatus() == MembershipStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "A cancelled membership cannot be renewed. "
                            + "Register a new membership instead."
            );
        }

        MembershipPlan plan = findPlan(planId);

        if (plan == null) {
            throw new IllegalArgumentException("Membership plan not found.");
        }

        validatePlan(plan);

        LocalDate today = LocalDate.now();
        LocalDate newStartDate;
        LocalDate baseDate;

        if (membership.getEffectiveStatus() == MembershipStatus.ACTIVE) {
            // Continue from the current membership's end date.
            baseDate = membership.getEndDate();
            newStartDate = membership.getStartDate();
        } else {
            // Restart an expired membership from today.
            baseDate = today;
            newStartDate = today;
        }

        membership.setPlanId(planId);
        membership.setStartDate(newStartDate);
        membership.setEndDate(
                baseDate.plusDays(plan.getDurationDays())
        );
        membership.setStatus(MembershipStatus.ACTIVE);

        // Record the renewal payment.
        Payment payment = new Payment(
                store.nextId(store.getPayments()),
                membership.getId(),
                plan.getPrice(),
                today
        );

        store.getPayments().add(payment);
        store.save();

        return membership;
    }

    // Cancel a membership without deleting its record.
    public void cancelMembership(int membershipId) {
        Membership membership = findMembershipById(membershipId);

        if (membership == null) {
            throw new IllegalArgumentException("Membership not found.");
        }

        if (membership.getEffectiveStatus() == MembershipStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "This membership is already cancelled."
            );
        }

        membership.setStatus(MembershipStatus.CANCELLED);
        store.save();
    }

    // Return all memberships belonging to a specific member.
    public List<Membership> listMemberMemberships(int memberId) {
        if (findMember(memberId) == null) {
            throw new IllegalArgumentException("Member not found.");
        }

        List<Membership> result = new ArrayList<>();

        for (Membership membership : store.getMemberships()) {
            if (membership.getMemberId() == memberId) {
                result.add(membership);
            }
        }

        return result;
    }

    // Return all memberships.
    public List<Membership> listAllMemberships() {
        return new ArrayList<>(store.getMemberships());
    }

    // Refresh the stored statuses of all memberships.
    public void refreshStatuses() {
        LocalDate today = LocalDate.now();
        boolean changed = false;

        for (Membership membership : store.getMemberships()) {

            // A canceled membership must remain canceled.
            if (membership.getStatus() == MembershipStatus.CANCELLED) {
                continue;
            }

            MembershipStatus newStatus = membership.getEndDate().isBefore(today) ? MembershipStatus.EXPIRED : MembershipStatus.ACTIVE;

            if (membership.getStatus() != newStatus) {
                membership.setStatus(newStatus);
                changed = true;
            }
        }

        if (changed) {
            store.save();
        }
    }

    // Validate a membership plan.
    private void validatePlan(MembershipPlan plan) {
        if (plan.getDurationDays() <= 0 || plan.getPrice() < 0) {
            throw new IllegalArgumentException( "The plan must have a positive duration " + "and a non-negative price.");
        }
    }
}
