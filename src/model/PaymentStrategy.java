package model;

/**
 * Purpose: Strategy abstraction for payment modes (Open/Closed Principle).
 */
public interface PaymentStrategy {
    String getModeName();
    boolean process(int paymentId, double amount, String credential, String securityCode);
    String getReference();
}