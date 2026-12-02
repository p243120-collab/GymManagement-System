package service;

import model.Invoice;
import model.Plan;

/**
 * Purpose: Extracted fee, discount, and tax calculator (Single Responsibility Principle).
 */
public class BillingCalculator {
    public double calculateDiscountAmount(Plan plan, boolean loyalMember) {
        if (plan == null) return 0.0;
        return plan.calculateDiscount(plan.getDuration(), loyalMember);
    }

    public double calculateGrossAmount(Plan plan, boolean loyalMember) {
        if (plan == null) return 0.0;
        double base = plan.getFees() * plan.getDuration();
        return base - calculateDiscountAmount(plan, loyalMember);
    }

    public double calculateTax(double grossAmount) {
        return grossAmount * Invoice.TAX_RATE;
    }

    public double calculateNetTotal(Plan plan, boolean loyalMember) {
        double gross = calculateGrossAmount(plan, loyalMember);
        return gross + calculateTax(gross);
    }
}