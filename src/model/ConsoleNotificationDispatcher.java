package model;

/**
 * Purpose: Concrete notification dispatcher injected into GymService via constructor.
 */
public class ConsoleNotificationDispatcher implements NotificationDispatcher {
    private String lastDispatchLog = "";

    @Override
    public boolean dispatch(Notification notification, String recipient) {
        if (notification == null || recipient == null || recipient.trim().isEmpty()) {
            return false;
        }
        boolean ok = notification.sendNotification(recipient, "EMAIL");
        if (ok) {
            lastDispatchLog = "[EMAIL to " + recipient + "] " + notification.getBody();
        }
        return ok;
    }

    @Override
    public String getLastDispatchLog() {
        return lastDispatchLog;
    }
}