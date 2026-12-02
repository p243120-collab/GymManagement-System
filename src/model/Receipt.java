package model;

/**
 * Purpose: Payment receipt implementing both segregated interfaces Printable and Emailable (ISP).
 */
public class Receipt implements Printable, Emailable {
    private String receiptNum;
    private int timeIssue;
    private double amountReceived;
    private String paymentRef;

    public Receipt(String receiptNum, int timeIssue, double amountReceived, String paymentRef) {
        this.receiptNum = receiptNum;
        this.timeIssue = timeIssue;
        this.amountReceived = amountReceived;
        this.paymentRef = paymentRef;
    }

    public Receipt(Invoice invoice, String paymentRef, int timeIssue) {
        this("RCP-" + invoice.getInvoiceId(), timeIssue, invoice.getTotalAmount(), paymentRef);
    }

    @Override
    public boolean sendDigitalReceipt(String email) {
        if (email != null && email.indexOf('@') > 0) {
            System.out.println("   [Email] Receipt " + receiptNum + " sent to " + email);
            return true;
        }
        return false;
    }

    @Override
    public String getPrintableText() {
        return "RECEIPT " + receiptNum + " | Day " + timeIssue + " | Amount received: Rs."
                + amountReceived + " | Payment ref: " + paymentRef;
    }

    @Override
    public void printDetails() {
        System.out.println("   " + getPrintableText());
    }

    public String getReceiptNum() { return receiptNum; }
    public void setReceiptNum(String receiptNum) { this.receiptNum = receiptNum; }
    public int getTimeIssue() { return timeIssue; }
    public void setTimeIssue(int timeIssue) { this.timeIssue = timeIssue; }
    public double getAmountReceived() { return amountReceived; }
    public void setAmountReceived(double amountReceived) { this.amountReceived = amountReceived; }
    public String getPaymentRef() { return paymentRef; }
    public void setPaymentRef(String paymentRef) { this.paymentRef = paymentRef; }
}