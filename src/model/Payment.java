package model;

/**
 * Purpose: Payment record delegating mode execution to PaymentStrategy (OCP).
 */
public class Payment {
    private int paymentId;
    private String mode;
    private boolean status;
    private int time;
    private double amountPaid;
    private String reference;
    private boolean refunded;

    public Payment(int paymentId, String mode, double amountPaid, int time) {
        this.paymentId = paymentId;
        this.mode = mode;
        this.amountPaid = amountPaid;
        this.time = time;
        this.status = false;
        this.reference = "";
        this.refunded = false;
    }

    public Payment(int paymentId, String mode) {
        this(paymentId, mode, 0.0, 0);
    }

    public boolean processPayment(PaymentStrategy strategy, String credential, String securityCode) {
        if (strategy == null) {
            status = false;
            return false;
        }
        this.mode = strategy.getModeName();
        this.status = strategy.process(paymentId, amountPaid, credential, securityCode);
        if (this.status) {
            this.reference = strategy.getReference();
        }
        return this.status;
    }

    public boolean verifyStatus() {
        return status && !refunded;
    }

    public boolean refund() {
        if (status && !refunded) {
            refunded = true;
            return true;
        }
        return false;
    }

    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public boolean getStatus() { return status; }
    public int getTime() { return time; }
    public void setTime(int time) { this.time = time; }
    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }
    public String getReference() { return reference; }
    public boolean isRefunded() { return refunded; }
}