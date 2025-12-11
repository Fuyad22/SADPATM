package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the Composite pattern implementation (Transaction hierarchy).
 */
class TransactionCompositeTest {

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
    @DisplayName("Should execute deposit transaction (Leaf)")
    void testDepositTransaction() {
        Transaction deposit = new DepositTransaction(250.00);
        String result = deposit.execute(account);
        
        assertTrue(result.contains("Successfully deposited"), "Should confirm deposit");
        assertEquals(1250.00, account.getBalance(), 0.01, "Balance should increase");
        assertEquals("Deposit: $250.00", deposit.getDescription(), "Description should match");
    }

    @Test
    @DisplayName("Should execute withdrawal transaction (Leaf)")
    void testWithdrawalTransaction() {
        Transaction withdrawal = new WithdrawalTransaction(300.00);
        String result = withdrawal.execute(account);
        
        assertTrue(result.contains("Successfully withdrew"), "Should confirm withdrawal");
        assertEquals(700.00, account.getBalance(), 0.01, "Balance should decrease");
        assertEquals("Withdrawal: $300.00", withdrawal.getDescription(), "Description should match");
    }

    @Test
    @DisplayName("Should execute composite transaction with multiple operations")
    void testCompositeTransaction() {
        CompositeTransaction composite = new CompositeTransaction("Multi-Operation");
        composite.addTransaction(new DepositTransaction(500.00));
        composite.addTransaction(new WithdrawalTransaction(200.00));
        composite.addTransaction(new DepositTransaction(100.00));
        
        String result = composite.execute(account);
        
        assertTrue(result.contains("Multi-Operation"), "Should show composite description");
        assertEquals(1400.00, account.getBalance(), 0.01, "Final balance should be correct (1000 + 500 - 200 + 100)");
    }

    @Test
    @DisplayName("Should handle composite transaction with failures")
    void testCompositeTransactionWithFailure() {
        CompositeTransaction composite = new CompositeTransaction("Mixed Operations");
        composite.addTransaction(new WithdrawalTransaction(500.00));  // Success
        composite.addTransaction(new WithdrawalTransaction(1000.00)); // Fail - insufficient funds
        
        String result = composite.execute(account);
        
        assertTrue(result.contains("Mixed Operations"), "Should execute all operations");
        assertTrue(result.contains("Insufficient"), "Should show failed transaction");
        assertEquals(500.00, account.getBalance(), 0.01, "Balance after first withdrawal");
    }

    @Test
    @DisplayName("Should add and remove transactions from composite")
    void testCompositeModification() {
        CompositeTransaction composite = new CompositeTransaction("Test Composite");
        Transaction deposit = new DepositTransaction(100.00);
        Transaction withdrawal = new WithdrawalTransaction(50.00);
        
        composite.addTransaction(deposit);
        composite.addTransaction(withdrawal);
        assertEquals(2, composite.getTransactions().size(), "Should have 2 transactions");
        
        composite.removeTransaction(withdrawal);
        assertEquals(1, composite.getTransactions().size(), "Should have 1 transaction after removal");
    }

    @Test
    @DisplayName("Should provide correct description for composite")
    void testCompositeDescription() {
        CompositeTransaction composite = new CompositeTransaction("Bundle Transaction");
        composite.addTransaction(new DepositTransaction(100.00));
        composite.addTransaction(new WithdrawalTransaction(50.00));
        composite.addTransaction(new DepositTransaction(25.00));
        
        String description = composite.getDescription();
        assertTrue(description.contains("Bundle Transaction"), "Should include composite name");
        assertTrue(description.contains("3 operations"), "Should show operation count");
    }

    @Test
    @DisplayName("Should handle empty composite transaction")
    void testEmptyComposite() {
        CompositeTransaction composite = new CompositeTransaction("Empty Composite");
        String result = composite.execute(account);
        
        assertTrue(result.contains("Empty Composite"), "Should show composite description");
        assertEquals(1000.00, account.getBalance(), 0.01, "Balance should remain unchanged");
    }

    @Test
    @DisplayName("Should handle nested composite transactions")
    void testNestedComposite() {
        // Create inner composite
        CompositeTransaction innerComposite = new CompositeTransaction("Inner Operations");
        innerComposite.addTransaction(new DepositTransaction(200.00));
        innerComposite.addTransaction(new WithdrawalTransaction(100.00));
        
        // Create outer composite with the inner composite
        CompositeTransaction outerComposite = new CompositeTransaction("Outer Operations");
        outerComposite.addTransaction(new DepositTransaction(300.00));
        outerComposite.addTransaction(innerComposite);
        
        String result = outerComposite.execute(account);
        
        assertTrue(result.contains("Outer Operations"), "Should show outer composite");
        assertEquals(1400.00, account.getBalance(), 0.01, "Balance should reflect all operations (1000 + 300 + 200 - 100)");
    }
}
