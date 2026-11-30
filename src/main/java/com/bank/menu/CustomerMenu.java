package com.bank.menu;
import java.util.List;
import java.util.Scanner;

import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.Customer;
import com.bank.service.AccountService;


public class CustomerMenu {
    private final Scanner scanner;
    private final Customer customer;
    private final AccountService accountService;

    public CustomerMenu(Scanner scanner, Customer customer, AccountService accountService) {
        this.scanner = scanner;
        this.customer = customer;
        this.accountService = accountService;
    }

    public void start() {
        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("===== Customer Menu =====");
            System.out.println("1. Open an account");
            System.out.println("2. View my accounts");
            System.out.println("0. Logout");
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
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
            }
        }
    }

    private void openAccount() {
        System.out.println("1. Checking Account");
        System.out.println("2. Savings Account");
        System.out.print("Select an account type: ");
        
        String choice = scanner.nextLine().trim();
        
        AccountType type;
        switch (choice) {
            case "1":
                type = AccountType.CHECKING;
                break;
            case "2":
                type = AccountType.SAVINGS;
                break;
            default:
                System.out.println("Invalid option. Please try again.");
                return;
        }

        Account account = accountService.openAccount(customer.getCustomerId(), type);
        if (account != null) {
            System.out.println("Opened " + account.getAccountType() + " account #" + account.getAccountNum());
        } else {
            System.out.println("Failed to open an account. Please try again.");
        }
    }

    private void viewAccounts() {
        List<Account> accounts = accountService.getAccountsForCustomer(customer.getCustomerId());
        if (accounts.isEmpty()) {
            System.out.println("You do not have any accounts.");
            return;
        }
        System.out.println("Your accounts:");
        for (Account account : accounts) {
            System.out.println("# " + account.getAccountNum() + " - " + account.getAccountType() + " $" + account.getBalance() + " - " + account.getStatus());
        }

    }

}
