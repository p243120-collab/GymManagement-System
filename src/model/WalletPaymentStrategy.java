package model;

/**
 * Purpose: New mobile wallet payment method added without modifying Payment or GymService (OCP proof).
 */
public class WalletPaymentStrategy implements PaymentStrategy {
    private String reference = "";

    @Override
    public String getModeName() {
        return "WALLET";
    }

    @Override
    public boolean process(int paymentId, double amount, String walletAccount, String pin) {
        boolean validAccount = walletAccount != null && walletAccount.matches("\\d{11,16}");
        boolean validPin = pin != null && pin.matches("\\d{4}");
        if (validAccount && validPin && amount > 0) {
            reference = "WLT" + (100000 + paymentId);
            return true;
        }
        return false;
    }

    @Override
    public String getReference() {
        return reference;
    }
}