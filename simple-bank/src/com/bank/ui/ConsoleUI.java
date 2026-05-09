package com.bank.ui;

import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.BankService;

import java.util.List;
import java.util.Scanner;


public class ConsoleUI {

    private final BankService service = new BankService();
    private final Scanner     scanner = new Scanner(System.in);

    // The currently logged-in customer (null if nobody is logged in)
    private Customer currentCustomer = null;

    // ══════════════════════════════════════════════════════════════
    //  APPLICATION ENTRY POINT
    // ══════════════════════════════════════════════════════════════

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            if (currentCustomer == null) {
                running = showMainMenu();
            } else {
                showDashboard();
            }
        }
        System.out.println("\n  Thank you for banking with us. Goodbye!");
        scanner.close();
    }

   
    private boolean showMainMenu() {
        printDivider();
        System.out.println("  MAIN MENU");
        printDivider();
        System.out.println("  1. Login");
        System.out.println("  2. Register");
        System.out.println("  0. Exit");
        printDivider();

        String choice = prompt("  Choose");
        return switch (choice) {
            case "1" -> { handleLogin();    yield true; }
            case "2" -> { handleRegister(); yield true; }
            case "0" -> false;
            default  -> { printError("Invalid option. Please choose 1, 2 or 0."); yield true; }
        };
    }

    private void showDashboard() {
        printDivider();
        System.out.println("  Welcome, " + currentCustomer.getFirstName() + "!");
        printDivider();
        System.out.println("  1. View My Accounts");
        System.out.println("  2. Open New Account");
        System.out.println("  3. Deposit");
        System.out.println("  4. Withdraw");
        System.out.println("  5. Transfer");
        System.out.println("  6. Transaction History");
        System.out.println("  7. Account Balance");
        System.out.println("  8. Change PIN");
        System.out.println("  9. Logout");
        System.out.println("  0. Exit");
        printDivider();

        String choice = prompt("  Choose");
        switch (choice) {
            case "1" -> handleViewAccounts();
            case "2" -> handleOpenAccount();
            case "3" -> handleDeposit();
            case "4" -> handleWithdraw();
            case "5" -> handleTransfer();
            case "6" -> handleHistory();
            case "7" -> handleBalance();
            case "8" -> handleChangePin();
            case "9" -> handleLogout();
            case "0" -> System.exit(0);
            default  -> printError("Invalid option.");
        }
    }

    
    private void handleLogin() {
        printDivider();
        System.out.println("  LOGIN");
        printDivider();
        try {
            String email = prompt("  Email");
            String pin   = promptSecret("  PIN (4 digits)");
            currentCustomer = service.login(email, pin);
            printSuccess("Login successful! Welcome, " + currentCustomer.getFirstName() + ".");
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleRegister() {
        printDivider();
        System.out.println("  REGISTER NEW CUSTOMER");
        printDivider();
        try {
            String firstName = prompt("  First Name");
            String lastName  = prompt("  Last Name");
            String email     = prompt("  Email");
            String pin       = promptSecret("  Choose a 4-digit PIN");
            String confirmPin = promptSecret("  Confirm PIN");

            if (!pin.equals(confirmPin)) {
                printError("PINs do not match.");
                return;
            }

            Customer customer = service.registerCustomer(firstName, lastName, email, pin);
            printSuccess("Registration successful!");
            System.out.println("  Your Customer ID: " + customer.getId());
            System.out.println("  You can now log in.");
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleLogout() {
        printSuccess("Logged out successfully. Goodbye, " + currentCustomer.getFirstName() + "!");
        currentCustomer = null;
    }

   
    private void handleViewAccounts() {
        printDivider();
        System.out.println("  MY ACCOUNTS");
        printDivider();
        List<Account> accounts = service.getCustomerAccounts(currentCustomer.getId());
        if (accounts.isEmpty()) {
            System.out.println("  You have no accounts yet. Choose option 2 to open one.");
        } else {
            accounts.forEach(a -> System.out.println("  " + a));
        }
    }

    private void handleOpenAccount() {
        printDivider();
        System.out.println("  OPEN NEW ACCOUNT");
        printDivider();
        System.out.println("  1. Savings Account");
        System.out.println("  2. Checking Account");

        try {
            String typeChoice = prompt("  Account Type");
            Account.AccountType type = switch (typeChoice) {
                case "1" -> Account.AccountType.SAVINGS;
                case "2" -> Account.AccountType.CHECKING;
                default  -> throw new IllegalArgumentException("Invalid account type.");
            };

            double initialDeposit = promptAmount("  Initial Deposit (R) [0 for none]");
            Account account = service.openAccount(currentCustomer.getId(), type, initialDeposit);
            printSuccess("Account opened successfully!");
            System.out.println("  Account Number : " + account.getAccountNumber());
            System.out.println("  Type           : " + account.getType().getDisplayName());
            System.out.printf("  Balance        : R%.2f%n", account.getBalance());
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

  
    //  TRANSACTION HANDLERS
   
    private void handleDeposit() {
        printDivider();
        System.out.println("  DEPOSIT");
        printDivider();
        try {
            String accountNumber = pickAccount();
            if (accountNumber == null) return;
            double amount      = promptAmount("  Amount to Deposit (R)");
            String description = prompt("  Description (optional, press Enter to skip)");

            Transaction txn = service.deposit(accountNumber, amount, description);
            printSuccess("Deposit successful!");
            printTransaction(txn);
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleWithdraw() {
        printDivider();
        System.out.println("  WITHDRAW");
        printDivider();
        try {
            String accountNumber = pickAccount();
            if (accountNumber == null) return;
            double amount      = promptAmount("  Amount to Withdraw (R)");
            String description = prompt("  Description (optional, press Enter to skip)");

            Transaction txn = service.withdraw(accountNumber, amount, description);
            printSuccess("Withdrawal successful!");
            printTransaction(txn);
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleTransfer() {
        printDivider();
        System.out.println("  TRANSFER");
        printDivider();
        try {
            System.out.println("  FROM account:");
            String fromAccount = pickAccount();
            if (fromAccount == null) return;

            String toAccount = prompt("  TO Account Number");
            double amount    = promptAmount("  Amount to Transfer (R)");

            // Show confirmation
            System.out.printf("%n  Confirm transfer of R%.2f from %s to %s? (y/n): ",
                amount, fromAccount, toAccount);
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (!confirm.equals("y")) {
                System.out.println("  Transfer cancelled.");
                return;
            }

            service.transfer(fromAccount, toAccount, amount);
            printSuccess("Transfer successful!");
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleHistory() {
        printDivider();
        System.out.println("  TRANSACTION HISTORY");
        printDivider();
        try {
            String accountNumber = pickAccount();
            if (accountNumber == null) return;

            List<Transaction> history = service.getTransactionHistory(accountNumber);
            System.out.println();
            System.out.printf("  %-20s %-16s %14s    %s%n",
                "Date & Time", "Type", "Amount", "Balance After");
            System.out.println("  " + "─".repeat(72));

            if (history.isEmpty()) {
                System.out.println("  No transactions yet.");
            } else {
                history.forEach(t -> System.out.println("  " + t));
            }
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleBalance() {
        printDivider();
        System.out.println("  ACCOUNT BALANCE");
        printDivider();
        try {
            String accountNumber = pickAccount();
            if (accountNumber == null) return;

            Account account = service.getAccount(accountNumber);
            System.out.println();
            System.out.println("  Account   : " + account.getAccountNumber());
            System.out.println("  Type      : " + account.getType().getDisplayName());
            System.out.printf( "  Balance   : R%.2f%n", account.getBalance());
            System.out.println("  Status    : " + account.getStatus());
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void handleChangePin() {
        printDivider();
        System.out.println("  CHANGE PIN");
        printDivider();
        try {
            String oldPin    = promptSecret("  Current PIN");
            String newPin    = promptSecret("  New PIN (4 digits)");
            String confirmPin = promptSecret("  Confirm New PIN");

            if (!newPin.equals(confirmPin)) {
                printError("New PINs do not match.");
                return;
            }
            currentCustomer.changePin(oldPin, newPin);
            printSuccess("PIN changed successfully.");
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

  
    //  HELPER METHODS
 

    /**
     * Show the customer's accounts and let them pick one by number.
     * Returns the account number string, or null if they have none.
     */
    private String pickAccount() {
        List<Account> accounts = service.getCustomerAccounts(currentCustomer.getId());
        if (accounts.isEmpty()) {
            printError("You have no accounts. Please open one first (Option 2).");
            return null;
        }
        if (accounts.size() == 1) {
            System.out.println("  Using account: " + accounts.get(0).getAccountNumber());
            return accounts.get(0).getAccountNumber();
        }
        System.out.println("  Your accounts:");
        for (int i = 0; i < accounts.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + accounts.get(i));
        }
        String choice = prompt("  Select account number (1-" + accounts.size() + ")");
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx < 0 || idx >= accounts.size()) throw new NumberFormatException();
            return accounts.get(idx).getAccountNumber();
        } catch (NumberFormatException e) {
            printError("Invalid selection.");
            return null;
        }
    }

    private String prompt(String message) {
        System.out.print(message + ": ");
        return scanner.nextLine().trim();
    }

    private String promptSecret(String message) {
        // In a real terminal, System.console().readPassword() hides input
        // NetBeans console doesn't support this, so we use regular input
        System.out.print(message + ": ");
        return scanner.nextLine().trim();
    }

    private double promptAmount(String message) {
        while (true) {
            try {
                String input = prompt(message);
                double value = Double.parseDouble(input);
                if (value < 0) throw new NumberFormatException();
                return value;
            } catch (NumberFormatException e) {
                printError("Please enter a valid positive number (e.g. 500 or 1250.50).");
            }
        }
    }

    private void printTransaction(Transaction txn) {
        System.out.printf("  Amount  : R%.2f%n", txn.getAmount());
        System.out.printf("  Balance : R%.2f%n", txn.getBalanceAfter());
        System.out.println("  Ref     : " + txn.getId());
    }

    private void printDivider() {
        System.out.println("  " + "═".repeat(50));
    }

    private void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║         JAVA BANKING SYSTEM  v1.0                ║");
        System.out.println("  ║         Simple. Secure. Pure Java.               ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printSuccess(String message) {
        System.out.println("\n  ✓ " + message + "\n");
    }

    private void printError(String message) {
        System.out.println("\n  ✗ ERROR: " + message + "\n");
    }
}
