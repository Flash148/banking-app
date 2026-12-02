package com.bank.menu;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import com.bank.exception.InvalidTransactionException;
import com.bank.exception.ValidationException;
import com.bank.model.Account;
import com.bank.model.AccountNote;
import com.bank.model.ActivityLog;
import com.bank.model.Customer;
import com.bank.model.Employee;
import com.bank.model.Transaction;
import com.bank.service.AccountNoteService;
import com.bank.service.AccountService;
import com.bank.service.ActivityLogService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;


public class EmployeeMenu {
    private final Scanner scanner;
    private final Employee employee;
    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final AccountNoteService accountNoteService;
    private final ActivityLogService activityLogService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm a");

    public EmployeeMenu(Scanner scanner, Employee employee, CustomerService customerService, AccountService accountService, TransactionService transactionService, AccountNoteService accountNoteService, ActivityLogService activityLogService) {
        this.scanner = scanner;
        this.employee = employee;
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.accountNoteService = accountNoteService;
        this.activityLogService = activityLogService;
    }

    private void header(String title) {
        System.out.println();
        System.out.println("====== " + title + " ======");
        System.out.println();
    }

    private String money(BigDecimal amount) {
    return String.format("$%,.2f", amount);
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
        System.out.println();
        System.out.print("Select an option: ");
        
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
                accountNotesMenu();
                break;
            case "8":
                viewActivityLogs();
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
        header("Look Up Customer");
        System.out.print("Search by a customer's name or username (or press Enter to cancel): ");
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

        System.out.println();
        System.out.println("Matching customers:");
        System.out.printf("%-6s %-15s %-15s %-15s%n", "ID", "Username", "First Name", "Last Name");
        System.out.printf("%-6s %-15s %-15s %-15s%n", "--", "--------", "----------", "---------");
        for (Customer customer : results) {
        System.out.printf("%-6d %-15s %-15s %-15s%n",
            customer.getCustomerId(),
            customer.getUsername(),
            customer.getFirstName(),
            customer.getLastName());
}
    }

    private void viewCustomerAccounts()  {
        header("View Customer Accounts");
        System.out.print("Enter the customer's username to view their accounts (or press Enter to cancel): ");
        String name = scanner.nextLine().trim();
        System.out.println();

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



    private void viewAccountHistory() {
        header("View Account History");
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
        System.out.println();
        System.out.println("Transaction history for account #" + accountNum + ":");
        System.out.printf("%-22s %-14s %12s %14s  %s%n", "Date", "Type", "Amount", "Balance", "Initiated By");
        System.out.println("-".repeat(22) + " " + "-".repeat(14) + " " + "-".repeat(12) + " " + "-".repeat(14) + " " + "-".repeat(12));
        for (Transaction transaction : history) {
            String by = (transaction.getInitiatedByEmployeeId() != null)
            ? "Employee #" + transaction.getInitiatedByEmployeeId() : "Customer";
            System.out.printf("%-22s %-14s %12s %14s  %s%n",
            transaction.getCreatedAt().format(DATE_FORMATTER),
            transaction.getTransactionType(),
            money(transaction.getAmount()),
            money(transaction.getResultingBalance()),
            by);
        }
    }



    private void freezeAccount()  {
        header("Freeze Account");
        Integer accountNum = readAccountNum("Enter the account number to freeze");
        if (accountNum == null) {
            return;
        }

        System.out.println("Are you sure you want to freeze account # " + accountNum + "? (y/n)");
        String confirm = scanner.nextLine().trim();
        if (!(confirm.equalsIgnoreCase("y") || confirm.equalsIgnoreCase("yes"))) {
            System.out.println("Freeze operation cancelled.");
            return;
        }
        System.out.println();

        try {
            accountService.freezeAccount(employee.getEmployeeId(), accountNum);
            System.out.println("Account #" + accountNum + " has been frozen.");
            activityLogService.recordActivity(accountNum, 0, employee.getEmployeeId(), "ACCOUNT_STATUS", "Account Frozen", "Employee froze account #" + accountNum, List.of("account-update", "employee-action"));

        } catch (InvalidTransactionException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    private void unfreezeAccount() {
        header("Unfreeze Account");
        Integer accountNum = readAccountNum("Enter the account number to unfreeze");
        if (accountNum == null) {
            return;
        }
        System.out.println("Are you sure you want to unfreeze account # " + accountNum + "? (y/n)");
        String confirm = scanner.nextLine().trim();
        if (!(confirm.equalsIgnoreCase("y") || confirm.equalsIgnoreCase("yes"))) {
            System.out.println("Unfreeze operation cancelled.");
            return;
        }
        System.out.println();
        try {
            accountService.unfreezeAccount(employee.getEmployeeId(), accountNum);
            System.out.println("Account #" + accountNum + " has been unfrozen.");
            activityLogService.recordActivity(accountNum, 0, employee.getEmployeeId(), "ACCOUNT_STATUS", "Account Unfrozen", "Employee unfroze account #" + accountNum, List.of("account-update", "employee-action"));

        } catch (InvalidTransactionException e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    private void wireTransfer() {
        header("Wire Transfer");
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
        String wireConfirm = scanner.nextLine().trim();
        if (!(wireConfirm.equalsIgnoreCase("y") || wireConfirm.equalsIgnoreCase("yes"))) {
            System.out.println("Wire transfer cancelled.");
            return;
        }
        System.out.println();

        try {
            transactionService.wireTransfer(employee.getEmployeeId(), fromAccountNum, toAccountNum, amount);
            System.out.println("Wired " + money(amount) + " from account #" + fromAccountNum
                    + " to account #" + toAccountNum + ".");
            activityLogService.recordActivity(fromAccountNum, 0, employee.getEmployeeId(), "WIRE_TRANSFER", "Wire transfer", note, List.of("wire-transfer", "employee-action"));
        } catch (InvalidTransactionException e) {
            System.out.println("Wire transfer failed: " + e.getMessage());
        }
    }
    
    private void accountNotesMenu(){
        boolean running = true;

        while(running){
            System.out.println("\n====== Account Notes ======");
            System.out.println("1. Create account note");
            System.out.println("2. View account notes");
            System.out.println("0. Back");

            String choice = scanner.nextLine().trim();
            switch(choice){
                case "1":
                    createAccountNote();
                    break;
                case "2":
                    viewAccountNotes();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void createAccountNote(){
        Integer accountNum = readAccountNum("Enter the account number");
        if(accountNum == null){return;}

        System.out.println("Enter transaction ID (0 if not related to a transaction): ");
        String transactionInput = scanner.nextLine().trim();

        int transactionId;

        try{
            transactionId = Integer.parseInt(transactionInput);
            if(transactionId < 0){
                System.out.println("Transaction ID cannot be negative.");
                return;
            }
        } catch (NumberFormatException e){
            System.out.println("Invalid transaction ID.");
            return;
        }
        System.out.println("Enter note title");
        String title = scanner.nextLine().trim();

        System.out.println("Enter note description: ");
        String description = scanner.nextLine().trim();

        System.out.println("Enter tags separated by commas:");
        List<String> tags = Arrays.stream(scanner.nextLine().split(","))
                            .map(String::trim).filter(tag -> !tag.isEmpty()).toList();
                            
        System.out.println();

        try{
            AccountNote note = new AccountNote(accountNum, transactionId, employee.getEmployeeId(), "NOTE", title, description, tags);

            accountNoteService.createNote(note);

            System.out.println("Account note successfully created.");
            System.out.println("Note ID: " + note.getID());
            activityLogService.recordActivity(accountNum, transactionId, employee.getEmployeeId(), "NOTE_CREATION", "Note Creation", "Employee created a note for account #" + accountNum, tags);
        } catch (IllegalArgumentException e){
            System.out.println("Could not create account note: " + e.getMessage());
        }
    }

    private void viewAccountNotes(){
        Integer accountNum = readAccountNum("Enter the account number");
        if (accountNum == null){return;}

        try{
            List<AccountNote> notes = accountNoteService.getNotesByAccount(accountNum);
            if(notes.isEmpty()){
                System.out.println("No notes found for account #" + accountNum);
                return;
            }
            
            System.out.println("\nNotes for account #" + accountNum);

            for(AccountNote note : notes){
                System.out.println("--------------------");
                System.out.println("Note ID: " + note.getID());
                System.out.println("Title: " + note.getTitle());
                System.out.println("Type: " + note.getType());
                System.out.println("Description: " + note.getDescription());
                System.out.println("Employee ID: " + note.getEmployeeID());
                System.out.println("Tags: " + note.getTags());
                System.out.println("Created: " + note.getCreatedAt());
            }
        } catch (IllegalArgumentException e){
            System.out.println("Could not retrieve notes: " + e.getMessage());
        }
    }

    private void viewActivityLogs() {
        Integer accountNum = readAccountNum("Enter the account number");
        if(accountNum == null){return;}

        try {
            List<ActivityLog> logs = activityLogService.getActivitiesByAccount(accountNum);

            if(logs.isEmpty()){
                System.out.println("No activity logs found for account #" + accountNum);
                return;
            }
            
            System.out.println("\nActivity logs for account #" + accountNum);
            
            for(ActivityLog log : logs){
                System.out.println("--------------------");
                System.out.println("Log ID: " + log.getID());
                System.out.println("Type: "+ log.getType());
                System.out.println("Title: " + log.getTitle());
                System.out.println("Description: " + log.getDescription());
                System.out.println("Employee ID: " + log.getEmployeeID());
                System.out.println("Tags: " + log.getTags());
                System.out.println("Created: " + log.getCreatedAt());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Could not retrieve activity logs: " + e.getMessage());
        }
    }
}
