package com.bank.service;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;

import com.bank.dao.CustomerDAO;
import com.bank.exception.InvalidCredentialException;
import com.bank.exception.IsDuplicateException;
import com.bank.exception.ValidationException;
import com.bank.model.Customer;


public class CustomerService {
    private final CustomerDAO customerDAO;

    public CustomerService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    //register method
    public Customer register(String username, String firstName, String lastName, String password) throws ValidationException, IsDuplicateException {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username cannot be blank");
        } else if (firstName == null || firstName.isBlank()) {
            throw new ValidationException("First name cannot be blank");
        } else if (lastName == null || lastName.isBlank()) {
            throw new ValidationException("Last name cannot be blank");
        } else if (password == null || password.isBlank()) {
            throw new ValidationException("Password cannot be blank");
        }

        if (customerDAO.findByUsername(username) != null) {
            throw new IsDuplicateException("Username already exists. Please choose a different username.");
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        Customer customer = new Customer(firstName, lastName, hashedPassword, username);

        return customerDAO.create(customer);
    }


    //login method
    public Customer login(String username, String password) throws ValidationException {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username cannot be blank");
        } else if (password == null || password.isBlank()) {
            throw new ValidationException("Password cannot be blank");
        }

        Customer customer = customerDAO.findByUsername(username);
        if (customer == null || !BCrypt.checkpw(password, customer.getPasswordHash())) {
            throw new InvalidCredentialException("Invalid username or password");
        }
        
        return customer;
    }

    public List<Customer> searchByName(String name) throws ValidationException {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name cannot be blank. Please enter a name to search for");
        }
        return customerDAO.searchByName(name.trim());
    }
    


    public Customer findByUsername(String username) throws ValidationException {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Please enter a username.");
        }
        return customerDAO.findByUsername(username);
    }


    public Customer updateProfile(Customer customer, String firstName, String lastName) throws ValidationException {
        if (firstName == null || firstName.isBlank()) {
            throw new ValidationException("First name cannot be blank");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new ValidationException("Last name cannot be blank");
        }
        
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customerDAO.update(customer);
        return customer;
    } 
    
}
