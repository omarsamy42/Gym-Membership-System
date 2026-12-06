package ui;

import java.util.Scanner;
import model.User;
import storage.DataStore;

/** Reports menu. Owner: Hla Alaa. */
public class ReportMenu extends BaseMenu {
    private final service.ReportService reportService;
    
    public ReportMenu(Scanner in, DataStore store, User currentUser) { 
        super(in, store, currentUser);
        reportService = new service.ReportService(store);
    }

    @Override
    public void show() {
        while(true){
            System.out.println("\n--- Reports ---");
            System.out.println("1) Memberships");
            System.out.println("2) Payments by date");
            System.out.println("3) Trainer sessions");
            System.out.println("0) Back");
            int choice = readInt("Choose: ");
            try{
                switch (choice){
                    case 1 -> showMemberships();
                    case 2 -> showPayments();
                    case 3 -> print(reportService.trainingSessionReport());
                    case 0 -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            }
            catch (java.time.format.DateTimeParseException e){
                System.out.println("Error: enter a real date as YYYY-MM-DD, e.g. 2026-12-03");
            }
            catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    private void showMemberships(){
        System.out.println("1) Active  2) Expired  3) Cancelled  4) All");
        int choice = readInt("Choose: ");
        switch (choice){
            case 1 -> print(reportService.membershipReport(model.MembershipStatus.ACTIVE));
            case 2 -> print(reportService.membershipReport(model.MembershipStatus.EXPIRED));
            case 3 -> print(reportService.membershipReport(model.MembershipStatus.CANCELLED));
            case 4 -> print(reportService.membershipReport(null));
            default -> System.out.println("Invalid choice.");
        }
    }
    private void showPayments(){
        java.time.LocalDate from = java.time.LocalDate.parse(readLine("From date (YYYY-MM-DD): "));
        java.time.LocalDate to = java.time.LocalDate.parse(readLine("To date (YYYY-MM-DD): "));
        print(reportService.paymentReport(from, to));
    }
    private void print(java.util.List<String> lines){
        System.out.println();
        if (lines.isEmpty()){
            System.out.println("No data for this report.");
            return;
        }
        for (String line : lines){
            System.out.println(line);
        }
    }
}
