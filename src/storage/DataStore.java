package storage;

import java.util.ArrayList;
import java.util.List;
import model.*;

/**
 * Single in-memory source of truth. Services read and modify these lists,
 * then call save() to write everything to disk.
 */
public class DataStore {
    private final List<User> users = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Trainer> trainers = new ArrayList<>();
    private final List<MembershipPlan> plans = new ArrayList<>();
    private final List<Membership> memberships = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final List<TrainingSession> sessions = new ArrayList<>();

    private Runnable saver = () -> {};

    public List<User> getUsers() { return users; }
    public List<Member> getMembers() { return members; }
    public List<Trainer> getTrainers() { return trainers; }
    public List<MembershipPlan> getPlans() { return plans; }
    public List<Membership> getMemberships() { return memberships; }
    public List<Payment> getPayments() { return payments; }
    public List<TrainingSession> getSessions() { return sessions; }

    /** Next free ID for any list: highest existing ID + 1. Use it when creating new objects. */
    public int nextId(List<? extends Identifiable> list) {
        int max = 0;
        for (Identifiable i : list) max = Math.max(max, i.getId());
        return max + 1;
    }

    public void setSaver(Runnable saver) { this.saver = saver; }

    /** Call after every add / update / delete. */
    public void save() { saver.run(); }
}
