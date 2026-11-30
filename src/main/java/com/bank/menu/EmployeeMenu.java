package com.bank.menu;
import java.util.Scanner;

import com.bank.model.Employee;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;

public class EmployeeMenu {
    private final Scanner scanner;
    private final Employee employee;
    private final CustomerService customerService;
    private final AccountService accountService;

    public EmployeeMenu(Scanner scanner, Employee employee, CustomerService customerService, AccountService accountService) {
        this.scanner = scanner;
        this.employee = employee;
        this.customerService = customerService;
        this.accountService = accountService;
    }

    public void displayMenu() {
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
            case "1": case "2": case "3": case "4": case "5": case "7": case "8":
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
}
