package model;

/**
 * Purpose: Subscription bill including 10% tax; implements Printable only (ISP).
 */
public class Invoice implements Printable {
    public static final double TAX_RATE = 0.10;

    private int invoiceId;
    private double taxAmount;
    private double totalAmount;
    private int issueDate;
    private boolean paid;
    private int paymentId;
    private int subscriptionId;

    public Invoice(int invoiceId, double grossAmount, int issueDate, int paymentId, int subscriptionId) {
        this.invoiceId = invoiceId;
        this.taxAmount = grossAmount * TAX_RATE;
        this.totalAmount = grossAmount + taxAmount;
        this.issueDate = issueDate;
        this.paymentId = paymentId;
        this.subscriptionId = subscriptionId;
        this.paid = false;
    }

    public Invoice(int invoiceId, double grossAmount, int issueDate) {
        this(invoiceId, grossAmount, issueDate, 0, 0);
    }

    @Override
    public String getPrintableText() {
        return "INVOICE #" + invoiceId + " | Day " + issueDate + " | Tax: Rs." + taxAmount
                + " | Total: Rs." + totalAmount + " | " + (paid ? "PAID" : "UNPAID");
    }

    @Override
    public void printDetails() {
        System.out.println("   " + getPrintableText());
    }

    public boolean markPaid() {
        if (!paid) {
            paid = true;
            return true;
        }
        return false;
    }

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }
    public double getTaxAmount() { return taxAmount; }
    public double getTotalAmount() { return totalAmount; }
    public int getIssueDate() { return issueDate; }
    public void setIssueDate(int issueDate) { this.issueDate = issueDate; }
    public boolean isPaid() { return paid; }
    public int getPaymentId() { return paymentId; }
    public int getSubscriptionId() { return subscriptionId; }
}