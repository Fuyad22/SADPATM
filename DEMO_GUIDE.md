# Quick Reference Guide - SADP Lab Final Demo

## Quick Start

### Running the Application
```bash
cd /path/to/ATM-Machine-main
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.ATMGUI"
```

**Default Credentials**:
- PIN: `1234`
- Initial Balance: $1000.00

## Demonstrating Each Pattern

### 1. Singleton Pattern - ATMSession

**Where to Show**: `ATMSession.java` lines 12-21

**Key Code**:
```java
private static ATMSession instance;
private ATMSession() { } // Private constructor

public static synchronized ATMSession getInstance() {
    if (instance == null) {
        instance = new ATMSession();
    }
    return instance;
}
```

**Demo Points**:
- ✅ Private constructor prevents `new ATMSession()`
- ✅ `getInstance()` always returns same object
- ✅ Thread-safe with `synchronized`
- ✅ Manages session state (PIN attempts, lockout)

**Live Demo**:
1. Open `ATMSessionTest.java`
2. Show `testSingletonInstance()` test
3. Run: `mvn test -Dtest=ATMSessionTest#testSingletonInstance`
4. Explain: Both instances are the exact same object

**Real Usage in App**:
- `ATMFacade` calls `ATMSession.getInstance()`
- Ensures only ONE active session across entire application
- Try wrong PIN 3 times → session locks for everyone

---

### 2. Facade Pattern - ATMFacade

**Where to Show**: `ATMFacade.java` lines 1-30

**Key Code**:
```java
public class ATMFacade {
    private final ATMSession session;
    
    public String deposit(double amount) {
        BankAccount account = session.getCurrentAccount();
        if (account == null) {
            return "No active session.";
        }
        return account.deposit(amount);
    }
}
```

**Demo Points**:
- ✅ Simplifies complex subsystem (Session + Account)
- ✅ GUI only needs to know about Facade
- ✅ Returns user-friendly messages
- ✅ Hides complexity of session validation

**Live Demo**:
1. Open `ATMGUI.java` line 147-154 (depositMoney method)
2. Show: `atmFacade.deposit(amount)` - one simple call
3. Open `ATMFacade.java` lines 56-63
4. Show: Facade coordinates Session AND Account behind the scenes

**Comparison**:
```java
// WITHOUT Facade (complex):
ATMSession session = ATMSession.getInstance();
BankAccount account = session.getCurrentAccount();
if (account != null && !session.isLocked()) {
    String result = account.deposit(amount);
    // ... more logic
}

// WITH Facade (simple):
String result = atmFacade.deposit(amount);
```

---

### 3. Composite Pattern - Transaction Hierarchy

**Where to Show**: 
- Interface: `Transaction.java`
- Leaf: `DepositTransaction.java`, `WithdrawalTransaction.java`
- Composite: `CompositeTransaction.java`

**Key Code**:
```java
// Interface
public interface Transaction {
    String execute(BankAccount account);
    String getDescription();
}

// Composite
public class CompositeTransaction implements Transaction {
    private final List<Transaction> transactions;
    
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }
    
    public String execute(BankAccount account) {
        // Execute all child transactions
    }
}
```

**Demo Points**:
- ✅ Treats single & grouped transactions uniformly
- ✅ Leaf nodes: individual operations
- ✅ Composite node: contains multiple operations
- ✅ Can nest composites (composite within composite)

**Live Demo**:
1. Run the application
2. Enter PIN: `1234`
3. Click **"Multi-Transaction"** button
4. Watch it execute: Deposit $100 + Withdraw $50
5. Show code in `ATMGUI.java` lines 218-233 (performCompositeTransaction)

**Code Demo**:
```java
// In performCompositeTransaction():
CompositeTransaction composite = new CompositeTransaction("Multi-Transaction Example");
composite.addTransaction(new DepositTransaction(100.00));
composite.addTransaction(new WithdrawalTransaction(50.00));
// Both executed together!
```

**Test Demo**:
1. Open `TransactionCompositeTest.java`
2. Show `testCompositeTransaction()` line 58-68
3. Run: `mvn test -Dtest=TransactionCompositeTest#testCompositeTransaction`
4. Final balance: $1400 (1000 + 500 - 200 + 100)

---

## Complete Demo Flow (5-7 minutes)

### Part 1: Application Demo (2 min)
1. Run application: `mvn exec:java -Dexec.mainClass="org.example.ATMGUI"`
2. Enter PIN: `1234`
3. Click "Check Balance" → Shows $1000.00
4. Click "Deposit" → Enter $500 → New balance $1500.00
5. Click "Multi-Transaction" → Deposit $100, Withdraw $50
6. Click "Transaction History" → Shows all operations

### Part 2: Singleton Demo (1 min)
1. Open `ATMSession.java`
2. Point to private constructor (line 15)
3. Point to getInstance() method (line 20-26)
4. Open `ATMSessionTest.java`
5. Run singleton test: `mvn test -Dtest=ATMSessionTest#testSingletonInstance`
6. Explain: Both variables point to SAME object

### Part 3: Facade Demo (2 min)
1. Open `ATMGUI.java` line 147
2. Show: Simple call `atmFacade.deposit(amount)`
3. Open `ATMFacade.java` line 56
4. Show: Behind the scenes, it coordinates:
   - Getting session
   - Getting account
   - Validating session
   - Executing deposit
5. Open `ATMFacadeTest.java`
6. Run: `mvn test -Dtest=ATMFacadeTest#testDeposit`

### Part 4: Composite Demo (2 min)
1. Open `Transaction.java` → Show interface
2. Open `DepositTransaction.java` → Show leaf implementation
3. Open `CompositeTransaction.java` → Show composite with List
4. Open `TransactionCompositeTest.java` line 58
5. Run: `mvn test -Dtest=TransactionCompositeTest#testCompositeTransaction`
6. Explain: 3 operations executed as one unit

---

## Test Execution Commands

```bash
# Run all tests
mvn test

# Run individual pattern tests
mvn test -Dtest=ATMSessionTest
mvn test -Dtest=ATMFacadeTest
mvn test -Dtest=TransactionCompositeTest

# Run specific test method
mvn test -Dtest=ATMSessionTest#testSingletonInstance
mvn test -Dtest=ATMFacadeTest#testAuthenticateSuccess
mvn test -Dtest=TransactionCompositeTest#testCompositeTransaction
```

---

## Questions & Answers Prep

### Q: Why use Singleton for ATMSession?
**A**: ATM machines serve one user at a time. Singleton ensures only one active session exists, preventing concurrent access issues and maintaining consistent state (like PIN attempts).

### Q: Why use Facade for ATMFacade?
**A**: Without facade, the GUI would need to directly interact with both ATMSession and BankAccount, managing complex validation logic. Facade simplifies this to single method calls with clear, user-friendly responses.

### Q: Why use Composite for Transactions?
**A**: Real banking often requires multi-step operations (like transfers: withdraw from one account, deposit to another). Composite pattern lets us treat single operations and groups of operations uniformly, making it easy to build complex transaction workflows.

### Q: Can you extend this with more patterns?
**A**: Yes! Possible additions:
- **Observer**: Notify GUI when balance changes
- **Strategy**: Different transaction fee calculations
- **Factory**: Create different account types (Savings, Checking)
- **Decorator**: Add logging/auditing to transactions
- **Command**: Implement undo/redo functionality

### Q: How do patterns work together?
**A**: 
1. GUI uses **Facade** for simple operations
2. Facade uses **Singleton** to get session
3. Facade can execute **Composite** transactions
4. All three patterns cooperate to create clean, maintainable code

---

## File Quick Reference

| Pattern   | Main Class | Test Class | Line Count |
|-----------|-----------|------------|------------|
| Singleton | `ATMSession.java` | `ATMSessionTest.java` | ~90 lines |
| Facade | `ATMFacade.java` | `ATMFacadeTest.java` | ~130 lines |
| Composite | `Transaction.java` + 4 classes | `TransactionCompositeTest.java` | ~200 lines |

## Documentation Files
- `DESIGN_PATTERNS.md` - Comprehensive guide
- `IMPLEMENTATION_SUMMARY.md` - What changed
- `CLASS_DIAGRAM.md` - Visual diagrams
- `.github/copilot-instructions.md` - AI guidelines

---

## Backup Talking Points

If demo fails or time is short:

### 30-Second Elevator Pitch
"I implemented three design patterns in an ATM application: Singleton ensures one session at a time, Facade simplifies complex operations, and Composite allows bundling transactions. Each pattern is tested independently and works together in the GUI."

### Show Code Only (No Running)
1. **Singleton**: Point to `getInstance()` in `ATMSession.java`
2. **Facade**: Point to `deposit()` in `ATMFacade.java` showing coordination
3. **Composite**: Point to `CompositeTransaction.java` with its List of transactions

### Show Tests Only
All tests pass → proves patterns work correctly
```bash
mvn test
# Shows: Tests run: 25+, Failures: 0, Errors: 0
```

---

Good luck with your SADP lab final! 🎓
