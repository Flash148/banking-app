package com.bank.util;

import com.bank.dao.EmployeeDAOImpl;
import com.bank.exception.ValidationException;
import com.bank.service.EmployeeService;

public class EmployeeSeeder {

    public static void main(String[] args) {
        EmployeeService service = new EmployeeService(new EmployeeDAOImpl());

        seed(service, "admin", "Bank", "Admin", "Admin123!");
        seed(service, "user", "Bank", "User", "User123!");
    }

    private static void seed(EmployeeService service, String username, String first, String last, String password) {
        try {
            service.createEmployee(username, first, last, password);
            System.out.println("Created employee: " + username);
        } catch (ValidationException e) {
            System.out.println("Skipped " + username + ": " + e.getMessage());
        }
    }
    
}
