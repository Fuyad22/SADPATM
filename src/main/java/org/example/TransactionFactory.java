package org.example;

/**
 * Factory pattern implementation for creating Transaction objects.
 * Centralizes transaction creation logic and makes it easy to add new transaction types.
 */
public class TransactionFactory {
    
    /**
     * Creates a transaction based on type and amount.
     * @param type The type of transaction ("DEPOSIT", "WITHDRAWAL", "COMPOSITE")
     * @param amount The transaction amount
     * @return A Transaction object
     * @throws IllegalArgumentException if type is invalid
     */
    public static Transaction createTransaction(String type, double amount) {
        switch (type.toUpperCase()) {
            case "DEPOSIT":
                return new DepositTransaction(amount);
            case "WITHDRAWAL":
            case "WITHDRAW":
                return new WithdrawalTransaction(amount);
            default:
                throw new IllegalArgumentException("Unknown transaction type: " + type);
        }
    }
    
    /**
     * Creates a composite transaction with a description.
     * @param description Description for the composite transaction
     * @return A CompositeTransaction object
     */
    public static CompositeTransaction createCompositeTransaction(String description) {
        return new CompositeTransaction(description);
    }
    
    /**
     * Creates a predefined bundle transaction (deposit + withdrawal).
     * @param depositAmount Amount to deposit
     * @param withdrawAmount Amount to withdraw
     * @return A CompositeTransaction with both operations
     */
    public static CompositeTransaction createBundleTransaction(double depositAmount, double withdrawAmount) {
        CompositeTransaction bundle = new CompositeTransaction("Bundle Transaction");
        bundle.addTransaction(new DepositTransaction(depositAmount));
        bundle.addTransaction(new WithdrawalTransaction(withdrawAmount));
        return bundle;
    }
    
    /**
     * Creates a savings plan transaction (multiple deposits).
     * @param amounts Variable number of deposit amounts
     * @return A CompositeTransaction with all deposits
     */
    public static CompositeTransaction createSavingsPlan(double... amounts) {
        CompositeTransaction savingsPlan = new CompositeTransaction("Savings Plan");
        for (double amount : amounts) {
            savingsPlan.addTransaction(new DepositTransaction(amount));
        }
        return savingsPlan;
    }
}
