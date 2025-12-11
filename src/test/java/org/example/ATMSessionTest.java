package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the Singleton pattern implementation (ATMSession).
 */
class ATMSessionTest {

    private ATMSession session;
    private BankAccount account;

    @BeforeEach
    void setUp() {
        session = ATMSession.getInstance();
        session.reset(); // Ensure clean state
        account = new BankAccount(1000.00, "1234");
        
        // Clean up log from previous test runs
        File transactionLog = new File("transaction_history.csv");
        if (transactionLog.exists()) {
            transactionLog.delete();
        }
    }

    @AfterEach
    void tearDown() {
        session.reset();
    }

    @Test
    @DisplayName("Should return same instance (Singleton pattern)")
    void testSingletonInstance() {
        ATMSession instance1 = ATMSession.getInstance();
        ATMSession instance2 = ATMSession.getInstance();
        assertSame(instance1, instance2, "Both instances should be the same");
    }

    @Test
    @DisplayName("Should initialize session with account")
    void testInitializeSession() {
        session.initializeSession(account);
        assertNotNull(session.getCurrentAccount(), "Account should be set");
        assertEquals(account, session.getCurrentAccount(), "Should be the same account");
    }

    @Test
    @DisplayName("Should validate correct PIN")
    void testValidatePinSuccess() {
        session.initializeSession(account);
        assertTrue(session.validatePin("1234"), "Should validate correct PIN");
        assertEquals(3, session.getRemainingAttempts(), "Attempts should reset after success");
    }

    @Test
    @DisplayName("Should reject incorrect PIN")
    void testValidatePinFailure() {
        session.initializeSession(account);
        assertFalse(session.validatePin("0000"), "Should reject incorrect PIN");
        assertEquals(2, session.getRemainingAttempts(), "Should have 2 attempts remaining");
    }

    @Test
    @DisplayName("Should lock after 3 failed PIN attempts")
    void testPinLockout() {
        session.initializeSession(account);
        session.validatePin("0000"); // Attempt 1
        session.validatePin("0000"); // Attempt 2
        session.validatePin("0000"); // Attempt 3
        
        assertTrue(session.isLocked(), "Session should be locked");
        assertFalse(session.validatePin("1234"), "Should reject even correct PIN when locked");
    }

    @Test
    @DisplayName("Should reset session state")
    void testReset() {
        session.initializeSession(account);
        session.validatePin("0000");
        
        session.reset();
        
        assertNull(session.getCurrentAccount(), "Account should be null after reset");
        assertEquals(3, session.getRemainingAttempts(), "Attempts should reset");
        assertFalse(session.isLocked(), "Should not be locked after reset");
    }

    @Test
    @DisplayName("Should end session")
    void testEndSession() {
        session.initializeSession(account);
        session.endSession();
        assertNull(session.getCurrentAccount(), "Account should be null after ending session");
    }
}
