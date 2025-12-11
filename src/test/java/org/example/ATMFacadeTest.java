package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the Facade pattern implementation (ATMFacade).
 */
class ATMFacadeTest {

    private ATMFacade facade;

    @BeforeEach
    void setUp() {
        facade = new ATMFacade();
        facade.initializeATM(1000.00, "1234");
        
        // Clean up log from previous test runs
        File transactionLog = new File("transaction_history.csv");
        if (transactionLog.exists()) {
            transactionLog.delete();
        }
    }

    @AfterEach
    void tearDown() {
        ATMSession.getInstance().reset();
    }

    @Test
    @DisplayName("Should authenticate with correct PIN")
    void testAuthenticateSuccess() {
        String result = facade.authenticateUser("1234");
        assertTrue(result.contains("successful"), "Should authenticate successfully");
    }

    @Test
    @DisplayName("Should reject incorrect PIN and show remaining attempts")
    void testAuthenticateFailure() {
        String result = facade.authenticateUser("0000");
        assertTrue(result.contains("Incorrect"), "Should indicate incorrect PIN");
        assertTrue(result.contains("2"), "Should show 2 remaining attempts");
    }

    @Test
    @DisplayName("Should lock session after 3 failed attempts")
    void testAuthenticationLockout() {
        facade.authenticateUser("0000");
        facade.authenticateUser("0000");
        facade.authenticateUser("0000");
        
        assertTrue(facade.isSessionLocked(), "Session should be locked");
        String result = facade.authenticateUser("1234");
        assertTrue(result.contains("locked"), "Should indicate account is locked");
    }

    @Test
    @DisplayName("Should check balance after authentication")
    void testCheckBalance() {
        facade.authenticateUser("1234");
        String balance = facade.checkBalance();
        assertTrue(balance.contains("1000.00"), "Should show correct balance");
    }

    @Test
    @DisplayName("Should deposit money successfully")
    void testDeposit() {
        facade.authenticateUser("1234");
        String result = facade.deposit(250.00);
        assertTrue(result.contains("Successfully deposited"), "Should confirm deposit");
        assertEquals(1250.00, facade.getBalance(), 0.01, "Balance should increase");
    }

    @Test
    @DisplayName("Should withdraw money successfully")
    void testWithdraw() {
        facade.authenticateUser("1234");
        String result = facade.withdraw(300.00);
        assertTrue(result.contains("Successfully withdrew"), "Should confirm withdrawal");
        assertEquals(700.00, facade.getBalance(), 0.01, "Balance should decrease");
    }

    @Test
    @DisplayName("Should reject withdrawal exceeding balance")
    void testWithdrawInsufficientFunds() {
        facade.authenticateUser("1234");
        String result = facade.withdraw(1500.00);
        assertTrue(result.contains("Insufficient"), "Should reject overdraft");
        assertEquals(1000.00, facade.getBalance(), 0.01, "Balance should remain unchanged");
    }

    @Test
    @DisplayName("Should retrieve transaction history")
    void testGetTransactionHistory() {
        facade.authenticateUser("1234");
        facade.deposit(100.00);
        facade.withdraw(50.00);
        
        List<String> history = facade.getTransactionHistory();
        assertFalse(history.isEmpty(), "History should not be empty");
        assertTrue(history.size() >= 2, "Should have at least 2 transactions");
    }

    @Test
    @DisplayName("Should change PIN successfully")
    void testChangePinSuccess() {
        facade.authenticateUser("1234");
        boolean result = facade.changePin("1234", "5678");
        assertTrue(result, "PIN change should succeed");
        
        // Verify new PIN works
        facade.endSession();
        facade.initializeATM(1000.00, "5678");
        String authResult = facade.authenticateUser("5678");
        assertTrue(authResult.contains("successful"), "New PIN should work");
    }

    @Test
    @DisplayName("Should reject PIN change with wrong old PIN")
    void testChangePinFailure() {
        facade.authenticateUser("1234");
        boolean result = facade.changePin("0000", "5678");
        assertFalse(result, "PIN change should fail with wrong old PIN");
    }

    @Test
    @DisplayName("Should handle operations without active session")
    void testNoActiveSession() {
        facade.endSession();
        String balance = facade.checkBalance();
        assertTrue(balance.contains("No active session"), "Should indicate no session");
    }
}
