# ATM Machine Project - AI Coding Guide

## Architecture Overview

This is a Java Swing-based ATM simulator implementing four core design patterns:

### Core Components
- **`ATMGUI.java`**: Swing GUI with custom styling (dark theme: #2D3436 primary, #00CED1 accent). Manages user interface and delegates to ATMFacade.
- **`BankAccount.java`**: Business logic for balance management and dual transaction logging (in-memory + CSV file).
- **`ATMFacade.java`**: **Facade Pattern** - Simplified interface coordinating ATMSession and BankAccount operations.
- **`ATMSession.java`**: **Singleton Pattern** - Single instance managing session state, PIN validation, and lockout mechanism.
- **Transaction hierarchy**: **Composite Pattern** - `Transaction` interface with leaf implementations (`DepositTransaction`, `WithdrawalTransaction`) and composite (`CompositeTransaction`) for grouped operations.
- **`TransactionFactory.java`**: **Factory Pattern** - Centralizes creation of all transaction types.

## Design Patterns Implementation

### 1. Singleton Pattern (`ATMSession`)
**Purpose**: Ensures only one active ATM session exists at a time.

**Key Features**:
- Thread-safe `getInstance()` with synchronized access
- Manages PIN attempts (max 3) and session lockout
- `reset()` method for testing - must be called in `@BeforeEach`

**Usage Pattern**:
```java
ATMSession session = ATMSession.getInstance();
session.initializeSession(account);
boolean isValid = session.validatePin("1234");
```

### 2. Facade Pattern (`ATMFacade`)
**Purpose**: Simplifies complex interactions between GUI, Session, and BankAccount.

**Key Methods**:
- `authenticateUser(pin)` - Returns descriptive result strings
- `deposit(amount)` / `withdraw(amount)` - Handle transactions with validation
- `checkBalance()` / `getTransactionHistory()` - Query operations
- All methods return user-friendly messages, not exceptions

**Usage Pattern**:
```java
ATMFacade facade = new ATMFacade();
facade.initializeATM(1000.00, "1234");
String result = facade.authenticateUser("1234"); // "Authentication successful."
```

### 3. Composite Pattern (Transaction Hierarchy)
**Purpose**: Allows treating individual transactions and groups uniformly.

**Structure**:
- `Transaction` interface with `execute(BankAccount)` and `getDescription()`
- **Leaf nodes**: `DepositTransaction`, `WithdrawalTransaction`
- **Composite node**: `CompositeTransaction` - can contain multiple transactions

**Usage Pattern**:
```java
CompositeTransaction bundle = new CompositeTransaction("Monthly Savings");
bundle.addTransaction(new DepositTransaction(500.00));
bundle.addTransaction(new WithdrawalTransaction(100.00));
String result = bundle.execute(account); // Executes all transactions
```

**Demo**: Click "Multi-Transaction" button in GUI to see composite execution (deposit $100 + withdraw $50).

### 4. Factory Pattern (`TransactionFactory`)
**Purpose**: Centralizes object creation for all transaction types.

**Key Methods**:
- `createTransaction(type, amount)` - Creates deposit or withdrawal
- `createCompositeTransaction(description)` - Creates empty composite
- `createBundleTransaction(deposit, withdraw)` - Creates pre-configured bundle
- `createSavingsPlan(amounts...)` - Creates multiple deposits

**Usage Pattern**:
```java
// Simple creation
Transaction deposit = TransactionFactory.createTransaction("DEPOSIT", 250.00);
Transaction withdrawal = TransactionFactory.createTransaction("WITHDRAWAL", 100.00);

// Complex bundles
CompositeTransaction bundle = TransactionFactory.createBundleTransaction(500.00, 200.00);
CompositeTransaction savings = TransactionFactory.createSavingsPlan(100.00, 200.00, 300.00);
```

**Demo**: Click "Factory Demo" button in GUI to see factory-created transactions.

## Key Workflows

### Building & Running
```bash
# Compile and run (Java 22)
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.ATMGUI"

# Run all tests (includes pattern tests)
mvn test

# Run specific test class
mvn test -Dtest=ATMSessionTest
mvn test -Dtest=ATMFacadeTest
mvn test -Dtest=TransactionCompositeTest
```

### Testing Conventions
- Tests use JUnit 5 with parameterized tests (`@ParameterizedTest`, `@CsvSource`, `@ValueSource`)
- **Critical**: `@BeforeEach` must call `ATMSession.getInstance().reset()` for Singleton tests
- `@BeforeEach` deletes `transaction_history.csv` to ensure clean state
- Default test account: balance=$1000.00, PIN="1234" (updated from "1015")
- Pattern-specific tests:
  - `ATMSessionTest` - Singleton pattern
  - `ATMFacadeTest` - Facade pattern
  - `TransactionCompositeTest` - Composite pattern
  - `TransactionFactoryTest` - Factory pattern

## Project-Specific Conventions

### Transaction Logging
All operations are dual-logged:
1. **In-memory**: Last 10 transactions in `List<String>` (LIFO display in GUI)
2. **CSV file**: `transaction_history.csv` at project root with format:
   ```csv
   Timestamp,Transaction Type,Amount,Balance After Transaction
   2024-12-10 14:30:00,DEPOSIT,200.50,1200.50
   ```

**Important**: PIN changes are logged with amount=0 and type="PIN CHANGE"

### Input Validation Patterns
- **Deposits/Withdrawals**: Reject amounts ≤ 0 via business logic in `BankAccount`
- **PIN format**: Must be ≥4 digits (validated in `ATMGUI.changePin()` with regex `\\d{4,}`)
- **User input**: GUI uses `JOptionPane` dialogs for all inputs; parse errors show error dialogs

### Styling Guidelines
When modifying GUI:
- Button hover effects: swap `secondaryColor` ↔ `accentColor` via `MouseAdapter`
- Display screen uses monospaced font (#00CED1 text on #192329 background)
- Maintain 10px grid gaps in button panel and 20px main panel padding

## Common Patterns

### Adding New Operations
1. Create transaction class implementing `Transaction` interface (if using Composite pattern)
2. Add method to `ATMFacade` for the operation
3. Add button in `ATMGUI.buttonPanel` using `createStyledButton()`
4. Wire action listener with `performActionWithPinCheck(() -> yourMethod())`
5. Call facade methods (not BankAccount directly)

Example from codebase:
```java
// In ATMGUI
depositButton.addActionListener(e -> performActionWithPinCheck(this::depositMoney));

private void depositMoney() {
    // Get user input...
    String result = atmFacade.deposit(amount);
    displayScreen.setText(result + String.format("\nNew balance: $%.2f", atmFacade.getBalance()));
}
```

### Using Design Patterns in New Features

**For operations requiring multiple steps** (Composite):
```java
CompositeTransaction transfer = new CompositeTransaction("Transfer");
transfer.addTransaction(new WithdrawalTransaction(amount));
transfer.addTransaction(new DepositTransaction(amount));
String result = transfer.execute(account);
```

**For session management** (Singleton):
```java
ATMSession session = ATMSession.getInstance();
if (session.isLocked()) {
    // Handle locked session
}
```

**For coordinating operations** (Facade):
```java
// Always use facade, never access BankAccount directly from GUI
String result = atmFacade.withdraw(amount); // Not account.withdraw()
```

### Transaction History Display
History is shown **newest first** (reverse iteration):
```java
for (int i = history.size() - 1; i >= 0; i--) { /* display */ }
```

## Dependencies & Environment
- **Java 22** (set in pom.xml)
- **JUnit 4.12 + Jupiter 5.x** (mixed for historical reasons)
- **No external libraries** beyond JUnit and Java Swing
- **File I/O**: `transaction_history.csv` created at runtime (gitignored automatically)

## Critical Gotchas
- **Singleton state**: `ATMSession.getInstance().reset()` must be called in test setup to avoid state pollution
- **Facade required**: GUI must use `ATMFacade`, never direct `BankAccount` access
- **Factory usage**: Always create transactions via `TransactionFactory` for consistency
- Initial deposits are logged as "INITIAL DEPOSIT" only if the CSV file doesn't exist
- PIN lockout after 3 failed attempts calls `System.exit(0)` (no recovery) - managed by `ATMSession`
- Balance cannot go negative; `BankAccount` constructor clamps `initialBalance` to max(0, value)
- Tests must handle CSV file cleanup in `@BeforeEach` to avoid pollution
- Grid layout changed from 3x2 to 4x2 to accommodate Factory demo button

## Design Pattern Examples in Tests

### Testing Singleton
```java
ATMSession instance1 = ATMSession.getInstance();
ATMSession instance2 = ATMSession.getInstance();
assertSame(instance1, instance2); // Must be same object
```

### Testing Facade
```java
ATMFacade facade = new ATMFacade();
facade.initializeATM(1000.00, "1234");
String result = facade.authenticateUser("1234");
assertTrue(result.contains("successful"));
```

### Testing Composite
```java
CompositeTransaction composite = new CompositeTransaction("Test");
composite.addTransaction(new DepositTransaction(100.00));
String result = composite.execute(account);
assertTrue(result.contains("Test"));
```

### Testing Factory
```java
Transaction deposit = TransactionFactory.createTransaction("DEPOSIT", 250.00);
assertTrue(deposit instanceof DepositTransaction);
String result = deposit.execute(account);
assertTrue(result.contains("Successfully deposited"));
```
