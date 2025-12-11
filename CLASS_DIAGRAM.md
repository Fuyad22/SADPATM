# Design Patterns Class Diagram

## Complete Class Structure

```
┌─────────────────────────────────────────────────────────────────┐
│                          ATMGUI                                  │
│  (Presentation Layer - Swing JFrame)                            │
├─────────────────────────────────────────────────────────────────┤
│ - atmFacade: ATMFacade                                          │
│ - displayScreen: JTextArea                                      │
├─────────────────────────────────────────────────────────────────┤
│ + ATMGUI()                                                      │
│ + checkBalance(): void                                          │
│ + depositMoney(): void                                          │
│ + withdrawMoney(): void                                         │
│ + performCompositeTransaction(): void  ← NEW!                  │
│ + showHistory(): void                                           │
│ + changePin(): void                                             │
└────────────────┬────────────────────────────────────────────────┘
                 │ uses
                 ▼
┌─────────────────────────────────────────────────────────────────┐
│                    ATMFacade (FACADE PATTERN)                   │
│  Simplifies complex interactions                                │
├─────────────────────────────────────────────────────────────────┤
│ - session: ATMSession                                           │
├─────────────────────────────────────────────────────────────────┤
│ + initializeATM(balance, pin): void                            │
│ + authenticateUser(pin): String                                │
│ + checkBalance(): String                                        │
│ + deposit(amount): String                                       │
│ + withdraw(amount): String                                      │
│ + getTransactionHistory(): List<String>                        │
│ + changePin(oldPin, newPin): boolean                           │
│ + getBalance(): double                                          │
│ + isSessionLocked(): boolean                                    │
│ + endSession(): void                                            │
└────────────┬───────────────────────────────┬────────────────────┘
             │ uses                          │ uses
             ▼                               ▼
┌──────────────────────────────┐  ┌─────────────────────────────┐
│  ATMSession                  │  │     BankAccount             │
│  (SINGLETON PATTERN)         │  │  (Business Logic)           │
├──────────────────────────────┤  ├─────────────────────────────┤
│ - instance: ATMSession       │  │ - balance: double           │
│   (static)                   │  │ - pin: String               │
│ - currentAccount: BankAccount│  │ - transactionHistory: List  │
│ - pinAttempts: int           │  │ - historyFilePath: String   │
│ - isLocked: boolean          │  ├─────────────────────────────┤
├──────────────────────────────┤  │ + BankAccount(balance, pin) │
│ - ATMSession() (private)     │  │ + getBalance(): double      │
│ + getInstance(): ATMSession  │  │ + validatePin(pin): boolean │
│   (static, synchronized)     │  │ + changePin(old,new):boolean│
│ + initializeSession(account) │  │ + deposit(amount): String   │
│ + validatePin(pin): boolean  │  │ + withdraw(amount): String  │
│ + getCurrentAccount()        │  │ + getTransactionHistory()   │
│ + getRemainingAttempts():int │  └─────────────────────────────┘
│ + isLocked(): boolean        │                ▲
│ + reset(): void              │                │ executes on
│ + endSession(): void         │                │
└──────────────────────────────┘                │
                                                 │
                    ┌────────────────────────────┘
                    │
        ┌───────────┴────────────────────────────────────────┐
        │         Transaction (COMPOSITE PATTERN)            │
        │              (Interface)                           │
        ├────────────────────────────────────────────────────┤
        │ + execute(account: BankAccount): String            │
        │ + getDescription(): String                         │
        └───────────┬────────────────────────────────────────┘
                    △
                    │ implements
        ┌───────────┼────────────────────┐
        │           │                    │
        │           │                    │
┌───────┴─────┐ ┌───┴─────────┐ ┌───────┴──────────────┐
│  Deposit    │ │ Withdrawal  │ │  Composite           │
│ Transaction │ │ Transaction │ │  Transaction         │
│  (Leaf)     │ │  (Leaf)     │ │  (Composite)         │
├─────────────┤ ├─────────────┤ ├──────────────────────┤
│-amount:     │ │-amount:     │ │-transactions: List   │
│ double      │ │ double      │ │-description: String  │
├─────────────┤ ├─────────────┤ ├──────────────────────┤
│+execute()   │ │+execute()   │ │+addTransaction()     │
│+getDesc()   │ │+getDesc()   │ │+removeTransaction()  │
│+getAmount() │ │+getAmount() │ │+getTransactions()    │
└─────────────┘ └─────────────┘ │+execute()            │
                                 │+getDescription()     │
                                 └──────────────────────┘
```

## Pattern Relationships

### 1. Singleton Pattern Flow
```
Any Code
    │
    ├──► ATMSession.getInstance() ──┐
    │                                │
    └──► ATMSession.getInstance() ──┤
                                     ├──► Same Instance
    ┌──► ATMSession.getInstance() ──┤
    │                                │
More Code                            ┘
```

### 2. Facade Pattern Flow
```
ATMGUI (Client)
    │
    ├──► atmFacade.deposit(100)
    │         │
    │         ├──► session.getCurrentAccount()
    │         │         │
    │         │         └──► returns BankAccount
    │         │
    │         └──► account.deposit(100)
    │                   │
    │                   └──► returns "Successfully deposited..."
    │
    └──► (receives user-friendly message)
```

### 3. Composite Pattern Structure
```
CompositeTransaction "Monthly Bundle"
    │
    ├──► DepositTransaction ($1000)
    │         └──► account.deposit(1000)
    │
    ├──► WithdrawalTransaction ($100)
    │         └──► account.withdraw(100)
    │
    └──► CompositeTransaction "Savings"  (Nested!)
              │
              ├──► DepositTransaction ($50)
              │         └──► account.deposit(50)
              │
              └──► DepositTransaction ($25)
                        └──► account.deposit(25)

Total Effect: +1000 -100 +50 +25 = +$975
```

## Design Pattern Interaction Example

### Real User Action: "Deposit $100"

```
1. User clicks "Deposit" button
          │
          ▼
2. ATMGUI.depositMoney()
          │
          ├──► Prompts for PIN via promptForPin()
          │         │
          │         ▼
          │    atmFacade.authenticateUser("1234")
          │         │
          │         ▼
          │    ATMSession.getInstance().validatePin("1234")
          │         │
          │         └──► [SINGLETON: Same instance each time]
          │
          ├──► Prompts for amount
          │
          └──► atmFacade.deposit(100.00)
                    │
                    ├──► [FACADE: Simplifies this complexity]
                    │
                    └──► ATMSession.getCurrentAccount()
                              │
                              └──► BankAccount.deposit(100.00)
                                        │
                                        ├──► Updates balance
                                        ├──► Logs to CSV
                                        ├──► Adds to history
                                        └──► Returns "Successfully deposited $100.00"
```

## Pattern Benefits Visualization

### Before Patterns (Original Design)
```
ATMGUI ──────────────► BankAccount
   │                        │
   ├── Manages PIN attempts │
   ├── Tracks session      │
   ├── Validates input     │
   └── Updates UI          │
                           │
         TIGHTLY COUPLED   │
                           ▼
              Direct account manipulation
              No transaction abstraction
              No session management
```

### After Patterns (Current Design)
```
                  ATMGUI
                    │
                    │ (only knows facade)
                    ▼
                ATMFacade ◄────────┐
                    │              │
          ┌─────────┼─────────┐    │
          │                   │    │
          ▼                   ▼    │
     ATMSession          BankAccount
    (Singleton)               │
          │                   │
          │                   ▼
          │            Transaction
          │            Hierarchy
          │           (Composite)
          │                   │
          └───────────────────┘
              LOOSELY COUPLED
              Clear responsibilities
              Easy to extend
```

## Testing Architecture

```
Test Classes                Pattern Being Tested
───────────────────────────────────────────────────
BankAccountTest         →   Core business logic
ATMSessionTest         →   Singleton Pattern
ATMFacadeTest          →   Facade Pattern
TransactionCompositeTest→   Composite Pattern

Each test class:
    @BeforeEach
        │
        ├──► ATMSession.reset()     (Clean singleton state)
        │
        └──► Delete CSV file        (Clean file system)
```

## Key Design Decisions

### Why Singleton for ATMSession?
- ✅ Only ONE user can use ATM at a time
- ✅ Global access to session state
- ✅ Consistent PIN attempt tracking
- ✅ Prevents concurrent session conflicts

### Why Facade for ATMFacade?
- ✅ GUI doesn't need to know about Session AND Account
- ✅ Simplifies complex operations
- ✅ Returns user-friendly messages
- ✅ Easy to mock for testing

### Why Composite for Transactions?
- ✅ Treat single/grouped transactions uniformly
- ✅ Easy to add new transaction types
- ✅ Supports complex multi-step operations
- ✅ Flexible composition (can nest composites)

---
Created for SADP Lab Final - Design Patterns Implementation
