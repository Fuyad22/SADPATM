package org.example;


public class ATMSession {
    private static ATMSession instance;
    private static final int MAX_PIN_ATTEMPTS = 3;
    
    private BankAccount currentAccount;
    private int pinAttempts;
    private boolean isLocked;
    
    // Private constructor prevents external instantiation
    private ATMSession() {
        this.pinAttempts = 0;
        this.isLocked = false;
    }
    
    
     
    public static synchronized ATMSession getInstance() {
        if (instance == null) {
            instance = new ATMSession();
        }
        return instance;
    }
    
    /**
     * Initializes a session with a bank account.
     * @param account The bank account for this session
     */
    public void initializeSession(BankAccount account) {
        this.currentAccount = account;
        this.pinAttempts = 0;
        this.isLocked = false;
    }
    
    /**
     * Validates the PIN and tracks failed attempts.
     * @param pin The PIN to validate
     * @return true if PIN is valid, false otherwise
     */
    public boolean validatePin(String pin) {
        if (isLocked) {
            return false;
        }
        
        if (currentAccount != null && currentAccount.validatePin(pin)) {
            pinAttempts = 0;
            return true;
        } else {
            pinAttempts++;
            if (pinAttempts >= MAX_PIN_ATTEMPTS) {
                isLocked = true;
            }
            return false;
        }
    }
    
    /**
     * Gets the current bank account.
     * @return The current BankAccount
     */
    public BankAccount getCurrentAccount() {
        return currentAccount;
    }
    
    /**
     * Gets the number of remaining PIN attempts.
     * @return Number of attempts remaining
     */
    public int getRemainingAttempts() {
        return MAX_PIN_ATTEMPTS - pinAttempts;
    }
    
    /**
     * Checks if the session is locked due to failed PIN attempts.
     * @return true if locked, false otherwise
     */
    public boolean isLocked() {
        return isLocked;
    }
    
    /**
     * Resets the session (useful for testing).
     */
    public void reset() {
        this.currentAccount = null;
        this.pinAttempts = 0;
        this.isLocked = false;
    }
    
    /**
     * Terminates the current session.
     */
    public void endSession() {
        this.currentAccount = null;
        this.pinAttempts = 0;
    }
}
