package com.bank.service;

import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.repository.BankRepository;

import java.util.List;


public class BankService {

    private final BankRepository repo = BankRepository.getInstance();

    // ══════════════════════════════════════════════════════════════
    //  CUSTOMER OPERATIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Register a brand-new customer.
     * Validates that the email isn't already taken.
     */
    public Customer registerCustomer(String firstName, String lastName,
                                     String email, String pin) {
        if (repo.customerEmailExists(email)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        Customer customer = new Customer(firstName, lastName, email, pin);
        return repo.saveCustomer(customer);
    }

    /**
     * Log in a customer by verifying their email + PIN.
     * Returns the Customer on success.
     * Throws on bad credentials — NEVER reveals which part was wrong (security best practice).
     */
    public Customer login(String email, String pin) {
        Customer customer = repo.findCustomerByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or PIN."));

        if (!customer.verifyPin(pin)) {
            throw new IllegalArgumentException("Invalid email or PIN.");
        }
        return customer;
    }

 
    //  ACCOUNT OPERATIONS
   

    /**
     * Open a new bank account for a customer.
     */
    public Account openAccount(String customerId, Account.AccountType type,
                               double initialDeposit) {
        // Verify the customer exists
        repo.findCustomerById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found."));

        Account account = new Account(customerId, type, initialDeposit);
        repo.saveAccount(account);

        // Record the initial deposit as a transaction if > 0
        if (initialDeposit > 0) {
            Transaction txn = new Transaction(
                account.getAccountNumber(),
                Transaction.TransactionType.DEPOSIT,
                initialDeposit,
                0.0,
                "Initial deposit"
            );
            repo.saveTransaction(txn);
        }

        return account;
    }

    /**
     * Get all accounts belonging to a customer.
     */
    public List<Account> getCustomerAccounts(String customerId) {
        return repo.findAccountsByOwner(customerId);
    }

    //  TRANSACTION OPERATIONS
   

    /**
     * Deposit money into an account.
     */
    public Transaction deposit(String accountNumber, double amount, String description) {
        Account account = getVerifiedAccount(accountNumber);

        double balanceBefore = account.getBalance();
        account.deposit(amount);   // Account validates the amount
        repo.saveAccount(account);

        Transaction txn = new Transaction(
            accountNumber,
            Transaction.TransactionType.DEPOSIT,
            amount,
            balanceBefore,
            description.isBlank() ? "Deposit" : description
        );
        return repo.saveTransaction(txn);
    }

    /**
     * Withdraw money from an account.
     */
    public Transaction withdraw(String accountNumber, double amount, String description) {
        Account account = getVerifiedAccount(accountNumber);

        double balanceBefore = account.getBalance();
        account.withdraw(amount);   // Account checks for sufficient funds
        repo.saveAccount(account);

        Transaction txn = new Transaction(
            accountNumber,
            Transaction.TransactionType.WITHDRAWAL,
            amount,
            balanceBefore,
            description.isBlank() ? "Withdrawal" : description
        );
        return repo.saveTransaction(txn);
    }

    /**
     * Transfer money between two accounts.
     * Both accounts are updated atomically (either both change or neither does).
     */
    public void transfer(String fromAccountNumber, String toAccountNumber, double amount) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }

        Account from = getVerifiedAccount(fromAccountNumber);
        Account to   = getVerifiedAccount(toAccountNumber);

        double fromBefore = from.getBalance();
        double toBefore   = to.getBalance();

        // Perform both operations, if withdraw throws, deposit never happens
        from.withdraw(amount);
        to.deposit(amount);

        // Save updated accounts
        repo.saveAccount(from);
        repo.saveAccount(to);

        // Record two transaction entries — one for each side
        repo.saveTransaction(new Transaction(
            fromAccountNumber, Transaction.TransactionType.TRANSFER_OUT,
            amount, fromBefore, "Transfer to " + toAccountNumber));

        repo.saveTransaction(new Transaction(
            toAccountNumber, Transaction.TransactionType.TRANSFER_IN,
            amount, toBefore, "Transfer from " + fromAccountNumber));
    }

    /**
     * Get full transaction history for an account.
     */
    public List<Transaction> getTransactionHistory(String accountNumber) {
        getVerifiedAccount(accountNumber);  // ensures account exists
        return repo.findTransactionsByAccount(accountNumber);
    }

    /**
     * Get a single account's details.
     */
    public Account getAccount(String accountNumber) {
        return getVerifiedAccount(accountNumber);
    }

    //  Private Helpers

    private Account getVerifiedAccount(String accountNumber) {
        return repo.findAccountByNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Account not found: " + accountNumber));
    }
}
