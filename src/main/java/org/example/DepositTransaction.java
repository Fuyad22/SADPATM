package org.example;

/**
 * Leaf component in the Composite pattern - represents a deposit transaction.
 */
public class DepositTransaction implements Transaction {
    private final double amount;
    
    public DepositTransaction(double amount) {
        this.amount = amount;
    }
    
    @Override
    public String execute(BankAccount account) {
        return account.deposit(amount);
    }
    
    @Override
    public String getDescription() {
        return String.format("Deposit: $%.2f", amount);
    }
    
    public double getAmount() {
        return amount;
    }
}
