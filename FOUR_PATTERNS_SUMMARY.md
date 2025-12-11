# Four Design Patterns Implementation Summary

## Overview
This ATM Machine project implements **4 core design patterns**: Singleton, Facade, Composite, and Factory.

---

## 1. SINGLETON PATTERN
**File**: `ATMSession.java`

**Purpose**: Ensures only one ATM session exists throughout the application.

**Key Features**:
- Private constructor
- Static `getInstance()` method with synchronized access
- Manages PIN validation (max 3 attempts)
- Session lockout mechanism

**Usage**:
```java
ATMSession session = ATMSession.getInstance();
session.initializeSession(account);
```

---

## 2. FACADE PATTERN
**File**: `ATMFacade.java`

**Purpose**: Simplifies complex interactions between GUI, ATMSession, and BankAccount.

**Key Features**:
- Unified interface for all ATM operations
- Handles session validation
- Returns user-friendly messages
- Coordinates between subsystems

**Usage**:
```java
ATMFacade facade = new ATMFacade();
facade.initializeATM(1000.0, "1234");
String result = facade.deposit(100.0);
```

---

## 3. COMPOSITE PATTERN
**Files**: `Transaction.java`, `DepositTransaction.java`, `WithdrawalTransaction.java`, `CompositeTransaction.java`

**Purpose**: Treats individual and grouped transactions uniformly.

**Key Features**:
- `Transaction` interface (component)
- Leaf transactions: `DepositTransaction`, `WithdrawalTransaction`
- Composite: `CompositeTransaction` (can contain multiple transactions)
- Recursive execution

**Usage**:
```java
// Single transaction
Transaction deposit = new DepositTransaction(100.0);
deposit.execute(account);

// Composite transaction
CompositeTransaction bundle = new CompositeTransaction("Bundle");
bundle.addTransaction(new DepositTransaction(500.0));
bundle.addTransaction(new WithdrawalTransaction(200.0));
bundle.execute(account);
```

---

## 4. FACTORY PATTERN
**File**: `TransactionFactory.java`

**Purpose**: Centralizes creation of all transaction objects.

**Key Features**:
- Static factory methods
- Type-based transaction creation
- Pre-configured composite transactions
- Encapsulates object creation logic

**Usage**:
```java
// Create individual transactions
Transaction deposit = TransactionFactory.createTransaction("DEPOSIT", 250.0);
Transaction withdrawal = TransactionFactory.createTransaction("WITHDRAWAL", 100.0);

// Create composite bundles
CompositeTransaction bundle = TransactionFactory.createBundleTransaction(500.0, 200.0);
CompositeTransaction savings = TransactionFactory.createSavingsPlan(100.0, 200.0, 300.0);
```

---

## Pattern Interactions

```
GUI (ATMGUI.java)
    ↓
ATMFacade (Facade Pattern)
    ↓
    ├→ ATMSession (Singleton Pattern)
    └→ BankAccount
           ↓
    Transaction Objects (Composite Pattern)
           ↑
    TransactionFactory (Factory Pattern)
```

---

## Testing

All patterns have dedicated test classes:
- `ATMSessionTest.java` - Singleton pattern
- `ATMFacadeTest.java` - Facade pattern
- `TransactionCompositeTest.java` - Composite pattern
- `TransactionFactoryTest.java` - Factory pattern

**Note**: Singleton tests must call `ATMSession.getInstance().reset()` in `@BeforeEach`.

---

## Build & Run

```bash
# Compile
javac -d target/classes src/main/java/org/example/*.java

# Run
java -cp target/classes org.example.ATMGUI
```

---

## Summary Table

| Pattern    | File(s)                     | Purpose                           |
|------------|-----------------------------|-----------------------------------|
| Singleton  | `ATMSession.java`           | One session instance              |
| Facade     | `ATMFacade.java`            | Simplified interface              |
| Composite  | `Transaction.java` hierarchy| Uniform transaction handling      |
| Factory    | `TransactionFactory.java`   | Centralized object creation       |

---

**Design Pattern Count**: 4
**Java Files**: 9 main classes + 4 test classes
**Framework**: Java 22, Swing GUI, JUnit 5
