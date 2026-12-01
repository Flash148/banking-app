package com.bank;

import java.util.Scanner;

import com.bank.dao.AccountDAOImpl;
import com.bank.dao.CustomerDAOImpl;
import com.bank.dao.EmployeeDAOImpl;
import com.bank.dao.TransactionDAOImpl;
import com.bank.dao.mongodb.*;
import com.bank.menu.MainMenu;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;
import com.bank.service.EmployeeService;
import com.bank.service.TransactionService;
import com.bank.service.AccountNoteService;
import com.bank.service.ActivityLogService;


public class App {
    public static void main(String[] args)  {
        System.out.println("Welcome to the Banking App!");
        Scanner scanner = new Scanner(System.in);


        CustomerService service = new CustomerService(new CustomerDAOImpl());
        AccountService accountService = new AccountService(new AccountDAOImpl());
        TransactionService transactionService = new TransactionService(new AccountDAOImpl(), new TransactionDAOImpl());
        EmployeeService employeeService = new EmployeeService(new EmployeeDAOImpl());
        AccountNoteService accountNoteService = new AccountNoteService(new MongoAccountNoteDAO());
        ActivityLogService activityLogService = new ActivityLogService(new MongoActivityLogDAO());

        MainMenu menu = new MainMenu(scanner, service, accountService, transactionService, employeeService, accountNoteService, activityLogService);

        menu.display();
        scanner.close();
    
    }
    
}
    

