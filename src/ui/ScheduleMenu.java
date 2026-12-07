package ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import model.TrainingSession;
import model.User;
import service.SessionService;
import storage.DataStore;

public class ScheduleMenu extends BaseMenu {
    private final SessionService sessionService;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ScheduleMenu(Scanner in, DataStore store, User currentUser) {
        super(in, store, currentUser);
        this.sessionService = new SessionService(store);
    }

    @Override
    public void show() {
        while (true) {
            System.out.println("\n--- Training Schedule ---");
            System.out.println("1) Book a session");
            System.out.println("2) Change a session");
            System.out.println("3) Cancel a session");
            System.out.println("4) List sessions by trainer");
            System.out.println("5) List sessions by member");
            System.out.println("6) List all");
            System.out.println("0) Back");
            System.out.print("Choice: ");

            String choice = in.nextLine().trim();
            if (choice.equals("0")) {
                return;
            } else if (choice.equals("1")) {
                bookSessionMenu();
            } else if (choice.equals("2")) {
                changeSessionMenu();
            } else if (choice.equals("3")) {
                cancelSessionMenu();
            } else if (choice.equals("4")) {
                listByTrainerMenu();
            } else if (choice.equals("5")) {
                listByMemberMenu();
            } else if (choice.equals("6")) {
                listAllMenu();
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void bookSessionMenu() {
        try {
            System.out.print("Member ID: ");
            int memberId = Integer.parseInt(in.nextLine().trim());

            System.out.print("Trainer ID: ");
            int trainerId = Integer.parseInt(in.nextLine().trim());

            System.out.print("Start (yyyy-MM-dd HH:mm): ");
            LocalDateTime start = LocalDateTime.parse(in.nextLine().trim(), FORMATTER);

            System.out.print("End (yyyy-MM-dd HH:mm): ");
            LocalDateTime end = LocalDateTime.parse(in.nextLine().trim(), FORMATTER);

            TrainingSession created = sessionService.bookSession(memberId, trainerId, start, end);
            System.out.println("Booked: " + created);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd HH:mm");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void changeSessionMenu() {
        try {
            System.out.print("Session ID: ");
            int sessionId = Integer.parseInt(in.nextLine().trim());

            System.out.print("New Trainer ID: ");
            int trainerId = Integer.parseInt(in.nextLine().trim());

            System.out.print("New Start (yyyy-MM-dd HH:mm): ");
            LocalDateTime start = LocalDateTime.parse(in.nextLine().trim(), FORMATTER);

            System.out.print("New End (yyyy-MM-dd HH:mm): ");
            LocalDateTime end = LocalDateTime.parse(in.nextLine().trim(), FORMATTER);

            sessionService.updateSession(sessionId, trainerId, start, end);
            System.out.println("Session updated.");
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd HH:mm");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void cancelSessionMenu() {
        try {
            System.out.print("Session ID: ");
            int sessionId = Integer.parseInt(in.nextLine().trim());

            sessionService.cancelSession(sessionId);
            System.out.println("Session cancelled.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void listByTrainerMenu() {
        try {
            System.out.print("Trainer ID: ");
            int trainerId = Integer.parseInt(in.nextLine().trim());
            printSessions(sessionService.getSessionsByTrainer(trainerId));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void listByMemberMenu() {
        try {
            System.out.print("Member ID: ");
            int memberId = Integer.parseInt(in.nextLine().trim());
            printSessions(sessionService.getSessionsByMember(memberId));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void listAllMenu() {
        printSessions(sessionService.getAllSessions());
    }

    private void printSessions(List<TrainingSession> sessions) {
        if (sessions.isEmpty()) {
            System.out.println("No sessions found.");
            return;
        }
        for (TrainingSession s : sessions) {
            System.out.println(s);
        }
    }
}

