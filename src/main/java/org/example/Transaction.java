package org.example;

/**
 * Component interface for the Composite pattern.
 * Represents a transaction that can be executed on a bank account.
 */
public interface Transaction {
    /**
     * Executes the transaction on the given bank account.
     * @param account The bank account to execute the transaction on
     * @return Result message describing the outcome
     */
    String execute(BankAccount account);
    
    /**
     * Gets a description of this transaction.
     * @return Description string
     */
    String getDescription();
}
