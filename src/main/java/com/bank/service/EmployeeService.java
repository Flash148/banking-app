package com.bank.service;

import org.mindrot.jbcrypt.BCrypt;

import com.bank.dao.EmployeeDAO;
import com.bank.exception.IsDuplicateException;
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

    public Employee createEmployee(String username, String firstName, String lastName, String password) throws ValidationException {
        if (username == null || username.isEmpty() || password == null || password.isEmpty() || firstName == null || firstName.isEmpty() || lastName == null || lastName.isEmpty()) {
            throw new ValidationException("Username, password, first name, and last name are required.");
        }
        if (employeeDAO.findByUsername(username) != null) {
            throw new IsDuplicateException("Username already exists.");
        }

        Employee employee = new Employee();
        employee.setUsername(username);
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        return employeeDAO.create(employee);
    }
}
