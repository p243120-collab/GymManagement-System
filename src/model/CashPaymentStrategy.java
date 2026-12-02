package model;

/**
 * Purpose: Concrete payment strategy for over-the-counter cash payments.
 */
public class CashPaymentStrategy implements PaymentStrategy {
    private String reference = "";

    @Override
    public String getModeName() {
        return "CASH";
    }

    @Override
    public boolean process(int paymentId, double amount, String credential, String securityCode) {
        if (amount > 0) {
            reference = "REF" + (100000 + paymentId);
            return true;
        }
        return false;
    }

    @Override
    public String getReference() {
        return reference;
    }
}