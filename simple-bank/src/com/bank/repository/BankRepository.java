package com.bank.repository;

import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;

import java.util.*;




//  CUSTOMER REPOSITORY

class CustomerRepository {

    // Key = customer ID, Value = Customer object
    private final Map<String, Customer> store = new HashMap<>();

    // Key = email, Value = customer ID (for fast email lookup)
    private final Map<String, String> emailIndex = new HashMap<>();

    public Customer save(Customer customer) {
        store.put(customer.getId(), customer);
        emailIndex.put(customer.getEmail(), customer.getId());
        return customer;
    }

    public Optional<Customer> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<Customer> findByEmail(String email) {
        String id = emailIndex.get(email.toLowerCase().trim());
        if (id == null) return Optional.empty();
        return findById(id);
    }

    public boolean existsByEmail(String email) {
        return emailIndex.containsKey(email.toLowerCase().trim());
    }

    public List<Customer> findAll() {
        return new ArrayList<>(store.values());
    }
}


//  ACCOUNT REPOSITORY

class AccountRepository {

    private final Map<String, Account> store = new HashMap<>();

    public Account save(Account account) {
        store.put(account.getAccountNumber(), account);
        return account;
    }

    public Optional<Account> findByNumber(String accountNumber) {
        return Optional.ofNullable(store.get(accountNumber));
    }

    public List<Account> findByOwnerId(String ownerId) {
        // Stream through all accounts and filter by ownerId
        return store.values().stream()
                .filter(a -> a.getOwnerId().equals(ownerId))
                .toList();
    }

    public boolean existsByNumber(String accountNumber) {
        return store.containsKey(accountNumber);
    }

    public List<Account> findAll() {
        return new ArrayList<>(store.values());
    }
}


//  TRANSACTION REPOSITORY

class TransactionRepository {

   
    private final List<Transaction> store = new ArrayList<>();

    public Transaction save(Transaction transaction) {
        store.add(transaction);
        return transaction;
    }

    public List<Transaction> findByAccountNumber(String accountNumber) {
        return store.stream()
                .filter(t -> t.getAccountNumber().equals(accountNumber))
                .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
                .toList();
    }

    public List<Transaction> findAll() {
        return Collections.unmodifiableList(store);
    }
}


//  REPOSITORY REGISTRY — Single access point for all repositories

public class BankRepository {

    // Singleton pattern — only ONE instance of storage exists
    private static BankRepository instance;

    private final CustomerRepository    customers    = new CustomerRepository();
    private final AccountRepository     accounts     = new AccountRepository();
    private final TransactionRepository transactions = new TransactionRepository();

    private BankRepository() {}   // private constructor = no one can do new BankRepository()

    public static BankRepository getInstance() {
        if (instance == null) {
            instance = new BankRepository();
        }
        return instance;
    }

    //  Customer Operations 
    public Customer saveCustomer(Customer c)              { return customers.save(c); }
    public Optional<Customer> findCustomerById(String id) { return customers.findById(id); }
    public Optional<Customer> findCustomerByEmail(String e){ return customers.findByEmail(e); }
    public boolean customerEmailExists(String email)       { return customers.existsByEmail(email); }
    public List<Customer> findAllCustomers()               { return customers.findAll(); }

    //  Account Operations 
    public Account saveAccount(Account a)                        { return accounts.save(a); }
    public Optional<Account> findAccountByNumber(String num)     { return accounts.findByNumber(num); }
    public List<Account> findAccountsByOwner(String ownerId)     { return accounts.findByOwnerId(ownerId); }
    public List<Account> findAllAccounts()                       { return accounts.findAll(); }

    //  Transaction Operations 
    public Transaction saveTransaction(Transaction t)              { return transactions.save(t); }
    public List<Transaction> findTransactionsByAccount(String num) { return transactions.findByAccountNumber(num); }
    public List<Transaction> findAllTransactions()                 { return transactions.findAll(); }
}
