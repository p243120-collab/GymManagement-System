package model;

/**
 * Purpose: Abstraction for notification dispatchers (Dependency Inversion Principle).
 */
public interface NotificationDispatcher {
    boolean dispatch(Notification notification, String recipient);
    String getLastDispatchLog();
}