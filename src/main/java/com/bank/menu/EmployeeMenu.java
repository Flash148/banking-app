package com.bank.menu;
import java.util.List;
import java.util.Scanner;

import com.bank.exception.ValidationException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Employee;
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

    public void displayMenu() throws ValidationException {
        boolean loggedIn = true;

    while (loggedIn) {
        System.out.println();
        System.out.println("====== Employee Menu ======");
        System.out.println("1. Look up a customer");
        System.out.println("2. View a customer's accounts");
        System.out.println("3. View an account's transaction history");
        System.out.println("4. Freeze an account");
        System.out.println("5. Unfreeze an account");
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
                System.out.println("Coming soon...");
                break;
            case "4": 
                System.out.println("Coming soon...");
                break;
            case "5": 
                System.out.println("Coming soon...");
                break;
            case "7": 
                System.out.println("Coming soon...");
                break;
            case "8":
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

    private void lookUpCustomer() throws ValidationException {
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

    private void viewCustomerAccounts() throws ValidationException {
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
}
