package model;

/**
 * Purpose: Attendance check-in record for active members.
 */
public class Attendance {
    private int logId;
    private String userId;
    private String dateLabel;
    private String method;
    private boolean verified;

    public Attendance(int logId, String userId, String dateLabel, String method) {
        this.logId = logId;
        this.userId = userId;
        this.dateLabel = dateLabel;
        this.method = method;
        this.verified = false;
    }

    public boolean markAttendance(String memberId) {
        if (memberId != null && memberId.equalsIgnoreCase(this.userId)) {
            this.verified = true;
            return true;
        }
        return false;
    }

    public static int countVisits(Attendance[] logs, int count, String userId) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (logs[i] != null && logs[i].isVerified()
                    && logs[i].getUserId().equalsIgnoreCase(userId)) {
                total++;
            }
        }
        return total;
    }

    public int getLogId() { return logId; }
    public String getUserId() { return userId; }
    public String getDateLabel() { return dateLabel; }
    public String getMethod() { return method; }
    public boolean isVerified() { return verified; }
}