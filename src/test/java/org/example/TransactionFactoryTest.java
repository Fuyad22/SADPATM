package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the Factory pattern implementation (TransactionFactory).
 */
class TransactionFactoryTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount(1000.00, "1234");
        
        // Clean up log from previous test runs
        File transactionLog = new File("transaction_history.csv");
        if (transactionLog.exists()) {
            transactionLog.delete();
        }
    }

    @Test
    @DisplayName("Factory should create deposit transaction")
    void testCreateDepositTransaction() {
        Transaction transaction = TransactionFactory.createTransaction("DEPOSIT", 250.00);
        
        assertNotNull(transaction, "Transaction should not be null");
        assertTrue(transaction instanceof DepositTransaction, "Should be DepositTransaction");
        assertEquals("Deposit: $250.00", transaction.getDescription(), "Description should match");
    }

    @Test
    @DisplayName("Factory should create withdrawal transaction")
    void testCreateWithdrawalTransaction() {
        Transaction transaction = TransactionFactory.createTransaction("WITHDRAWAL", 150.00);
        
        assertNotNull(transaction, "Transaction should not be null");
        assertTrue(transaction instanceof WithdrawalTransaction, "Should be WithdrawalTransaction");
        assertEquals("Withdrawal: $150.00", transaction.getDescription(), "Description should match");
    }

    @Test
    @DisplayName("Factory should accept alternate withdrawal keyword")
    void testCreateWithdrawTransaction() {
        Transaction transaction = TransactionFactory.createTransaction("WITHDRAW", 100.00);
        
        assertNotNull(transaction, "Transaction should not be null");
        assertTrue(transaction instanceof WithdrawalTransaction, "Should be WithdrawalTransaction");
    }

    @Test
    @DisplayName("Factory should be case-insensitive")
    void testCaseInsensitiveType() {
        Transaction deposit1 = TransactionFactory.createTransaction("deposit", 100.00);
        Transaction deposit2 = TransactionFactory.createTransaction("DEPOSIT", 100.00);
        Transaction deposit3 = TransactionFactory.createTransaction("DePosIt", 100.00);
        
        assertTrue(deposit1 instanceof DepositTransaction, "Should handle lowercase");
        assertTrue(deposit2 instanceof DepositTransaction, "Should handle uppercase");
        assertTrue(deposit3 instanceof DepositTransaction, "Should handle mixed case");
    }

    @Test
    @DisplayName("Factory should throw exception for invalid type")
    void testInvalidTransactionType() {
        assertThrows(IllegalArgumentException.class, () -> {
            TransactionFactory.createTransaction("INVALID", 100.00);
        }, "Should throw exception for invalid type");
    }

    @Test
    @DisplayName("Factory should create composite transaction")
    void testCreateCompositeTransaction() {
        CompositeTransaction composite = TransactionFactory.createCompositeTransaction("Test Composite");
        
        assertNotNull(composite, "Composite should not be null");
        assertTrue(composite.getDescription().contains("Test Composite"), "Should have correct description");
    }

    @Test
    @DisplayName("Factory should create bundle transaction")
    void testCreateBundleTransaction() {
        CompositeTransaction bundle = TransactionFactory.createBundleTransaction(500.00, 200.00);
        
        assertNotNull(bundle, "Bundle should not be null");
        assertEquals(2, bundle.getTransactions().size(), "Bundle should have 2 transactions");
        
        String result = bundle.execute(account);
        assertTrue(result.contains("Bundle Transaction"), "Should execute as bundle");
        assertEquals(1300.00, account.getBalance(), 0.01, "Balance should be 1000 + 500 - 200");
    }

    @Test
    @DisplayName("Factory should create savings plan with multiple deposits")
    void testCreateSavingsPlan() {
        CompositeTransaction savingsPlan = TransactionFactory.createSavingsPlan(100.00, 200.00, 300.00);
        
        assertNotNull(savingsPlan, "Savings plan should not be null");
        assertEquals(3, savingsPlan.getTransactions().size(), "Should have 3 deposits");
        
        String result = savingsPlan.execute(account);
        assertTrue(result.contains("Savings Plan"), "Should execute as savings plan");
        assertEquals(1600.00, account.getBalance(), 0.01, "Balance should be 1000 + 100 + 200 + 300");
    }

    @Test
    @DisplayName("Factory should create empty savings plan")
    void testCreateEmptySavingsPlan() {
        CompositeTransaction savingsPlan = TransactionFactory.createSavingsPlan();
        
        assertNotNull(savingsPlan, "Should create empty plan");
        assertEquals(0, savingsPlan.getTransactions().size(), "Should have no transactions");
    }

    @Test
    @DisplayName("Factory-created transactions should execute correctly")
    void testFactoryTransactionExecution() {
        Transaction deposit = TransactionFactory.createTransaction("DEPOSIT", 300.00);
        Transaction withdrawal = TransactionFactory.createTransaction("WITHDRAWAL", 100.00);
        
        String depositResult = deposit.execute(account);
        assertTrue(depositResult.contains("Successfully deposited"), "Deposit should succeed");
        assertEquals(1300.00, account.getBalance(), 0.01, "Balance after deposit");
        
        String withdrawResult = withdrawal.execute(account);
        assertTrue(withdrawResult.contains("Successfully withdrew"), "Withdrawal should succeed");
        assertEquals(1200.00, account.getBalance(), 0.01, "Balance after withdrawal");
    }

    @Test
    @DisplayName("Factory pattern centralizes transaction creation")
    void testFactoryPatternBenefit() {
        // All transactions created through factory - easy to modify or extend
        Transaction t1 = TransactionFactory.createTransaction("DEPOSIT", 100.00);
        Transaction t2 = TransactionFactory.createTransaction("WITHDRAWAL", 50.00);
        CompositeTransaction t3 = TransactionFactory.createBundleTransaction(200.00, 75.00);
        
        // All implement same interface - polymorphism
        assertNotNull(t1, "Factory creates consistent objects");
        assertNotNull(t2, "Factory creates consistent objects");
        assertNotNull(t3, "Factory creates consistent objects");
        
        assertTrue(t1 instanceof Transaction, "All are Transactions");
        assertTrue(t2 instanceof Transaction, "All are Transactions");
        assertTrue(t3 instanceof Transaction, "All are Transactions");
    }
}
