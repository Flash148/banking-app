package com.bank.menu;
import java.util.Scanner;

import com.bank.exception.ValidationException;
import com.bank.model.Account;
import com.bank.model.AccountNote;
import com.bank.model.Customer;
import com.bank.model.Employee;
import com.bank.service.AccountService;
import com.bank.service.ActivityLogService;
import com.bank.service.AccountNoteService;
import com.bank.dao.mongodb.*;
import com.bank.service.CustomerService;
import com.bank.service.EmployeeService;
import com.bank.service.TransactionService;

public class MainMenu {
    private final Scanner scanner;
    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final EmployeeService employeeService;
    private final AccountNoteService accountNoteService;
    private final ActivityLogService activityLogService;


    public MainMenu(Scanner scanner, CustomerService customerService, AccountService accountService, TransactionService transactionService, EmployeeService employeeService, AccountNoteService accountNoteService, ActivityLogService activityLogService) {
        this.scanner = scanner;
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.employeeService = employeeService;
        this.accountNoteService = accountNoteService;
        this.activityLogService = activityLogService;
    }

    public void display() {
        boolean running = true;

        while (running) {
            //Display main menu options
            System.out.println();
            System.out.println("===== Welcome to the Bank App =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Employee login");
            System.out.println("0. Exit");
            System.out.print("Please select an option: ");

            String choice = scanner.nextLine().trim();
            
            try {
                switch (choice) {
                case "1":
                    register();
                    break;
                case "2":
                    login();
                    break;
                case "0":
                    running = false;
                    System.out.println("Exiting");
                    break;
                case "3":
                    employeeLogin();
                    break;
                default:
                    System.out.println("Invalid option. Please enter 1, 2, 3, or 0.");
                    break;
                }
            } catch (RuntimeException e) {
                System.out.println("An error occurred: " + e.getMessage());
                if (e.getCause() != null) {
                    System.out.println("Cause by: " + e.getCause().getMessage());
                }
            }

        }
    }

    private void register() {
        System.out.println();
        System.out.println("--- Register ---");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("First name: ");
        String firstName = scanner.nextLine();
        System.out.print("Last name: ");
        String lastName = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.println();

        try {
            Customer customer = customerService.register(username, firstName, lastName, password);
            System.out.println("Registration successful. Welcome, " + customer.getFirstName() + ". You can now log in");
        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
        }

    }

    private void login() {
        System.out.println();
        System.out.println("--- Login ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        System.out.println();

        Customer customer;
        try {
            customer = customerService.login(username, password);

        } catch (ValidationException e) {
            System.out.println("Login failed! " + e.getMessage());
            return; 
        }

        System.out.println("Login successful. Welcome back, " + customer.getFirstName() + ".");
        CustomerMenu customerMenu = new CustomerMenu(scanner, customer, accountService, transactionService, customerService);
        customerMenu.start();
    }

    private void employeeLogin()  {
        System.out.println();
        System.out.println("--- Employee Login ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        System.out.println();

        Employee employee;
        try {
            employee = employeeService.login(username, password);
        } catch (ValidationException e) {
            System.out.println("Login failed: " + e.getMessage());
            return;
        }

        System.out.println("Welcome, " + employee.getFirstName() + ".");
        EmployeeMenu employeeMenu = new EmployeeMenu(scanner, employee, customerService, accountService, transactionService, accountNoteService, activityLogService);
        employeeMenu.displayMenu();
    }
}
