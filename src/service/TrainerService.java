package service;

import model.SessionStatus;
import model.TrainingSession;
import storage.DataStore;
import model.Trainer;

import java.util.ArrayList;
import java.util.List;

public class TrainerService {
    private DataStore store;

    public TrainerService(DataStore store) {
        this.store = store;
    }

    public Trainer addTrainer(String name, String specialty, String phone) {
        if(name == null || name.isBlank() || specialty == null || specialty.isBlank() || phone == null || phone.isBlank())
            return null;

        int id = store.nextId(store.getTrainers());
        Trainer trainer = new Trainer(id,name,specialty,phone);
        store.getTrainers().add(trainer);
        store.save();
        return trainer;
    }

    public Trainer findTrainerById(int id) {
        for(Trainer trainer : store.getTrainers()) {
            if(trainer.getId() == id)
                return trainer;
        }
        return null;
    }

    public void updateTrainer(int id, String name, String specialty, String phone) {
       Trainer trainer = findTrainerById(id);
       if(trainer == null)
           throw new IllegalArgumentException("Trainer not found");
       trainer.setName(name);
       trainer.setSpecialty(specialty);
       trainer.setPhone(phone);
       store.save();
    }

    public void deleteTrainer(int id) {
        Trainer trainer = findTrainerById(id);
        if(trainer == null)
            throw new IllegalArgumentException("Trainer not found");
        for(TrainingSession session : store.getSessions()) {
            if (session.getTrainerId() == id && session.getStatus() == SessionStatus.SCHEDULED)
                throw new IllegalArgumentException("Can't delete: trainer has a scheduled session");
        }
        store.getTrainers().remove(trainer);
        store.save();
    }

    public List<Trainer> getAllTrainers() {
        return store.getTrainers();
    }

    public List<Trainer> searchTrainers(String keyword) {
        List<Trainer> search = new ArrayList<>();
        for(Trainer trainer : store.getTrainers()) {
                       if(trainer.getName().toLowerCase().contains(keyword.toLowerCase()) || trainer.getPhone().contains(keyword)
            || trainer.getSpecialty().toLowerCase().contains(keyword.toLowerCase()))
                search.add(trainer);
        }
        return search;
    }
}
