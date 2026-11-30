package com.bank;

import java.util.Scanner;

import com.bank.dao.AccountDAOImpl;
import com.bank.dao.CustomerDAOImpl;
import com.bank.dao.TransactionDAOImpl;
import com.bank.menu.MainMenu;
import com.bank.model.Customer;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;


public class App {
    public static void main(String[] args) {
        System.out.println("Welcome to the Banking App!");
        Scanner scanner = new Scanner(System.in);


    CustomerService service = new CustomerService(new CustomerDAOImpl());
    AccountService accountService = new AccountService(new AccountDAOImpl());
    TransactionService transactionService = new TransactionService(new AccountDAOImpl(), new TransactionDAOImpl());
    MainMenu menu = new MainMenu(scanner, service, accountService, transactionService);

    menu.display();
    scanner.close();
    

    try {
        Customer c = service.register("mike1", "Mike", "R", "secret123");
        System.out.println("Registered " + c.getUsername() + " with ID: " + c.getCustomerId());

        Customer loggedIn = service.login("mike1", "secret123");
        System.out.println("Login OK: welcome " + loggedIn.getUsername());

        service.login("mike1", "wrongpassword");
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
        }
    }
}
    

