# ATM Machine - Design Patterns Implementation

## Overview
This ATM Machine application demonstrates four fundamental software design patterns: **Singleton**, **Facade**, **Composite**, and **Factory**. Built with Java Swing for the GUI and Maven for dependency management.

## Design Patterns

### 1. Singleton Pattern - `ATMSession`
**Problem Solved**: Ensures only one ATM session exists at a time, preventing multiple concurrent sessions and maintaining consistent state.

**Implementation**:
- Private constructor prevents external instantiation
- Static `getInstance()` method provides global access point
- Thread-safe with synchronized access
- Manages PIN validation attempts and session lockout

**Key Code**:
```java
public class ATMSession {
    private static ATMSession instance;
    
    private ATMSession() { }
    
    public static synchronized ATMSession getInstance() {
        if (instance == null) {
            instance = new ATMSession();
        }
        return instance;
    }
}
```

### 2. Facade Pattern - `ATMFacade`
**Problem Solved**: Simplifies complex interactions between GUI, ATMSession, and BankAccount by providing a unified, simplified interface.

**Implementation**:
- Coordinates between ATMSession (session management) and BankAccount (business logic)
- Provides high-level operations like `authenticateUser()`, `deposit()`, `withdraw()`
- Returns user-friendly messages instead of requiring exception handling
- Hides complexity of session validation and account operations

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

### 3. Composite Pattern - Transaction Hierarchy
**Problem Solved**: Allows treating individual transactions and groups of transactions uniformly, enabling complex multi-step operations.

**Implementation**:
- `Transaction` interface defines common operations (`execute()`, `getDescription()`)
- **Leaf nodes**: `DepositTransaction`, `WithdrawalTransaction` - individual operations
- **Composite node**: `CompositeTransaction` - contains and executes multiple transactions
- Supports nested composites for complex transaction workflows

**Structure**:
```
Transaction (interface)
├── DepositTransaction (leaf)
├── WithdrawalTransaction (leaf)
└── CompositeTransaction (composite)
    ├── Can contain multiple Transactions
    └── Supports add/remove operations
```

**Key Code**:
```java
public interface Transaction {
    String execute(BankAccount account);
    String getDescription();
}

public class CompositeTransaction implements Transaction {
    private final List<Transaction> transactions;
    
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }
    
    @Override
    public String execute(BankAccount account) {
        // Execute all child transactions
    }
}
```

## Architecture

```
┌─────────────┐
│   ATMGUI    │  (Presentation Layer)
└──────┬──────┘
       │ uses
       ▼
┌─────────────┐
│  ATMFacade  │  (Facade Pattern - Simplified Interface)
└──────┬──────┘
       │ coordinates
       ▼
┌─────────────┐      ┌──────────────┐
│ ATMSession  │◄────►│ BankAccount  │
│ (Singleton) │      │ (Business)   │
└─────────────┘      └──────────────┘
                             ▲
                             │ uses
                     ┌───────┴────────┐
                     │  Transaction   │  (Composite Pattern)
                     └────────────────┘
                             △
                   ┌─────────┼─────────┐
            ┌──────┴────┐    │    ┌────┴──────┐
            │  Deposit  │    │    │ Withdrawal│
            │Transaction│    │    │Transaction│
            └───────────┘    │    └───────────┘
                      ┌──────┴───────┐
                      │  Composite   │
                      │ Transaction  │
                      └──────────────┘
```

## Features

### Core Functionality
- **Balance Inquiry**: Check current account balance
- **Deposit**: Add money to account
- **Withdrawal**: Remove money from account (with overdraft protection)
- **Transaction History**: View recent transactions (last 10, displayed newest first)
- **PIN Management**: Change PIN with validation (must be 4+ digits)
- **Multi-Transaction**: Demonstration of Composite pattern (deposit $100 + withdraw $50)

### Security Features
- PIN validation required for all operations (via `performActionWithPinCheck()`)
- 3-attempt PIN lockout with account freeze
- Session management via Singleton pattern

### Data Persistence
- In-memory transaction history (last 10 transactions)
- CSV file logging (`transaction_history.csv`) with timestamps
- Dual logging ensures both quick display and permanent record

## Building & Running

### Prerequisites
- Java 22 or higher
- Maven 3.6+

### Commands
```bash
# Compile the project
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass="org.example.ATMGUI"

# Run all tests
mvn test

# Run specific pattern tests
mvn test -Dtest=ATMSessionTest      # Singleton tests
mvn test -Dtest=ATMFacadeTest       # Facade tests
mvn test -Dtest=TransactionCompositeTest  # Composite tests
```

## Testing

### Test Structure
- **`BankAccountTest`**: Original business logic tests
- **`ATMSessionTest`**: Singleton pattern tests (instance uniqueness, session management)
- **`ATMFacadeTest`**: Facade pattern tests (simplified interface, authentication)
- **`TransactionCompositeTest`**: Composite pattern tests (leaf/composite operations)

### Testing Best Practices
```java
@BeforeEach
void setUp() {
    ATMSession.getInstance().reset(); // Critical for Singleton tests
    
    // Clean up CSV to prevent test pollution
    File transactionLog = new File("transaction_history.csv");
    if (transactionLog.exists()) {
        transactionLog.delete();
    }
}
```

## Project Structure

```
ATM-Machine-main/
├── src/
│   ├── main/java/org/example/
│   │   ├── ATMGUI.java              # GUI (uses Facade)
│   │   ├── ATMFacade.java           # Facade Pattern
│   │   ├── ATMSession.java          # Singleton Pattern
│   │   ├── BankAccount.java         # Business Logic
│   │   ├── Transaction.java         # Composite Pattern Interface
│   │   ├── DepositTransaction.java  # Composite Leaf
│   │   ├── WithdrawalTransaction.java # Composite Leaf
│   │   └── CompositeTransaction.java  # Composite Node
│   └── test/java/org/example/
│       ├── BankAccountTest.java
│       ├── ATMSessionTest.java      # Singleton tests
│       ├── ATMFacadeTest.java       # Facade tests
│       └── TransactionCompositeTest.java # Composite tests
├── pom.xml
└── .github/
    └── copilot-instructions.md      # AI agent guidelines
```

## Usage Examples

### Basic Operations (via Facade)
```java
// Initialize ATM
ATMFacade facade = new ATMFacade();
facade.initializeATM(1000.00, "1234");

// Authenticate
String result = facade.authenticateUser("1234");

// Perform operations
facade.deposit(500.00);
facade.withdraw(200.00);
double balance = facade.getBalance();
```

### Composite Transactions
```java
// Create a bundle of operations
CompositeTransaction bundle = new CompositeTransaction("Savings Plan");
bundle.addTransaction(new DepositTransaction(1000.00));
bundle.addTransaction(new WithdrawalTransaction(100.00));
bundle.addTransaction(new DepositTransaction(50.00));

// Execute all at once
BankAccount account = ATMSession.getInstance().getCurrentAccount();
String result = bundle.execute(account);
```

### Session Management (Singleton)
```java
ATMSession session = ATMSession.getInstance();
session.initializeSession(account);

if (!session.isLocked()) {
    boolean valid = session.validatePin("1234");
    System.out.println("Attempts remaining: " + session.getRemainingAttempts());
}
```

## Design Pattern Benefits

### Singleton (ATMSession)
✅ Single point of control for session state  
✅ Thread-safe access to session data  
✅ Prevents multiple concurrent sessions  
✅ Easy to test with `reset()` method  

### Facade (ATMFacade)
✅ Simplifies complex subsystem interactions  
✅ Reduces coupling between GUI and business logic  
✅ Provides clear, user-friendly interface  
✅ Easy to add new operations without changing GUI  

### Composite (Transaction)
✅ Uniform treatment of single/grouped transactions  
✅ Flexible composition of complex operations  
✅ Easy to add new transaction types  
✅ Supports nested transactions for complex workflows  

## Default Credentials
- **Initial Balance**: $1000.00
- **Default PIN**: 1234
- **Test PIN** (in original tests): 1015

## UI Features
- Modern dark theme with cyan accents
- Hover effects on buttons
- Monospaced display for transaction history
- 4x2 grid layout (includes Multi-Transaction button)
- Input validation with error dialogs

## Future Enhancements
- Implement transfer between accounts using Composite pattern
- Add Observer pattern for real-time balance updates
- Strategy pattern for different transaction fee calculations
- Decorator pattern for transaction logging/auditing
- Factory pattern for creating different account types

## License
Educational project for SADP (Software Architecture and Design Patterns) lab final.

---
**Note**: This implementation prioritizes clarity and educational value for demonstrating design patterns. Production systems would include additional error handling, security measures, and persistence mechanisms.
