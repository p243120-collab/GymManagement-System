package service;

import model.Plan;
import model.Subscription;
import model.Trainer;
import model.User;

/**
 * Purpose: Preloads sample plans, trainers, and members so the Swing GUI is populated at startup.
 */
public class SeedDataLoader {
    public static void load(GymService service) {
        service.addPlan(new Plan(1, "Basic", 3000, 1));
        service.addPlan(new Plan(2, "Silver", 2800, 3));
        service.addPlan(new Plan(3, "Gold", 2500, 6));
        service.addPlan(new Plan(4, "Platinum", 2300, 12));

        service.addTrainer(new Trainer("T01", "Hamza Khan", "03211234567", "hamza@gym.com",
                "Strength", 2, new String[] { "Morning", "Evening" }));
        service.addTrainer(new Trainer("T02", "Ayesha Noor", "03337654321", "ayesha@gym.com", "Cardio"));

        User ali = new User("M001", "Ali Khan", "03451234567", "ali@mail.com", 1);
        User sara = new User("M002", "Sara Ahmed", "03121234567", "sara@mail.com", 1, "sara123");
        User bilal = new User("M003", "Usman Tariq", "03005551234", "usman@mail.com", 2);
        User hira = new User("M004", "Hira Malik", "03229876543", "hira@mail.com", 3);

        service.memberRegistration(ali);
        service.memberRegistration(sara);
        service.memberRegistration(bilal);
        service.memberRegistration(hira);

        ali.setSubscription(new Subscription(101, "Basic", 1, 14));      // Active (4 days left on Day 10)
        sara.setSubscription(new Subscription(102, "Basic", 1, 5));      // Expired on Day 10
        bilal.setSubscription(new Subscription(103, "Silver", 2, 92));   // Active
        hira.setSubscription(new Subscription(104, "Gold", 3, 183));     // Active
    }
}