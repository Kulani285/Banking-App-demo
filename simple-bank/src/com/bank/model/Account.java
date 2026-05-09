package com.bank.model;

import java.time.LocalDateTime;
import java.util.UUID;


public class Account {

    
    private final String accountNumber;   
    private final String ownerId;         
    private final AccountType type;
    private double balance;
    private AccountStatus status;
    private final LocalDateTime createdAt;

   
    public enum AccountType {
        SAVINGS("Savings Account"),
        CHECKING("Checking Account");

        private final String displayName;

        AccountType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    
    public enum AccountStatus {
        ACTIVE,
        FROZEN,
        CLOSED
    }

  
    public Account(String ownerId, AccountType type, double initialDeposit) {
        if (initialDeposit < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }
        this.accountNumber = generateAccountNumber();
        this.ownerId       = ownerId;
        this.type          = type;
        this.balance       = initialDeposit;
        this.status        = AccountStatus.ACTIVE;
        this.createdAt     = LocalDateTime.now();
    }

   
    public void deposit(double amount) {
        validateActive();
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        this.balance += amount;
    }

    /**
     * Withdraw money from this account.
     * We check for sufficient funds BEFORE changing the balance.
     */
    public void withdraw(double amount) {
        validateActive();
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (amount > this.balance) {
            throw new IllegalStateException(
                String.format("Insufficient funds. Balance: R%.2f, Requested: R%.2f",
                    this.balance, amount));
        }
        this.balance -= amount;
    }

    // ── Private Helper ────────────────────────────────────────────

    private void validateActive() {
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException(
                "Account " + accountNumber + " is " + status + " and cannot process transactions.");
        }
    }

    private String generateAccountNumber() {
        // Generate a short, readable account number from UUID
        return "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // ── Getters ───────────────────────────────────────────────────
    public String getAccountNumber() { return accountNumber; }
    public String getOwnerId()       { return ownerId; }
    public AccountType getType()     { return type; }
    public double getBalance()       { return balance; }
    public AccountStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // ── Setter (only status can be changed externally) ────────────
    public void setStatus(AccountStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Balance: R%.2f | Status: %s",
            accountNumber, type.getDisplayName(), balance, status);
    }
}
