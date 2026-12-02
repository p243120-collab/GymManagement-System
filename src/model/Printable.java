package model;

/**
 * Purpose: Segregated interface for financial documents that can be formatted and printed (ISP).
 */
public interface Printable {
    String getPrintableText();
    void printDetails();
}