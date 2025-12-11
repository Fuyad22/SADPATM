package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite component in the Composite pattern.
 * Represents a group of transactions that are executed together.
 * Example: A transfer could be a composite of withdrawal + deposit.
 */
public class CompositeTransaction implements Transaction {
    private final List<Transaction> transactions;
    private final String description;
    
    public CompositeTransaction(String description) {
        this.transactions = new ArrayList<>();
        this.description = description;
    }
    
    /**
     * Adds a transaction to this composite.
     * @param transaction The transaction to add
     */
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }
    
    /**
     * Removes a transaction from this composite.
     * @param transaction The transaction to remove
     */
    public void removeTransaction(Transaction transaction) {
        transactions.remove(transaction);
    }
    
    /**
     * Gets all child transactions.
     * @return List of transactions
     */
    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }
    
    @Override
    public String execute(BankAccount account) {
        StringBuilder result = new StringBuilder();
        result.append(description).append(":\n");
        
        for (Transaction transaction : transactions) {
            String txResult = transaction.execute(account);
            result.append(" - ").append(transaction.getDescription())
                  .append(": ").append(txResult).append("\n");
        }
        
        return result.toString();
    }
    
    @Override
    public String getDescription() {
        return description + " (" + transactions.size() + " operations)";
    }
}
