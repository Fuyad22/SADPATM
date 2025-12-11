#!/bin/bash

# Git Setup Script for ATM Machine Project
# Replace YOUR_USERNAME with your GitHub username before running

echo "Initializing Git repository..."
git init

echo "Adding all files..."
git add .

echo "Creating initial commit..."
git commit -m "Initial commit: ATM Machine with 4 Design Patterns

- Singleton Pattern: ATMSession
- Facade Pattern: ATMFacade
- Composite Pattern: Transaction hierarchy
- Factory Pattern: TransactionFactory

Features:
- Java Swing GUI with dark theme
- PIN authentication with 3-attempt lockout
- Deposit, Withdrawal, Multi-Transaction operations
- Transaction history with CSV logging
- Comprehensive unit tests with JUnit 5"

echo "Setting main branch..."
git branch -M main

echo "Please create a repository on GitHub named 'ATM-Machine-main'"
echo "Then replace YOUR_USERNAME below and uncomment the next two lines:"
echo ""
echo "# git remote add origin https://github.com/YOUR_USERNAME/ATM-Machine-main.git"
echo "# git push -u origin main"
echo ""
read -p "Enter your GitHub username: " username

if [ ! -z "$username" ]; then
    git remote add origin https://github.com/$username/ATM-Machine-main.git
    echo "Remote added. Now pushing to GitHub..."
    git push -u origin main
    echo "Done! Check your repository at: https://github.com/$username/ATM-Machine-main"
else
    echo "No username provided. Please run manually:"
    echo "git remote add origin https://github.com/YOUR_USERNAME/ATM-Machine-main.git"
    echo "git push -u origin main"
fi
