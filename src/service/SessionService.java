package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.SessionStatus;
import model.TrainingSession;
import storage.DataStore;

public class SessionService {
    private final DataStore store;

    public SessionService(DataStore store) {
        this.store = store;
    }

    public boolean isTrainerAvailable(int trainerId, LocalDateTime start, LocalDateTime end, Integer ignoreSessionId) {
        for (TrainingSession s : store.getSessions()) {
            if (s.getTrainerId() != trainerId) continue;
            if (ignoreSessionId != null && s.getId() == ignoreSessionId) continue;
            if (s.overlaps(start, end)) return false;
        }
        return true;
    }

    public TrainingSession bookSession(int memberId, int trainerId, LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Session must be in the future.");
        }
        if (new MemberService(store).findMemberById(memberId) == null) {
            throw new IllegalArgumentException("Member not found.");
        }
        if (new TrainerService(store).findTrainerById(trainerId) == null) {
            throw new IllegalArgumentException("Trainer not found.");
        }
        if (!new MembershipService(store).hasActiveMembership(memberId)) {
            throw new IllegalStateException("Member has no active membership");
        }
        if (!isTrainerAvailable(trainerId, start, end, null)) {
            throw new IllegalStateException("Trainer is not available at this time.");
        }

        TrainingSession session = new TrainingSession(
                store.nextId(store.getSessions()), memberId, trainerId, start, end, SessionStatus.SCHEDULED
        );
        store.getSessions().add(session);
        store.save();
        return session;
    }

    public void updateSession(int sessionId, int trainerId, LocalDateTime start, LocalDateTime end) {
        TrainingSession session = findSessionById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found.");
        }
        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new IllegalStateException("Only scheduled sessions can be updated.");
        }
        if (start == null || end == null || !start.isBefore(end)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Session must be in the future.");
        }
        if (new TrainerService(store).findTrainerById(trainerId) == null) {
            throw new IllegalArgumentException("Trainer not found.");
        }
        if (!isTrainerAvailable(trainerId, start, end, sessionId)) {
            throw new IllegalStateException("Trainer is not available at this time.");
        }

        session.setTrainerId(trainerId);
        session.setStart(start);
        session.setEnd(end);
        store.save();
    }

    public void cancelSession(int sessionId) {
        TrainingSession session = findSessionById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found.");
        }
        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new IllegalStateException("Only scheduled sessions can be cancelled.");
        }
        session.setStatus(SessionStatus.CANCELLED);
        store.save();
    }

    public TrainingSession findSessionById(int id) {
        for (TrainingSession s : store.getSessions()) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public List<TrainingSession> getSessionsByTrainer(int trainerId) {
        List<TrainingSession> result = new ArrayList<>();
        for (TrainingSession s : store.getSessions()) {
            if (s.getTrainerId() == trainerId) {
                result.add(s);
            }
        }
        return result;
    }

    public List<TrainingSession> getSessionsByMember(int memberId) {
        List<TrainingSession> result = new ArrayList<>();
        for (TrainingSession s : store.getSessions()) {
            if (s.getMemberId() == memberId) {
                result.add(s);
            }
        }
        return result;
    }

    public List<TrainingSession> getAllSessions() {
        return store.getSessions();
    }
}
