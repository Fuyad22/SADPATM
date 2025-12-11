package org.example;

import java.util.List;

/**
 * Facade pattern implementation that provides a simplified interface
 * for ATM operations. Coordinates between ATMSession and BankAccount.
 */
public class ATMFacade {
    private final ATMSession session;
    
    public ATMFacade() {
        this.session = ATMSession.getInstance();
    }
    
    /**
     * Initializes the ATM with a bank account.
     * @param initialBalance Starting balance
     * @param pin Account PIN
     */
    public void initializeATM(double initialBalance, String pin) {
        BankAccount account = new BankAccount(initialBalance, pin);
        session.initializeSession(account);
    }
    
    /**
     * Authenticates a user with their PIN.
     * @param pin The PIN to validate
     * @return Result message indicating success or remaining attempts
     */
    public String authenticateUser(String pin) {
        if (session.isLocked()) {
            return "Account locked due to too many failed attempts.";
        }
        
        if (session.validatePin(pin)) {
            return "Authentication successful.";
        } else {
            int remaining = session.getRemainingAttempts();
            if (remaining > 0) {
                return "Incorrect PIN. Attempts remaining: " + remaining;
            } else {
                return "Account locked. Too many failed attempts.";
            }
        }
    }
    
    /**
     * Checks if the session is locked.
     * @return true if locked, false otherwise
     */
    public boolean isSessionLocked() {
        return session.isLocked();
    }
    
    /**
     * Gets the current account balance.
     * @return Balance as a formatted string
     */
    public String checkBalance() {
        BankAccount account = session.getCurrentAccount();
        if (account == null) {
            return "No active session.";
        }
        return String.format("Your current balance is: $%.2f", account.getBalance());
    }
    
   



    public String deposit(double amount) {
        BankAccount account = session.getCurrentAccount();
        if (account == null) {
            return "No active session.";
        }
        return account.deposit(amount);
    }
    
   

    
    public String withdraw(double amount) {
        BankAccount account = session.getCurrentAccount();
        if (account == null) {
            return "No active session.";
        }
        return account.withdraw(amount);
    }
    
    /**
     * Gets the transaction history.
     * @return List of transaction strings
     */
    public List<String> getTransactionHistory() {
        BankAccount account = session.getCurrentAccount();
        if (account == null) {
            return List.of("No active session.");
        }
        return account.getTransactionHistory();
    }
    
    /**
     * Gets the complete transaction history from the CSV file.
     * @return List of all transactions
     */
    public List<String> getCompleteTransactionHistory() {
        BankAccount account = session.getCurrentAccount();
        if (account == null) {
            return List.of("No active session.");
        }
        return account.getCompleteTransactionHistory();
    }
    
    /**
     * Changes the account PIN.
     * @param oldPin Current PIN
     * @param newPin New PIN to set
     * @return true if successful, false otherwise
     */
    public boolean changePin(String oldPin, String newPin) {
        BankAccount account = session.getCurrentAccount();
        if (account == null) {
            return false;
        }
        return account.changePin(oldPin, newPin);
    }
    
    /**
     * Gets the current balance as a double.
     * @return The balance amount
     */
    public double getBalance() {
        BankAccount account = session.getCurrentAccount();
        if (account == null) {
            return 0.0;
        }
        return account.getBalance();
    }
    
    /**
     * Ends the current session.
     */
    public void endSession() {
        session.endSession();
    }
}
