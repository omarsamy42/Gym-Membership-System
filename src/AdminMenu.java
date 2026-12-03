package ui;

import java.util.List;
import java.util.Scanner;
import model.*;
import storage.DataStore;
import service.MemberService;
import service.TrainerService;
import service.PlanService;

/** Administrative menu. Owner: Person 2. */
public class AdminMenu extends BaseMenu {
    private final MemberService memService;
    private final TrainerService trService;
    private final PlanService planService;

    public AdminMenu(Scanner in, DataStore store, User currentUser) {
        super(in, store, currentUser);
        this.memService = new MemberService(store);
        this.trService = new TrainerService(store);
        this.planService = new PlanService(store);
    }

    private boolean allowed() {
        return currentUser.getRole() == Role.ADMIN;
    }

    @Override
    public void show() {
        while (true) {
            System.out.println("\n--- Administrative Menu ---");
            System.out.print("1.Members\n 2.Trainers\n 3.Membership Plans\n 0.Back\n");
            int mainChoice = readInt("Your Choose: ");
            try {
                switch (mainChoice) {
                    case 1:
                        showMembers();
                        break;
                    case 2:
                        showTrainer();
                        break;
                    case 3:
                        showPlans();
                        break;
                    case 0:
                        System.out.println("This is the main list,Please enter another number");
                        break;
                    default:
                        System.out.println("Invalid choice!!");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showMembers() {
        System.out.print("1.Add member\n 2.Update member\n 3.Delete member\n 4.Find member\n " +
                "5.Get all members\n 6.Search member\n 0.Back\n");

        int submain = readInt("Your choice: ");
        try {
            switch (submain) {
                case 1:
                    additionM();
                    break;
                case 2:
                    updateM();
                    break;
                case 3:
                    deletionM();
                    break;
                case 4:
                    findM();
                    break;
                case 5:
                    getAllM();
                    break;
                case 6:
                    searchM();
                    break;
                case 0:
                    show();
                    break;
                default:
                    System.out.println("Invalid choice!!");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void showTrainer() {
        System.out.print("1.Add trainer\n 2.Update trainer\n 3.Delete trainer\n 4.Find trainer\n " +
                "5.Get all trainers\n 6.Search trainers\n 0.Back");

        int submain = readInt("Your choice: ");
        try {
            switch (submain) {
                case 1:
                    additionT();
                    break;
                case 2:
                    updateT();
                    break;
                case 3:
                    deletionT();
                    break;
                case 4:
                    findT();
                    break;
                case 5:
                    getAllT();
                    break;
                case 6:
                    searchT();
                    break;
                case 0:
                    show();
                    break;
                default:
                    System.out.println("Invalid choice!!");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void showPlans() {
        System.out.print("1.Create plan\n 2.Update plan\n 3.Find plan\n 5.Get all plans\n 0.Back\n");

        int submain = readInt("Your choice: ");
        try {
            switch (submain) {
                case 1:
                    createP();
                    break;
                case 2:
                    updatep();
                    break;
                case 3:
                    findP();
                case 4:
                    getAllP();
                    break;
                case 0:
                    show();
                    break;
                default:
                    System.out.println("Invalid choice!!");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void additionM() {
        if (!allowed()) {
            System.out.println("Forbidden");
            return;
        }
        String name = readLine("Enter member name: ");
        String phone = readLine("Enter member phone: ");
        String email = readLine("Enter member email: ");
        Member member = memService.addMember(name, phone, email);
        if (member != null) {
            System.out.println("Successful addition");
            System.out.println("Member ID: " + member.getId());
        } else
            System.out.println("Error,Please fill all fields");
    }

    private void updateM() {
        if (!allowed()) {
            System.out.println("Forbidden");
            return;
        }
        int id = readInt("Enter member id: ");
        String name = readLine("Update name: ");
        String phone = readLine("Update phone: ");
        String email = readLine("Update email: ");
        try {
            memService.updateMember(id, name, phone, email);
            System.out.println("Successful update");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void deletionM() {
        if (!allowed()) {
            System.out.println("Forbidden");
            return;
        }
        int id = readInt("Enter member id: ");
        try {
            memService.deleteMember(id);
            System.out.println("Successful deletion");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void findM() {
        int id = readInt("Enter id: ");
        Member member = memService.findMemberById(id);
        if(member != null)
            System.out.println(member);
        else
            System.out.println("Member not found");
    }
    private void getAllM () {
        if(currentUser.getRole() == Role.TRAINER) {
            System.out.println("Forbidden");
            return;
        }
        List<Member> members = memService.getAllMembers();
        if(members.isEmpty()) {
            System.out.println("There are no members yet");
            return;
        }
        for(Member m : members)
            System.out.println(m);
    }

    private void searchM () {
        if(currentUser.getRole() == Role.TRAINER) {
            System.out.println("Forbidden");
            return;
        }
        String keyword = readLine("Enter member: ");
        List<Member> search = memService.searchMembers(keyword);
        if(search.isEmpty())
            System.out.println("No result");
        for(Member s : search)
            System.out.println(s);
    }

    private void additionT () {
        if(!allowed()) {
            System.out.println("Forbidden");
            return;
        }
        String name = readLine("Enter trainer name: ");
        String phone = readLine("Enter trainer phone: ");
        String specialty = readLine("Enter trainer specialty: ");
        Trainer trainer = trService.addTrainer(name, specialty, phone);
        if(trainer != null) {
            System.out.println("Successful addition");
            System.out.println("Trainer id: " + trainer.getId());
        } else
            System.out.println("Error, Please fill all fields");
    }

    private void updateT () {
        if(!allowed()) {
            System.out.println("Forbidden");
            return;
        }
        int id = readInt("Enter id: ");
        String name = readLine("Update name: ");
        String phone = readLine("Update phone: ");
        String specialty = readLine("Update specialty: ");
        try {
            trService.updateTrainer(id, name, specialty, phone);
            System.out.println("Successfully update");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void deletionT () {
        if(!allowed()) {
            System.out.println("Forbidden");
            return;
        }
        int id = readInt("Enter trainer id: ");
        try{
            trService.deleteTrainer(id);
            System.out.println("Successful deletion");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void findT() {
        int id = readInt("Enter id: ");
        Trainer trainer = trService.findTrainerById(id);
        if(trainer != null)
            System.out.println(trainer);
        else
            System.out.println("Trainer not found");
    }

    private void getAllT() {
        if(currentUser.getRole() == Role.TRAINER) {
            System.out.println("Forbidden");
            return;
        }
        List<Trainer> trainers = trService.getAllTrainers();
        if(trainers.isEmpty()) {
            System.out.println("There are no trainer yet");
            return;
        }
        for(Trainer t : trainers)
            System.out.println(t);
    }

    private void searchT() {
        if(currentUser.getRole() == Role.TRAINER) {
            System.out.println("Forbidden");
            return;
        }
        String keyword = readLine("Enter trainer: ");
        List<Trainer> search = trService.searchTrainers(keyword);
        if(search.isEmpty())
            System.out.println("No result");
        for(Trainer s : search)
            System.out.println(s);
    }

    private void createP() {
        if(!allowed()) {
            System.out.println("Forbidden");
            return;
        }
        String name = readLine("Enter plan name: ");
        double price = Double.parseDouble(readLine("Enter price plan: "));
        int durationDays = readInt("Enter number of days: ");
        MembershipPlan plan = planService.createPlan(name, price, durationDays);
        if(plan != null) {
            System.out.println("Successful creation");
            System.out.println("Plan id: " + plan.getId());
        } else {
            System.out.println("Error,Please fill all field");
        }
    }

    private void updatep () {
        if(!allowed()) {
            System.out.println("Forbidden");
            return;
        }
        int id = readInt("Enter plan id: ");
        String name = readLine("Update name: ");
        double price = Double.parseDouble(readLine("Update price: "));
        int durationDays = readInt("Update days: ");
        try {
            planService.updatePlan(id, name, price, durationDays);
            System.out.println("Successful update");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void findP() {
        int id = readInt("Enter id: ");
        MembershipPlan plan = planService.findPlanById(id);
        if(plan != null)
            System.out.println(plan);
        else
            System.out.println("Plan not exist");
    }

    private void getAllP () {
        if(currentUser.getRole() == Role.TRAINER) {
            System.out.println("Forbidden");
            return;
        }
        List<MembershipPlan> plans = planService.getAllPlans();
        if(plans.isEmpty())
            System.out.println("There are no plans yet");
        for(MembershipPlan p : plans)
            System.out.println(p);
    }
}