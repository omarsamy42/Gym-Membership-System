package model;

import java.time.LocalDateTime;
import util.Csv;

public class TrainingSession implements Identifiable {
    private int id;
    private int memberId;
    private int trainerId;
    private LocalDateTime start;
    private LocalDateTime end;
    private SessionStatus status;

    public TrainingSession(int id, int memberId, int trainerId, LocalDateTime start,
                           LocalDateTime end, SessionStatus status) {
        this.id = id; this.memberId = memberId; this.trainerId = trainerId;
        this.start = start; this.end = end; this.status = status;
    }

    @Override public int getId() { return id; }
    public int getMemberId() { return memberId; }
    public int getTrainerId() { return trainerId; }
    public void setTrainerId(int trainerId) { this.trainerId = trainerId; }
    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public LocalDateTime getEnd() { return end; }
    public void setEnd(LocalDateTime end) { this.end = end; }
    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }

    /** True if this session's time range overlaps [s, e). Cancelled sessions never overlap. */
    public boolean overlaps(LocalDateTime s, LocalDateTime e) {
        return status != SessionStatus.CANCELLED && s.isBefore(end) && e.isAfter(start);
    }

    public String toCsv() { return Csv.join(id, memberId, trainerId, start, end, status); }

    public static TrainingSession fromCsv(String line) {
        String[] f = Csv.split(line);
        return new TrainingSession(Integer.parseInt(f[0]), Integer.parseInt(f[1]), Integer.parseInt(f[2]),
                LocalDateTime.parse(f[3]), LocalDateTime.parse(f[4]), SessionStatus.valueOf(f[5]));
    }

    @Override public String toString() {
        return String.format("Session#%d | member %d | trainer %d | %s -> %s | %s",
                id, memberId, trainerId, start, end, status);
    }
}
