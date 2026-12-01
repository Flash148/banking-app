package com.bank.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

import com.bank.dao.EmployeeDAO;
import com.bank.exception.InvalidCredentialException;
import com.bank.exception.IsDuplicateException;
import com.bank.model.Employee;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock private EmployeeDAO employeeDAO;

    private EmployeeService employeeService;

    @BeforeEach 
    void set() {
        employeeService = new EmployeeService(employeeDAO);
    }

    private Employee employee(String username, String password) {
        Employee e = new Employee();
        e.setUsername(username);
        e.setFirstName("Bank");
        e.setLastName("Admin");
        e.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        return e;
    }


    // ----- Employee Login Tests ------
    @Test 
    void login_validEmployee_returnsEmployee() throws Exception {
        when(employeeDAO.findByUsername("admin")).thenReturn(employee("admin", "password"));
        Employee result = employeeService.login("admin", "password");
        assertNotNull(result);
        assertEquals("admin", result.getUsername());
    }

    @Test 
    void login_customerUsername_throwsInvalidCredentialException() throws Exception {
        when(employeeDAO.findByUsername("Flash2")).thenReturn(null);
        assertThrows(InvalidCredentialException.class, () -> employeeService.login("Flash2", "password"));
    }

    @Test
    void login_invalidPassword_throwsInvalidCredentialException() throws Exception {
        when(employeeDAO.findByUsername("admin")).thenReturn(employee("admin", "password"));
        assertThrows(InvalidCredentialException.class, () -> employeeService.login("admin", "wrongpassword"));
    }

    @Test
    void createEmployee_duplicateUsername_throwsIsDuplicateException() {
        when(employeeDAO.findByUsername("admin")).thenReturn(employee("admin", "password"));
        assertThrows(IsDuplicateException.class,
                () -> employeeService.createEmployee("admin", "Bank", "Admin", "password"));
        verify(employeeDAO, never()).create(any());
    }


    @Test
    void createEmployee_valid_hashesPasswordAndSaves() throws Exception {
        when(employeeDAO.findByUsername("newadmin")).thenReturn(null);
        when(employeeDAO.create(any(Employee.class))).thenAnswer(call -> call.getArgument(0));

        Employee saved = employeeService.createEmployee("newadmin", "New", "Admin", "password");

        assertNotEquals("password", saved.getPasswordHash());            // not stored in plain text
        assertTrue(BCrypt.checkpw("password", saved.getPasswordHash()));  // but it's the right hash
        verify(employeeDAO).create(any(Employee.class));                  // saved exactly once
    }
}
