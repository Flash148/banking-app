package com.bank;

import java.util.Scanner;

import com.bank.dao.CustomerDAOImpl;
import com.bank.menu.MainMenu;
import com.bank.model.Customer;
import com.bank.service.CustomerService;
import com.bank.util.MongoConnectionManager;


public class App {
    public static void main(String[] args) {

        try{
            MongoConnectionManager.testConnection();
        } finally{
            MongoConnectionManager.closeConnection();
        }
    //     System.out.println("Welcome to the Banking App!");
    //     Scanner scanner = new Scanner(System.in);


    // CustomerService service = new CustomerService(new CustomerDAOImpl());
    // MainMenu menu = new MainMenu(scanner, service);

    // menu.display();
    // scanner.close();
    

    // try {
    //     Customer c = service.register("mike1", "Mike", "R", "secret123");
    //     System.out.println("Registered " + c.getUsername() + " with ID: " + c.getCustomerId());

    //     Customer loggedIn = service.login("mike1", "secret123");
    //     System.out.println("Login OK: welcome " + loggedIn.getUsername());

    //     service.login("mike1", "wrongpassword");
    // } catch (Exception e) {
    //     System.out.println("Error: " + e.getMessage());
    //     }
    }
}
    

