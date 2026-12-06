package service;

import model.Membership;
import model.TrainingSession;
import model.MembershipStatus;
import model.SessionStatus;
import storage.DataStore;
import model.Member;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberService {
    private DataStore store;

    public MemberService(DataStore store) {
        this.store = store;
    }

    public Member addMember(String name, String phone, String email) {
        if (name == null || name.isBlank() || phone == null || phone.isBlank() || email == null || email.isBlank())
            return null;

        int id = store.nextId(store.getMembers());
        LocalDate joinDate = LocalDate.now();
        Member member = new Member(id,name,phone,email,joinDate);
        store.getMembers().add(member);
        store.save();
        return member;
    }

    public Member findMemberById(int id) {
        for (Member member : store.getMembers()) {
            if (member.getId() == id)
                return member;
        }
        return null;
    }

    public void updateMember(int id, String name, String phone, String email) {
        Member member = findMemberById(id);
        if(member == null)
            throw new IllegalArgumentException("Member not found");
        if (name == null || name.isBlank() || phone == null || phone.isBlank() || email == null || email.isBlank())
            throw new IllegalArgumentException("Name, phone and email cannot be empty");
        member.setName(name);
        member.setPhone(phone);
        member.setEmail(email);
        store.save();
    }

    public void deleteMember(int id) {
        Member member = findMemberById(id);
        if(member == null)
            throw new IllegalArgumentException("Member not found");
        for(Membership membership : store.getMemberships()) {
            if (membership.getMemberId() == id && membership.getEffectiveStatus() == MembershipStatus.ACTIVE)
                throw new IllegalArgumentException("Can't delete: member has an active membership");
        }
        for(TrainingSession session : store.getSessions()) {
            if(session.getMemberId() == id && session.getStatus() == SessionStatus.SCHEDULED)
                throw new IllegalArgumentException("Can't delete: member has a scheduled session");
        }
        store.getMembers().remove(member);
        store.save();
    }

    public List<Member> getAllMembers() { return store.getMembers(); }

    public List<Member> searchMembers (String keyword) {
        List<Member> search = new ArrayList<>();
        for(Member member : store.getMembers()) {
            if(member.getName().toLowerCase().contains(keyword.toLowerCase()) || member.getPhone().contains(keyword)
                    || member.getEmail().toLowerCase().contains(keyword.toLowerCase()))
                search.add(member);
        }
        return search;
    }

}
