package com.bank.menu;
import com.bank.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import com.bank.exception.InvalidTransactionException;
import com.bank.exception.ValidationException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Employee;
import com.bank.model.Transaction;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;


public class EmployeeMenu {
    private final Scanner scanner;
    private final Employee employee;
    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public EmployeeMenu(Scanner scanner, Employee employee, CustomerService customerService, AccountService accountService, TransactionService transactionService) {
        this.scanner = scanner;
        this.employee = employee;
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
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
        System.out.println("Amount (or press Enter to go back): $");
        String input = scanner.nextLine().trim();
        try {
            if (input.isEmpty()) {
                return null;
            }
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            System.out.println("please enter a valid amount, like 50 or 25.50");
        }
        return null;
    }

    public void displayMenu()  {
        boolean loggedIn = true;

    while (loggedIn) {
        System.out.println();
        System.out.println("====== Employee Menu ======");
        System.out.println("1. Look up a customer");
        System.out.println("2. View a customer's accounts");
        System.out.println("3. View an account's transaction history");
        System.out.println("4. Freeze an account");
        System.out.println("5. Unfreeze an account");
        System.out.println("6. Wire Transfer");
        System.out.println("7. Account notes");
        System.out.println("8. Activity log");
        System.out.println("0. Logout");
        
        String choice = scanner.nextLine().trim();

        try {
            switch (choice) {
            case "1": 
                lookUpCustomer();
                break;
            case "2":
                viewCustomerAccounts();
                break;
            case "3": 
                viewAccountHistory();
                break;
            case "4": 
                freezeAccount();
                break;
            case "5": 
                unfreezeAccount();
                break;
            case "6": 
                wireTransfer();
                break;
            case "7":
                System.out.println("Coming soon...");
                break;
            case "0":
                loggedIn = false;
                System.out.println("Successfully logged out.");
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
                break;
            }
        } catch (RuntimeException e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }

    private void lookUpCustomer()  {
        System.out.print("Search by a customer's name (or press Enter to cancel): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            return;
        }

        List<Customer> results;
        try {
            results = customerService.searchByName(name);
        } catch (ValidationException e) {
            System.out.println("An error occurred: " + e.getMessage());
            return;
        }

        if (results.isEmpty()) {
            System.out.println("No customers found matching \"" + name + "\"");
            return;
        }

        System.out.println("Matching customers:");
        for (Customer customer : results) {
            System.out.println(" ID " + customer.getCustomerId() + " - " + customer.getUsername() + " - " + customer.getFirstName() + " - " + customer.getLastName());
        }
    }

    private void viewCustomerAccounts()  {
        System.out.print("Enter the customer's username to view their accounts (or press Enter to cancel): ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            return;
        }

        Customer customer;
        try {
            customer = customerService.findByUsername(name);
        } catch (ValidationException e) {
            System.out.println("An error occurred: " + e.getMessage());
            return;
        }

        if (customer == null) {
            System.out.println("Customer with username \"" + name + "\" not found.");
            return;
        }

        List<Account> accounts = accountService.getAccountsForCustomer(customer.getCustomerId());

        if (accounts.isEmpty()) {
            System.out.println("No accounts found for customer \"" + name + "\"");
            return;
        }

        System.out.println("Accounts for customer \"" + name + "\":");
        for (Account account : accounts) {
            System.out.println(" ID " + account.getAccountNum() + " - " + account.getAccountType() + " - $" + account.getBalance() + " - " + account.getStatus());
        }
    }



    private void viewAccountHistory() {
        Integer accountNum = readAccountNum("Enter the account number to view history");
        if (accountNum == null) {
            return;
        }

        List<Transaction> history;
        try {
            history = transactionService.getAccountHistory(accountNum);
        } catch (InvalidTransactionException e) {
            System.out.println("An error occurred: " + e.getMessage());
            return;
        }
        if (history.isEmpty()) {
            System.out.println("No transaction history found for account #" + accountNum);
            return;
        }

        System.out.println("Transaction history for account #" + accountNum + ":");
        for (Transaction transaction : history) {
            System.out.println(" ID " + transaction.getTransactionId() + " - " + transaction.getTransactionType() + " - $" + transaction.getAmount() + " - balance $" + transaction.getResultingBalance()
            + " - " + transaction.getCreatedAt().withNano(0) + (transaction.getInitiatedByEmployeeId() != null ? " - by employee #" + transaction.getInitiatedByEmployeeId() : ""));
        }
    }



    private void freezeAccount()  {
        Integer accountNum = readAccountNum("Enter the account number to freeze");
        if (accountNum == null) {
            return;
        }

        System.out.println("Are you sure you want to freeze account # " + accountNum + "? (yes/no)");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Freeze operation cancelled.");
            return;
        }

        try {
            accountService.freezeAccount(employee.getEmployeeId(), accountNum);
            System.out.println("Account #" + accountNum + " has been frozen.");
        } catch (InvalidTransactionException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    private void unfreezeAccount() {
        Integer accountNum = readAccountNum("Enter the account number to unfreeze");
        if (accountNum == null) {
            return;
        }
        System.out.println("Are you sure you want to unfreeze account # " + accountNum + "? (yes/no)");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Unfreeze operation cancelled.");
            return;
        }

        try {
            accountService.unfreezeAccount(employee.getEmployeeId(), accountNum);
            System.out.println("Account #" + accountNum + " has been unfrozen.");
        } catch (InvalidTransactionException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    private void wireTransfer() {
        Integer fromAccountNum = readAccountNum("Wire FROM account");
        if (fromAccountNum == null) return;

        Integer toAccountNum = readAccountNum("Wire TO account");
        if (toAccountNum == null) return;

        BigDecimal amount = readAmount();
        if (amount == null) return;

        // US-23: a note is required, so collect it BEFORE any money moves
        System.out.print("Reason for this wire (required): ");
        String note = scanner.nextLine().trim();
        if (note.isEmpty()) {
            System.out.println("A note is required for wire transfers. Cancelled.");
            return;
        }

        System.out.print("Wire $" + amount + " from #" + fromAccountNum + " to #" + toAccountNum + "? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Wire transfer cancelled.");
            return;
        }

        try {
            transactionService.wireTransfer(employee.getEmployeeId(), fromAccountNum, toAccountNum, amount);
            System.out.println("Wired $" + amount + " from account #" + fromAccountNum
                    + " to account #" + toAccountNum + ".");
            // TODO (after Mongo merge): pass `note` to the service so it's saved
        } catch (InvalidTransactionException e) {
            System.out.println("Wire transfer failed: " + e.getMessage());
        }
    }
}
