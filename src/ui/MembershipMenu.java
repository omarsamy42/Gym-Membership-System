package ui;

import java.util.List;
import java.util.Scanner;

import model.Membership;
import model.User;
import storage.DataStore;
import service.MembershipService;

/**
 * Membership menu.
 * Owner: Person 3.
 */
public class MembershipMenu extends BaseMenu {

    private final MembershipService membershipService;

    public MembershipMenu(Scanner in, DataStore store, User currentUser) {
        super(in, store, currentUser);
        this.membershipService = new MembershipService(store);
    }

    @Override
    public void show() {
        while (true) {
            System.out.println("\n---- Membership Menu ----");
            System.out.println("1. View All Memberships");
            System.out.println("2. Search Membership by ID");
            System.out.println("3. View Memberships by Member ID");
            System.out.println("4. Register New Membership");
            System.out.println("5. Renew Membership");
            System.out.println("6. Cancel Membership");
            System.out.println("7. Check Active Membership");
            System.out.println("8. Refresh Membership Statuses");
            System.out.println("0. Back");

            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {

                    case 1:
                        viewAllMemberships();
                        break;

                    case 2:
                        searchMembershipById();
                        break;

                    case 3:
                        viewMembershipsByMemberId();
                        break;

                    case 4:
                        registerMembership();
                        break;

                    case 5:
                        renewMembership();
                        break;

                    case 6:
                        cancelMembership();
                        break;

                    case 7:
                        checkActiveMembership();
                        break;

                    case 8:
                        refreshMembershipStatuses();
                        break;

                    case 0:
                        return;

                    default:
                        System.out.println("Invalid choice. Please try again.");
                }

            }
            catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    /**
     * Display all memberships.
     */
    private void viewAllMemberships() {

        List<Membership> memberships = membershipService.listAllMemberships();

        System.out.println("\n---- All Memberships ----");

        if (memberships.isEmpty()) {
            System.out.println("No memberships found.");
            return;
        }

        for (Membership membership : memberships) {
            System.out.println(membership);
        }
    }

    /**
     * Search for a membership by ID.
     */
    private void searchMembershipById() {

        int id = readInt("Enter Membership ID: ");

        Membership membership = membershipService.findMembershipById(id);

        if (membership == null) {
            System.out.println("Membership not found.");
            return;
        }

        System.out.println("\nMembership found:");
        System.out.println(membership);
    }

    /**
     * Display memberships belonging to a specific member.
     */
    private void viewMembershipsByMemberId() {

        int memberId = readInt("Enter Member ID: ");

        List<Membership> memberships =
                membershipService.listMemberMemberships(memberId);

        System.out.println("\n---- Memberships for Member ID " + memberId + " ----");

        if (memberships.isEmpty()) {
            System.out.println("No memberships found for this member.");
            return;
        }

        for (Membership membership : memberships) {
            System.out.println(membership);
        }
    }

    /**
     * Register a new membership.
     */
    private void registerMembership() {

        System.out.println("\n---- Register Membership ----");

        int memberId = readInt("Enter Member ID: ");
        int planId = readInt("Enter Membership Plan ID: ");

        Membership membership = membershipService.registerMembership(memberId, planId);

        System.out.println("Membership registered successfully!");
        System.out.println(membership);
    }

    /**
     * Renew an existing membership.
     */
    private void renewMembership() {

        System.out.println("\n---- Renew Membership ----");

        int membershipId = readInt("Enter Membership ID: ");
        int planId = readInt("Enter New Plan ID: ");

        Membership membership = membershipService.renewMembership(membershipId, planId);
        System.out.println("Membership renewed successfully!");
        System.out.println(membership);
    }

    /**
     * Cancel a membership.
     */
    private void cancelMembership() {

        System.out.println("\n---- Cancel Membership ----");

        int membershipId = readInt("Enter Membership ID: ");

        membershipService.cancelMembership(membershipId);

        System.out.println("Membership cancelled successfully.");
    }

    /**
     * Check whether a membership is active.
     */
    private void checkActiveMembership() {

        System.out.println("\n---- Check Membership Status ----");

        int membershipId = readInt("Enter Membership ID: ");

        Membership membership = membershipService.findMembershipById(membershipId);

        if (membership == null) {
            System.out.println("Membership not found.");
            return;
        }

        if (membershipService.isActive(membershipId)) {
            System.out.println("Membership is ACTIVE.");
        }
        else {
            System.out.println("Membership is NOT ACTIVE. Status: " + membership.getEffectiveStatus());
        }
    }

    /**
     * Refresh stored membership statuses.
     */
    private void refreshMembershipStatuses() {

        membershipService.refreshStatuses();

        System.out.println("Membership statuses refreshed successfully.");
    }
}