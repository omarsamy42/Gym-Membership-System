package service;

import storage.DataStore;
import model.MembershipPlan;
import java.util.List;

public class PlanService {
    private DataStore store;

    public PlanService(DataStore store) {
        this.store = store;
    }

    public MembershipPlan createPlan(String name, double price, int durationDays) {
        if(name == null || name.isBlank() || price <= 0 || durationDays <= 0)
            return null;

        int id = store.nextId(store.getPlans());
        MembershipPlan plan = new MembershipPlan(id,name,price,durationDays);
        store.getPlans().add(plan);
        store.save();
        return plan;
    }

    public MembershipPlan findPlanById(int id) {
        for(MembershipPlan plan : store.getPlans()) {
            if(plan.getId() == id)
                return plan;
        }
        return null;
    }

    public void updatePlan(int id, String name, double price, int durationDays) {
        MembershipPlan plan = findPlanById(id);
        if(plan == null)
            throw new IllegalArgumentException("Plan not exist");
        
                if(name == null || name.isBlank() || price <= 0 || durationDays <= 0)
            throw new IllegalArgumentException("Invalid plan data");
        plan.setName(name);
        plan.setPrice(price);
        plan.setDurationDays(durationDays);
        store.save();
    }

    public List<MembershipPlan> getAllPlans() {
        return store.getPlans();
    }

}
