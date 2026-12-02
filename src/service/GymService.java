package service;

import model.Attendance;
import model.Invoice;
import model.Notification;
import model.NotificationDispatcher;
import model.Payment;
import model.PaymentStrategy;
import model.Plan;
import model.Receipt;
import model.Role;
import model.Subscription;
import model.Trainer;
import model.User;

/**
 * Purpose: High-level service coordinating gym workflows via constructor-injected
 * NotificationDispatcher (DIP), BillingCalculator (SRP), and PaymentStrategy (OCP).
 */
public class GymService {
    private int serviceId;
    private String lastTransactionId;
    private boolean flag;
    private int currentDay;
    private String lastMessage;

    private User[] users;
    private int userCount;
    private Plan[] plans;
    private int planCount;
    private Trainer[] trainers;
    private int trainerCount;
    private Payment[] payments;
    private int paymentCount;
    private Receipt[] receipts;
    private int receiptCount;
    private Notification[] notifications;
    private int notificationCount;
    private Attendance[] logs;
    private int logCount;
    private Invoice[] invoices;
    private int invoiceCount;

    private Role registrarRole;
    private NotificationDispatcher dispatcher;
    private BillingCalculator billingCalculator;

    public GymService(int serviceId, int startDay, Role registrarRole,
                      NotificationDispatcher dispatcher, BillingCalculator billingCalculator) {
        this.serviceId = serviceId;
        this.currentDay = startDay;
        this.registrarRole = registrarRole;
        this.dispatcher = dispatcher;
        this.billingCalculator = billingCalculator;
        this.lastTransactionId = "none";
        this.flag = false;
        this.lastMessage = "";
        this.users = new User[50];
        this.plans = new Plan[10];
        this.trainers = new Trainer[10];
        this.payments = new Payment[100];
        this.invoices = new Invoice[100];
        this.receipts = new Receipt[100];
        this.notifications = new Notification[200];
        this.logs = new Attendance[200];
    }

    public void addPlan(Plan plan) {
        if (planCount < plans.length) plans[planCount++] = plan;
    }

    public void addTrainer(Trainer trainer) {
        if (trainerCount < trainers.length) trainers[trainerCount++] = trainer;
    }

    public static User searchUser(User[] list, int count, String userId) {
        for (int i = 0; i < count; i++) {
            if (list[i].getId().equalsIgnoreCase(userId)) return list[i];
        }
        return null;
    }

    public static int countActiveMembers(User[] list, int count, int today) {
        int active = 0;
        for (int i = 0; i < count; i++) {
            if (list[i].hasActiveSubscription(today)) active++;
        }
        return active;
    }

    public User findUser(String userId) {
        return searchUser(users, userCount, userId);
    }

    public Plan findPlan(int planId) {
        for (int i = 0; i < planCount; i++) {
            if (plans[i].getPlanId() == planId) return plans[i];
        }
        return null;
    }

    public Trainer findTrainer(String trainerId) {
        for (int i = 0; i < trainerCount; i++) {
            if (trainers[i].getId().equalsIgnoreCase(trainerId)) return trainers[i];
        }
        return null;
    }

    public boolean memberRegistration(User user) {
        if (!registrarRole.verifyPermission("REGISTER")) {
            lastMessage = "Registration denied: missing REGISTER permission.";
            return false;
        }
        if (findUser(user.getId()) != null) {
            lastMessage = "Registration failed: ID " + user.getId() + " already exists.";
            return false;
        }
        if (userCount >= users.length) {
            lastMessage = "Registration failed: member list is full.";
            return false;
        }
        if (!user.registerUser()) {
            lastMessage = "Registration failed: name must be >= 3 chars and email must contain '@'.";
            return false;
        }
        users[userCount++] = user;
        lastTransactionId = "REG-" + user.getId();
        lastMessage = "Member registered successfully. Unique ID: " + user.getId();
        return true;
    }

    public boolean subscriptionPayment(String userId, int planId, PaymentStrategy strategy,
                                       String credential, String securityCode, boolean loyalMember) {
        User user = findUser(userId);
        if (user == null) {
            lastMessage = "Payment failed: member not found.";
            return false;
        }
        Plan plan = findPlan(planId);
        if (plan == null) {
            lastMessage = "Payment failed: invalid plan selected.";
            return false;
        }

        double gross = billingCalculator.calculateGrossAmount(plan, loyalMember);
        double netTotal = billingCalculator.calculateNetTotal(plan, loyalMember);

        Payment payment = new Payment(paymentCount + 1, strategy.getModeName(), netTotal, currentDay);
        boolean approved = payment.processPayment(strategy, credential, securityCode);
        payments[paymentCount++] = payment;

        if (!approved) {
            flag = true;
            lastMessage = "Payment DECLINED (" + strategy.getModeName() + "). Check credential/PIN format.";
            queueNotification(new Notification(notificationCount + 1, currentDay,
                    "Payment processing failed. Please verify your payment details."), user.getEmail(), true);
            return false;
        }
        flag = false;

        Invoice invoice = new Invoice(invoiceCount + 1, gross, currentDay, payment.getPaymentId(),
                user.getSubscription().getSubscriptionId());
        user.getSubscription().updateSubscription(plan, currentDay);
        if (user.getSubscription().getSubscriptionId() == 0) {
            user.getSubscription().setSubscriptionId(userCount * 100 + paymentCount);
        }

        invoice.markPaid();
        invoices[invoiceCount++] = invoice;

        Receipt receipt = new Receipt(invoice, payment.getReference(), currentDay);
        receipts[receiptCount++] = receipt;
        lastTransactionId = payment.getReference();

        receipt.sendDigitalReceipt(user.getEmail());
        queueNotification(new Notification(notificationCount + 1, currentDay, receipt.getReceiptNum(),
                "Membership renewed (" + plan.getTier() + "). "
                        + user.getSubscription().calculateDaysRemaining(currentDay) + " day(s) remaining."),
                user.getEmail(), true);

        lastMessage = "Payment successful (" + strategy.getModeName() + "). Active until Day "
                + user.getSubscription().getEndDate() + ". " + receipt.getPrintableText();
        return true;
    }

    private void queueNotification(Notification n, String email, boolean sendNow) {
        if (notificationCount < notifications.length) {
            n.setRecipient(email);
            notifications[notificationCount++] = n;
            if (sendNow) dispatcher.dispatch(n, email);
        }
    }

    public int dispatchPending() {
        int dispatched = 0;
        for (int i = 0; i < notificationCount; i++) {
            if (!notifications[i].isSent()
                    && dispatcher.dispatch(notifications[i], notifications[i].getRecipient())) {
                dispatched++;
            }
        }
        return dispatched;
    }

    public boolean checkIn(String userId, String method) {
        User user = findUser(userId);
        if (user == null) {
            lastMessage = "Check-in denied: unknown member ID.";
            return false;
        }
        Subscription sub = user.getSubscription();
        if (sub.getStatus() && sub.getEndDate() < currentDay) {
            sub.markExpired();
        }
        if (user.hasActiveSubscription(currentDay) && logCount < logs.length) {
            Attendance entry = new Attendance(logCount + 1, user.getId(), "Day " + currentDay, method);
            entry.markAttendance(user.getId());
            logs[logCount++] = entry;
            lastMessage = "Check-in OK for " + user.getName() + " (" + method + "). Total visits: "
                    + Attendance.countVisits(logs, logCount, user.getId());
            return true;
        }
        lastMessage = "Check-in denied: subscription of " + user.getName() + " is expired.";
        return false;
    }

    public boolean assignTrainer(String userId, String trainerId, String slot) {
        User user = findUser(userId);
        Trainer trainer = findTrainer(trainerId);
        if (user == null || trainer == null) {
            lastMessage = "Assignment failed: member or trainer not found.";
            return false;
        }
        if (!user.hasActiveSubscription(currentDay)) {
            lastMessage = "Assignment failed: member needs an active subscription.";
            return false;
        }
        if (trainer.checkAvailability(slot) && trainer.assignUser(user.getId())) {
            user.setTrainerId(trainer.getId());
            lastMessage = user.getName() + " assigned to " + trainer.getName() + " (" + slot + ").";
            return true;
        }
        lastMessage = "Assignment failed: slot unavailable, trainer at max capacity, or already assigned.";
        return false;
    }

    public int sendExpiryReminders() {
        int queued = 0;
        for (int i = 0; i < userCount; i++) {
            int left = users[i].getSubscription().calculateDaysRemaining(currentDay);
            if (users[i].hasActiveSubscription(currentDay) && left <= 5) {
                queueNotification(new Notification(notificationCount + 1, currentDay,
                        "Reminder: your membership expires in " + left + " day(s)."),
                        users[i].getEmail(), false);
                queued++;
            }
        }
        return queued;
    }

    public void advanceDays(int days) {
        if (days > 0) currentDay += days;
    }

    public double totalRevenue() {
        double total = 0;
        for (int i = 0; i < invoiceCount; i++) {
            if (invoices[i].isPaid()) total += invoices[i].getTotalAmount();
        }
        return total;
    }

    public int getServiceId() { return serviceId; }
    public String getLastTransactionId() { return lastTransactionId; }
    public boolean isFlag() { return flag; }
    public NotificationDispatcher getDispatcher() { return dispatcher; }
    public BillingCalculator getBillingCalculator() { return billingCalculator; }
    public int getCurrentDay() { return currentDay; }
    public String getLastMessage() { return lastMessage; }
    public User[] getUsers() { return users; }
    public int getUserCount() { return userCount; }
    public Plan[] getPlans() { return plans; }
    public int getPlanCount() { return planCount; }
    public Trainer[] getTrainers() { return trainers; }
    public int getTrainerCount() { return trainerCount; }
    public Invoice[] getInvoices() { return invoices; }
    public int getInvoiceCount() { return invoiceCount; }
    public Receipt[] getReceipts() { return receipts; }
    public int getReceiptCount() { return receiptCount; }
    public Notification[] getNotifications() { return notifications; }
    public int getNotificationCount() { return notificationCount; }
    public Attendance[] getLogs() { return logs; }
    public int getLogCount() { return logCount; }
}