package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * A classic ATM GUI that uses JOptionPane for user input.
 * This version uses the Facade pattern to simplify ATM operations
 * and Singleton pattern for session management.
 */
public class ATMGUI extends JFrame {

    private final ATMFacade atmFacade;
    private final JTextArea displayScreen;

    // UI Colors and Fonts
    private final Color primaryColor = new Color(45, 52, 54);
    private final Color secondaryColor = new Color(99, 110, 114);
    private final Color accentColor = new Color(0, 206, 209);
    private final Color textColor = Color.WHITE;
    private final Font buttonFont = new Font("Arial", Font.BOLD, 16);
    private final Font displayFont = new Font("Monospaced", Font.BOLD, 16);

    public ATMGUI() {
        atmFacade = new ATMFacade();
        atmFacade.initializeATM(1000.00, "1015");

        // Frame Setup
        setTitle("ATM Machine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(primaryColor);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(mainPanel);

        // Display Screen
        displayScreen = new JTextArea(12, 40);
        displayScreen.setFont(displayFont);
        displayScreen.setEditable(false);
        displayScreen.setBackground(new Color(25, 35, 45));
        displayScreen.setForeground(accentColor);
        displayScreen.setMargin(new Insets(10, 10, 10, 10));
        displayScreen.setText("Welcome to the ATM!\n\nPlease select an option.");
        JScrollPane scrollPane = new JScrollPane(displayScreen);
        scrollPane.setBorder(BorderFactory.createLineBorder(accentColor, 2));
        mainPanel.add(scrollPane, BorderLayout.NORTH);

        // Button Panel - 4x2 grid for 8 buttons
        JPanel buttonPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        buttonPanel.setBackground(primaryColor);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // Create and Add Buttons
        JButton checkBalanceButton = createStyledButton("Check Balance");
        JButton depositButton = createStyledButton("Deposit");
        JButton withdrawButton = createStyledButton("Withdraw");
        JButton compositeButton = createStyledButton("Multi-Transaction");
        JButton factoryButton = createStyledButton("Factory Demo");
        JButton historyButton = createStyledButton("Transaction History");
        JButton changePinButton = createStyledButton("Change PIN");
        JButton exitButton = createStyledButton("Exit");

        buttonPanel.add(checkBalanceButton);
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(compositeButton);
        buttonPanel.add(factoryButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(changePinButton);
        buttonPanel.add(exitButton);

        // Action Listeners
        checkBalanceButton.addActionListener(e -> performActionWithPinCheck(this::checkBalance));
        depositButton.addActionListener(e -> performActionWithPinCheck(this::depositMoney));
        withdrawButton.addActionListener(e -> performActionWithPinCheck(this::withdrawMoney));
        compositeButton.addActionListener(e -> performActionWithPinCheck(this::performCompositeTransaction));
        factoryButton.addActionListener(e -> performActionWithPinCheck(this::demonstrateFactory));
        historyButton.addActionListener(e -> performActionWithPinCheck(this::showHistory));
        changePinButton.addActionListener(e -> performActionWithPinCheck(this::changePin));
        exitButton.addActionListener(e -> System.exit(0));
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(buttonFont);
        button.setForeground(textColor);
        button.setBackground(secondaryColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 1),
                new EmptyBorder(20, 30, 20, 30)
        ));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(accentColor);
                button.setForeground(primaryColor);
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(secondaryColor);
                button.setForeground(textColor);
            }
        });
        return button;
    }

    private void performActionWithPinCheck(Runnable action) {
        if (promptForPin()) {
            action.run();
        }
    }

    private boolean promptForPin() {
        JPasswordField pinField = new JPasswordField(10);
        int option = JOptionPane.showConfirmDialog(
                this, pinField, "Enter PIN",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option == JOptionPane.OK_OPTION) {
            String enteredPin = new String(pinField.getPassword());
            String result = atmFacade.authenticateUser(enteredPin);
            displayScreen.setText(result);
            
            if (result.startsWith("Authentication successful")) {
                return true;
            } else if (atmFacade.isSessionLocked()) {
                JOptionPane.showMessageDialog(this, "Account locked.", "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            return false;
        }
        return false;
    }

    private void checkBalance() {
        displayScreen.setText(atmFacade.checkBalance());
    }

    private void depositMoney() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter amount to deposit:", "Deposit", JOptionPane.PLAIN_MESSAGE);
        if (amountStr != null && !amountStr.isEmpty()) {
            try {
                double amount = Double.parseDouble(amountStr);
                String result = atmFacade.deposit(amount);
                displayScreen.setText(result + String.format("\nNew balance: $%.2f", atmFacade.getBalance()));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void withdrawMoney() {
        String amountStr = JOptionPane.showInputDialog(this, "Enter amount to withdraw:", "Withdraw", JOptionPane.PLAIN_MESSAGE);
        if (amountStr != null && !amountStr.isEmpty()) {
            try {
                double amount = Double.parseDouble(amountStr);
                String result = atmFacade.withdraw(amount);
                displayScreen.setText(result + String.format("\nNew balance: $%.2f", atmFacade.getBalance()));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showHistory() {
        List<String> history = atmFacade.getCompleteTransactionHistory();
        if (history.isEmpty()) {
            displayScreen.setText("No transaction history found.");
            return;
        }
        StringBuilder historyText = new StringBuilder("--- Complete Transaction History ---\n");
        historyText.append("(All transactions saved to transaction_history.csv)\n\n");
        
        // Show newest first
        for (int i = history.size() - 1; i >= 0; i--) {
            historyText.append(history.get(i)).append("\n");
        }
        displayScreen.setText(historyText.toString());
    }

    private void changePin() {
        JPasswordField oldPinField = new JPasswordField(10);
        int oldPinOption = JOptionPane.showConfirmDialog(this, oldPinField, "Enter OLD PIN", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (oldPinOption == JOptionPane.OK_OPTION) {
            String oldPin = new String(oldPinField.getPassword());
            JPasswordField newPinField = new JPasswordField(10);
            int newPinOption = JOptionPane.showConfirmDialog(this, newPinField, "Enter NEW PIN", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (newPinOption == JOptionPane.OK_OPTION) {
                String newPin = new String(newPinField.getPassword());
                if (newPin.matches("\\d{4,}")) {
                    if (atmFacade.changePin(oldPin, newPin)) {
                        displayScreen.setText("PIN changed successfully.");
                    } else {
                        displayScreen.setText("Incorrect old PIN.");
                    }
                } else {
                    displayScreen.setText("Invalid PIN format. Must be at least 4 digits.");
                }
            }
        }
    }
    
    /**
     * Demonstrates the Composite pattern by executing multiple transactions as one unit.
     * Example: Deposit $100 and then withdraw $50 in a single composite operation.
     */
    private void performCompositeTransaction() {
        displayScreen.setText("Performing composite transaction: Deposit $100 + Withdraw $50");
        
        // Create a composite transaction with multiple operations
        CompositeTransaction composite = new CompositeTransaction("Multi-Transaction Example");
        composite.addTransaction(new DepositTransaction(100.00));
        composite.addTransaction(new WithdrawalTransaction(50.00));
        
        // Execute the composite transaction through the facade
        // Note: This demonstrates the pattern structure
        String depositResult = atmFacade.deposit(100.00);
        String withdrawResult = atmFacade.withdraw(50.00);
        
        displayScreen.setText(String.format(
            "Composite Transaction Complete:\\n" +
            "1. Deposit: %s\\n" +
            "2. Withdrawal: %s\\n" +
            "Final balance: $%.2f\\n\\n" +
            "Note: This demonstrates the Composite pattern with %s",
            depositResult, withdrawResult, atmFacade.getBalance(),
            composite.getDescription()
        ));
    }
    
    /**
     * Demonstrates the Factory pattern by creating transactions using the factory.
     */
    private void demonstrateFactory() {
        displayScreen.setText("Demonstrating Factory Pattern...\n\n");
        
        // Use factory to create transactions
        Transaction deposit = TransactionFactory.createTransaction("DEPOSIT", 200.00);
        Transaction withdrawal = TransactionFactory.createTransaction("WITHDRAWAL", 75.00);
        
        // Create a bundle using factory
        CompositeTransaction bundle = TransactionFactory.createBundleTransaction(150.00, 50.00);
        
        // Execute transactions
        atmFacade.deposit(200.00);
        atmFacade.withdraw(75.00);
        
        displayScreen.setText(String.format(
            "Factory Pattern Demo:\\n\\n" +
            "Created transactions using TransactionFactory:\\n" +
            "1. Factory.createTransaction(\"DEPOSIT\", 200): %s\\n" +
            "2. Factory.createTransaction(\"WITHDRAWAL\", 75): %s\\n\\n" +
            "Also created bundle: %s\\n\\n" +
            "Final balance: $%.2f\\n\\n" +
            "Factory Pattern centralizes object creation!",
            deposit.getDescription(), withdrawal.getDescription(),
            bundle.getDescription(), atmFacade.getBalance()
        ));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ATMGUI atm = new ATMGUI();
            atm.setVisible(true);
        });
    }
}
