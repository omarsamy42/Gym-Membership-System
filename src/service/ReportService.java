package service;

import java.util.scanner;
import model.User;
import storage.DataStore;

public class ReportService {
  private final DataStore store;
  public ReportService(DataStore store){
    this.store = store;
  }
  public java.util.List<String> membershipReport(model.MembershipStatus status){
    java.util.List<String> lines = new java.util.ArrayList<>();
    int count = 0;
    for (model.Membership m : store.getMemberships()){
      if (status = null || m.getEffectiveStatus() == status){
        lines.add(String.format("ID %d | %s | %s | %s to %s | %s",
                  m.getId(), memberName(m.getMemberId()), planName(m.getPlaneId()),
                  m.getStartDate(), m.getEndDate(), m.getEffectiveStatus()));
        count++;
      }
    }
    if(count > 0){
      String type = (status == null) ? "" : status + " ";
      lines.add("Total: " + count + " " + type = "memberships");
    }
    return lines;
  }
  public java.util.List<String> paymentReport(java.time.LocalDate from, java.time.LocalDate to){
    if (from == null || to == null){
      throw new IllegalArgumentException("Both dates are required.");
    }
    if (from.isAfter(to)){
      throw new IllegalArgumentException("The 'from' date cannot be after the 'to' date.");
    }
    java.util.List<model.payment> matches = new java.util.ArrayList<>();
    for (model.payment p : store.getPayments()){
      if (!p.getDate().isBefore(from) && !p.getDate().isAfter(to)){
        matches.add(p);
      }
    }
    matches.sort((a, b) -> a.getDate().compareTo(b.getDate()));
    java.util.List<String> lines = new java.util.ArrayList<>();
    double total = 0;
    for (model.payment p : matches){
      lines.add(String.format("%s | Payment %d | Membership %d | %.2f",
                p.getDate(), p.getId(), p.getMembershipId(), p.getAmount()));
      total += p.getAmount;
    }
    if (!matches.isEmpty()){
      lines.add(String.format("Total: %.2f", total));
    }
    return lines;
  }
  public java.util.List<String> trainingSessionReport(){
    java.util.List<String> lines = new java.ArrayList<>();
    if (store.getTrainers().isEmpty()){
      return lines;
    }
    lines.add("Sessions counted:n SCHEDULED and COMPLETED (cancelled excluded)");
    for (model.Trainer t : store.getTrainers()){
      int count = 0;
      for (model.TrainingSession s :store.getSessions()){
        if (s.getTrainerId() == t.getId() && s.getStatus() != model.SessionStatus.CANCELLED){
          count++;
        }
      }
      lines.add(String.format("ID %d | %s | Sessions: %d", t.getId(), t.getName(), count));
    }
    return lines;
  }
  private String memberName(int id){
    for (model.Member m : store.getMembers()){
      if (m.getId() == id){
        return m.getName();
      }
    }
    return "Unkown member";
  }
  private String planName(int id){
    for (model.MembershipPlan p : store.getPlanes()){
      if (p.getId() == id){
        return p.getName();
      }
    }
    return "Unkown plan";
  }
}
