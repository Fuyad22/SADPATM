package org.example;

/**
 * Leaf component in the Composite pattern - represents a withdrawal transaction.
 */
public class WithdrawalTransaction implements Transaction {
    private final double amount;
    
    public WithdrawalTransaction(double amount) {
        this.amount = amount;
    }
    
    @Override
    public String execute(BankAccount account) {
        return account.withdraw(amount);
    }
    
    @Override
    public String getDescription() {
        return String.format("Withdrawal: $%.2f", amount);
    }
    
    public double getAmount() {
        return amount;
    }
}
