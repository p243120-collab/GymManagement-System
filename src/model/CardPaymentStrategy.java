package model;

/**
 * Purpose: Concrete payment strategy for 16-digit card payments with 3-digit CVV validation.
 */
public class CardPaymentStrategy implements PaymentStrategy {
    private String reference = "";

    @Override
    public String getModeName() {
        return "CARD";
    }

    @Override
    public boolean process(int paymentId, double amount, String cardNumber, String cvv) {
        boolean formatOk = cardNumber != null && cardNumber.matches("\\d{16}")
                && cvv != null && cvv.matches("\\d{3}");
        boolean notDeclined = cardNumber != null && !cardNumber.startsWith("0000");
        if (formatOk && notDeclined && amount > 0) {
            reference = "TXN" + (100000 + paymentId);
            return true;
        }
        return false;
    }

    @Override
    public String getReference() {
        return reference;
    }
}