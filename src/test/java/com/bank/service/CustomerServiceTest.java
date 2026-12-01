package com.bank.service;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mindrot.jbcrypt.BCrypt;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.dao.CustomerDAO;
import com.bank.exception.InvalidCredentialException;
import com.bank.exception.IsDuplicateException;
import com.bank.exception.ValidationException;
import com.bank.model.Customer;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {
    @Mock
    private CustomerDAO customerDAO;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService(customerDAO);
    }

    // ------- Register ------

    @Test
    void register_blankUsername_throwsValidationException() {
        assertThrows(ValidationException.class, () -> {
            service.register("", "Mike", "R", "secret123!");
        });
        
        verify(customerDAO, never()).create(any());
    }

    @Test
    void register_duplicateUsername_throwsIsDuplicateException() {
        Customer existingCustomer = new Customer(1, "Mike", "r", "hash", "mike1", LocalDateTime.now());
        when(customerDAO.findByUsername("mike1")).thenReturn(existingCustomer);

        assertThrows(IsDuplicateException.class, () -> {
            service.register("mike1", "Mike", "R", "secret123!");
        });

        verify(customerDAO, never()).create(any());

    }

    @Test
    void register_validInput_hashesPasswordAndSaves() throws Exception {
        when(customerDAO.findByUsername("newuser")).thenReturn(null);
        when(customerDAO.create(any(Customer.class))).thenAnswer(call -> call.getArgument(0));

        Customer saved = service.register("newuser", "New", "User", "secret123!");
        assertNotEquals("secret123!", saved.getPasswordHash());
        assertTrue(BCrypt.checkpw("secret123!", saved.getPasswordHash()));
    }


    // ------- Login ------
    @Test
    void login_unknownUsername_throwsInvalidCredentialException() {
        when(customerDAO.findByUsername("unknown")).thenReturn(null);

        assertThrows(InvalidCredentialException.class, () -> {
            service.login("unknown", "password");
        });
    }


    @Test
    void login_wrongPassword_throwsInvalidCredentialException() {
        String hashed = BCrypt.hashpw("correctpassword", BCrypt.gensalt());
        Customer customer = new Customer(1, "Mike", "R", hashed, "mike1", LocalDateTime.now());
        when(customerDAO.findByUsername("mike1")).thenReturn(customer);

        assertThrows(InvalidCredentialException.class, () -> {
            service.login("mike1", "wrongpass");
        });
    }

    @Test
    void login_correctPassword_returnsCustomer() throws Exception {
        String hashed = BCrypt.hashpw("correctpassword", BCrypt.gensalt());
        Customer customer = new Customer(1, "Mike", "R", hashed, "mike1", LocalDateTime.now());
        when(customerDAO.findByUsername("mike1")).thenReturn(customer);
        Customer result = service.login("mike1", "correctpassword");
        assertEquals("mike1", result.getUsername());
    }

    // ----- Update Profile ------
    @Test 
    void updateProfile_blankFirstName_throwsAndDoesNotSave() {
        Customer customer = new Customer(1, "Mike", "R", "hash", "mike1", LocalDateTime.now());
        assertThrows(ValidationException.class, () -> service.updateProfile(customer, " " , "Reed"));
        verify(customerDAO, never()).update(any());
        assertEquals("Mike", customer.getFirstName());
    }

    @Test
    void updateProfile_valid_updateNamesAndSaves() throws Exception {
        Customer customer = new Customer(1, "Mike", "R", "hash", "mike1", LocalDateTime.now());
        Customer result = service.updateProfile(customer, "Michael", "Willis");
        assertEquals("Michael", result.getFirstName());
        assertEquals("Willis", result.getLastName());
        verify(customerDAO).update(result);
        
    }
    
}
