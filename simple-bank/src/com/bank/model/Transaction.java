package com.bank.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;


public class Transaction {

    
    private final String id;
    private final String accountNumber;
    private final TransactionType type;
    private final double amount;
    private final double balanceBefore;
    private final double balanceAfter;
    private final String description;
    private final LocalDateTime timestamp;

    //  TransactionType
    public enum TransactionType {
        DEPOSIT("  + Deposit "),
        WITHDRAWAL("  - Withdrawal"),
        TRANSFER_IN ("  + Transfer In "),
        TRANSFER_OUT("  - Transfer Out");

        private final String label;

        TransactionType(String label) { this.label = label; }
        public String getLabel()      { return label; }
    }

    //  Constructor 
    public Transaction(String accountNumber, TransactionType type,
                       double amount, double balanceBefore, String description) {
        this.id             = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.accountNumber  = accountNumber;
        this.type           = type;
        this.amount         = amount;
        this.balanceBefore  = balanceBefore;
        this.balanceAfter   = computeBalanceAfter(type, balanceBefore, amount);
        this.description    = description;
        this.timestamp      = LocalDateTime.now();
    }

    //  Private Helper
    private double computeBalanceAfter(TransactionType type, double before, double amount) {
        return switch (type) {
            case DEPOSIT, TRANSFER_IN  -> before + amount;
            case WITHDRAWAL, TRANSFER_OUT -> before - amount;
        };
    }

    // Getters 
    public String getId()             { return id; }
    public String getAccountNumber()  { return accountNumber; }
    public TransactionType getType()  { return type; }
    public double getAmount()         { return amount; }
    public double getBalanceBefore()  { return balanceBefore; }
    public double getBalanceAfter()   { return balanceAfter; }
    public String getDescription()    { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }

    // Display
    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        return String.format("%-20s %-16s R%10.2f    Balance: R%.2f",
            timestamp.format(fmt),
            type.getLabel(),
            amount,
            balanceAfter);
    }
}
