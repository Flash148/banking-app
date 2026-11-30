package com.bank.service;

import org.mindrot.jbcrypt.BCrypt;

import com.bank.dao.EmployeeDAO;
import com.bank.model.Employee;
import com.bank.exception.InvalidCredentialException;
import com.bank.exception.ValidationException;


public class EmployeeService {
    private final EmployeeDAO employeeDAO;

    
    public EmployeeService(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public Employee login(String username, String password) throws ValidationException, InvalidCredentialException {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            throw new ValidationException("Username and password are required.");
        }

        Employee employee = employeeDAO.findByUsername(username);
        if (employee == null || !BCrypt.checkpw(password, employee.getPasswordHash())) {
            throw new InvalidCredentialException("invalid username or password.");
        }
        return employee;
    }
}
