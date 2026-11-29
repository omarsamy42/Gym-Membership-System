package storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import model.*;

/** Loads and saves every list in DataStore as CSV files inside one folder. */
public class FileManager {
    private final Path dir;

    public FileManager(String folder) {
        this.dir = Paths.get(folder);
    }

    public void loadAll(DataStore s) {
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            System.out.println("Could not create data folder: " + e.getMessage());
        }
        load("users.csv", User::fromCsv, s.getUsers());
        load("members.csv", Member::fromCsv, s.getMembers());
        load("trainers.csv", Trainer::fromCsv, s.getTrainers());
        load("plans.csv", MembershipPlan::fromCsv, s.getPlans());
        load("memberships.csv", Membership::fromCsv, s.getMemberships());
        load("payments.csv", Payment::fromCsv, s.getPayments());
        load("sessions.csv", TrainingSession::fromCsv, s.getSessions());
    }

    public void saveAll(DataStore s) {
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            System.out.println("Could not create data folder: " + e.getMessage());
        }
        save("users.csv", s.getUsers(), User::toCsv);
        save("members.csv", s.getMembers(), Member::toCsv);
        save("trainers.csv", s.getTrainers(), Trainer::toCsv);
        save("plans.csv", s.getPlans(), MembershipPlan::toCsv);
        save("memberships.csv", s.getMemberships(), Membership::toCsv);
        save("payments.csv", s.getPayments(), Payment::toCsv);
        save("sessions.csv", s.getSessions(), TrainingSession::toCsv);
    }

    private <T> void load(String file, Function<String, T> parser, List<T> target) {
        Path p = dir.resolve(file);
        if (!Files.exists(p)) return;
        try {
            int lineNo = 0;
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                lineNo++;
                if (line.isBlank()) continue;
                try {
                    target.add(parser.apply(line));
                } catch (RuntimeException e) {
                    System.out.println("Skipping bad line " + lineNo + " in " + file);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + file + ": " + e.getMessage());
        }
    }

    private <T> void save(String file, List<T> list, Function<T, String> toCsv) {
        List<String> lines = new ArrayList<>();
        for (T item : list) lines.add(toCsv.apply(item));
        try {
            Files.write(dir.resolve(file), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not save " + file + ": " + e.getMessage());
        }
    }
}
