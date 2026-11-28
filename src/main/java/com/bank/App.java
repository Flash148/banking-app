package com.bank;

import java.util.Scanner;

import com.bank.dao.CustomerDAOImpl;
import com.bank.menu.MainMenu;
import com.bank.service.CustomerService;


public class App {
    public static void main(String[] args) {
        System.out.println("Welcome to the Banking App!");
        Scanner scanner = new Scanner(System.in);


            //Testing connection
    //     try (java.sql.Connection conn = com.bank.util.ConnectionUtil.getConnection()) {
    //         System.out.println("Connected to: " + conn.getMetaData().getURL());
    //     } catch (Exception e) {
    //         System.out.println("Failed to connect to the database: " + e.getMessage());
    //     }
    // }

    // Testing EmployeeDAO implementation
    // EmployeeDAO dao = new EmployeeDAOImpl();
    // Employee e = new Employee();

    // e.setFirstName("Flash");
    // e.setLastName("Allen");
    // e.setUsername("flash123");
    // e.setPasswordHash(org.mindrot.jbcrypt.BCrypt.hashpw("password123", org.mindrot.jbcrypt.BCrypt.gensalt()));

    // Employee saved = dao.create(e);
    // System.out.println("Created ID: " + saved.getEmployeeId());

    // Employee byName = dao.findByUsername("flash123");
    // System.out.println("Found by username: " + byName.getEmployeeId());

    // Employee byId = dao.findById(saved.getEmployeeId());
    // System.out.println("Found by ID: " + byId.getEmployeeId());
    // }

    CustomerService service = new CustomerService(new CustomerDAOImpl());
    MainMenu menu = new MainMenu(scanner, service);

    menu.display();
    scanner.close();
    

    // try {
    //     Customer c = service.register("mike1", "Mike", "R", "secret123");
    //     System.out.println("Registered " + c.getUsername() + " with ID: " + c.getCustomerId());

    //     Customer loggedIn = service.login("mike1", "secret123");
    //     System.out.println("Login OK: welcome " + loggedIn.getUsername());

    //     service.login("mike1", "wrongpassword");
    // } catch (Exception e) {
    //     System.out.println("Error: " + e.getMessage());
    //     }
    // }
    }
    
}
