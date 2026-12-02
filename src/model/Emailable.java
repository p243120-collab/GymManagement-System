package model;

/**
 * Purpose: Segregated interface for documents supporting digital email delivery (ISP).
 */
public interface Emailable {
    boolean sendDigitalReceipt(String email);
}