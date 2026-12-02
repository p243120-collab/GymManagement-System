package model;

/**
 * Purpose: Notification message entity dispatched via NotificationDispatcher.
 */
public class Notification {
    private int notificationId;
    private int dayCreated;
    private String referenceCode;
    private String body;
    private String recipient;
    private String channel;
    private boolean sent;

    public Notification(int notificationId, int dayCreated, String referenceCode, String body) {
        this.notificationId = notificationId;
        this.dayCreated = dayCreated;
        this.referenceCode = referenceCode;
        this.body = body;
        this.sent = false;
    }

    public Notification(int notificationId, int dayCreated, String body) {
        this(notificationId, dayCreated, "SYS", body);
    }

    public boolean sendNotification(String recipient, String channel) {
        if (recipient == null || recipient.trim().isEmpty()) return false;
        this.recipient = recipient;
        this.channel = channel;
        this.sent = true;
        return true;
    }

    public int getNotificationId() { return notificationId; }
    public int getDayCreated() { return dayCreated; }
    public String getReferenceCode() { return referenceCode; }
    public String getBody() { return body; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getChannel() { return channel; }
    public boolean isSent() { return sent; }
}