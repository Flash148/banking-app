package com.bank.menu;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import com.bank.exception.InvalidTransactionException;
import com.bank.exception.ValidationException;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;

public class CustomerMenu {
    private final Scanner scanner;
    private final Customer customer;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final CustomerService customerService;

    private void header(String title) {
        System.out.println();
        System.out.println("====== " + title + " ======");
        System.out.println();
    }

    private String money(BigDecimal amount) {
        return String.format("$%,.2f", amount);
    }

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a");

    public CustomerMenu(Scanner scanner, Customer customer, AccountService accountService, TransactionService transactionService, CustomerService customerService) {
        this.scanner = scanner;
        this.customer = customer;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.customerService = customerService;
    }

    private Integer readAccountNum(String prompt) {
        System.out.print(prompt + " (or press Enter to go back): ");
        String input = scanner.nextLine().trim();
        try {
            if (input.isEmpty()) {
                return null;
            }
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid account number.");
        }
        return null;
    }

    private BigDecimal readAmount() {
        System.out.print("Amount (or press Enter to go back): $");
        String input = scanner.nextLine().trim();
        try {
            if (input.isEmpty()) {
                return null;
            }
            BigDecimal amount = new BigDecimal(input);  
            if (amount.scale() > 2) {        
                System.out.println("Amounts can have at most 2 decimal places, like $25.50");
                return null;
            }
            return amount;                              
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid amount, like $50 or $25.50");
        }
        return null;
    }

    public void start() {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println();
            System.out.println("===== Customer Menu =====");
            System.out.println("1. Open an account");
            System.out.println("2. View my accounts");
            System.out.println("3. Make a deposit");
            System.out.println("4. Make a withdrawal");
            System.out.println("5. Close account");
            System.out.println("6. Transfer funds");
            System.out.println("7. View transaction history");
            System.out.println("8. Update profile");
            System.out.println("0. Logout");
            System.out.println();
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    openAccount();
                    break;
                case "2":
                    viewAccounts();
                    break;
                case "0":
                    loggedIn = false;
                    System.out.println("Successfully logged out.");
                    break;
                case "3":
                    deposit();
                    break;
                case "4":
                    withdraw();
                    break;
                case "5":
                    closeAccount();
                    break;
                case "6":
                    transferFunds();
                    break;
                case "7":
                    viewTransactionHistory();
                    break;
                case "8":
                    updateProfile();
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
            }
        }
    }

    private void openAccount() {
        System.out.println("1. Checking Account");
        System.out.println("2. Savings Account");
        System.out.println("0. Cancel and return");
        System.out.println();
        System.out.print("Select an account type: ");
        
        String choice = scanner.nextLine().trim();
        System.out.println();


        AccountType type;
        switch (choice) {
            case "1":
                type = AccountType.CHECKING;
                break;
            case "2":
                type = AccountType.SAVINGS;
                break;
            case "0":
                return;
            default:
                System.out.println("Invalid option. Please try again.");
                return;
        }

        Account account = accountService.openAccount(customer.getCustomerId(), type);
        if (account != null) {
            System.out.println("Opened " + account.getAccountType() + ". Your new account #" + account.getAccountNum());
        } else {
            System.out.println("Failed to open an account. Please try again.");
        }
    }

    private void viewAccounts() {
        header("View Accounts");
        List<Account> accounts = accountService.getAccountsForCustomer(customer.getCustomerId());
        if (accounts.isEmpty()) {
            System.out.println("You do not have any accounts.");
            return;
        }
        System.out.println("Your accounts:");
        System.out.printf("%-10s %-10s %15s   %s%n", "Account #", "Type", "Balance", "Status");
        System.out.printf("%-10s %-10s %15s   %s%n", "---------", "----", "-------", "------");
        for (Account account : accounts) {
            System.out.printf("%-10s %-10s %15s   %s%n",
                    account.getAccountNum(),
                    account.getAccountType(),
                    money(account.getBalance()),
                    account.getStatus());
        }

    }

    private void deposit() {
        header("Deposit");
        Integer accountNum = readAccountNum("Enter the account number to deposit into");
        if (accountNum == null) {
            return;
        }

        BigDecimal amount = readAmount();
        if (amount == null) {
            return;
        }

        try {
            Account account = transactionService.deposit(customer.getCustomerId(), accountNum, amount);
            System.out.println();
            System.out.println("Deposited " + money(amount) + " into account #" + account.getAccountNum());
        } catch (InvalidTransactionException e) {
            System.out.println("Failed to deposit: " + e.getMessage());
        }
    }

    private void withdraw() {
        header("Withdraw");
        Integer accountNum = readAccountNum("Enter the account number to withdraw from");
        if (accountNum == null) {
            return;
        }

        BigDecimal amount = readAmount();
        if (amount == null) {
            return;
        }

        System.out.println();

        try {
            Account account = transactionService.withdraw(customer.getCustomerId(), accountNum, amount);
            System.out.println("Withdrew " + money(amount) + " from account #" + account.getAccountNum());
        } catch (InvalidTransactionException e) {
            System.out.println("Failed to withdraw: " + e.getMessage());
        }
    }

    private void closeAccount() {
        header("Close Account");
        Integer accountNum = readAccountNum("Enter the account number to close");
        if (accountNum == null) {
            return;
        }

        System.out.print("Are you sure you want to close account #" + accountNum + "? (y/n): ");
        String confirmation = scanner.nextLine();
        if (!confirmation.equalsIgnoreCase("y") && !confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Account closure cancelled."); return;
        }

        try {
            accountService.closeAccount(customer.getCustomerId(), accountNum);
            System.out.println("Account #" + accountNum + " has been closed.");
        } catch (InvalidTransactionException e) {
            System.out.println("Failed to close account: " + e.getMessage());
        }
    }

    private void transferFunds() {
        header("Transfer Funds");
        Integer fromAccountNum = readAccountNum("Enter the account number to transfer from");
        if (fromAccountNum == null) {
            return;
        }

        Integer toAccountNum = readAccountNum("Enter the account number to transfer to" );
        if (toAccountNum == null) {
            return;
        }

        BigDecimal amount = readAmount();
        if (amount == null) {
            return;
        }

        System.out.println();

        try {
            transactionService.transfer(customer.getCustomerId(), fromAccountNum, toAccountNum, amount);
            System.out.println("Transferred " + money(amount) + " from account #" + fromAccountNum + " to account #" + toAccountNum);
        } catch (InvalidTransactionException e) {
            System.out.println("Failed to transfer funds: " + e.getMessage());
        }
    }

    private void viewTransactionHistory() {
        header("View Transaction History");
        Integer accountNum = readAccountNum("Enter the account number to view transaction history for");
        if (accountNum == null) {
            return;
        }
        System.out.println();

        TransactionType[] types = TransactionType.values();
        System.out.println("0. All Transactions");
        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + types[i]);
        }
        System.out.print("Filter by (enter the number): ");
        String filterInput = scanner.nextLine().trim();

        int filterChoice;

        try {
            filterChoice = Integer.parseInt(filterInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid option.");
            return;
        }
        if (filterChoice < 0 || filterChoice > types.length) {
            System.out.println("Invalid option.");
            return;
        }

        System.out.println();
        try {
            List<Transaction> transactions;
            if (filterChoice == 0) {
                transactions = transactionService.getHistory(customer.getCustomerId(), accountNum);
            } else {
                transactions = transactionService.getHistoryByType(customer.getCustomerId(), accountNum, types[filterChoice - 1]);
            }
            System.out.printf("%-22s %-14s %12s %14s%n", "Date", "Type", "Amount", "Balance");
            System.out.printf("%-22s %-14s %12s %14s%n", "-".repeat(22), "-".repeat(14), "-".repeat(12), "-".repeat(14));
            for (Transaction t : transactions) {
                System.out.printf("%-22s %14s %12s %14s%n",
                    t.getCreatedAt().withNano(0).format(DATE_FORMAT),
                    t.getTransactionType(),
                    money(t.getAmount()),
                    money(t.getResultingBalance()));
            }
        } catch (InvalidTransactionException e) {
            System.out.println("Failed to retrieve transaction history for account #" + accountNum + ": " + e.getMessage());
        }
    }

    private void updateProfile() {
        header("Update Profile");
        System.out.print("First name [" + customer.getFirstName() + "] (press Enter to keep current): ");
        String firstName = scanner.nextLine().trim();
        if (firstName.isEmpty()) {
            firstName = customer.getFirstName();
        }
        System.out.print("Last name [" + customer.getLastName() + "] (press Enter to keep current): ");

        String lastName = scanner.nextLine().trim();
        if (lastName.isEmpty()) {
            lastName = customer.getLastName();
        }

        try {
            if (firstName.equals(customer.getFirstName()) && lastName.equals(customer.getLastName())) {
                System.out.println("No changes detected.");
                return;
            }
            customerService.updateProfile(customer,firstName, lastName);
            System.out.println("Profile updated successfully.");
        } catch (ValidationException e) {
            System.out.println("Failed to update profile: " + e.getMessage());
        }
    }
}


