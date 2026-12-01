package com.bank.menu;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.exception.ValidationException;
import com.bank.model.Customer;
import com.bank.model.Employee;
import com.bank.service.AccountService;
import com.bank.service.ActivityLogService;
import com.bank.service.AccountNoteService;
import com.bank.service.CustomerService;
import com.bank.service.EmployeeService;
import com.bank.service.TransactionService;

@ExtendWith(MockitoExtension.class)
class MainMenuTest {

    @Mock
    private CustomerService customerService;

    @Mock
    private AccountService accountService;

    @Mock
    private TransactionService transactionService;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private AccountNoteService accountNoteService;

    @Mock
    private ActivityLogService activityLogService;

    private MainMenu mainMenu;

    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
    }

    // Creates the menu with simulated user input.
    // Also captures console output so tests can inspect messages.
    private String runMenu(String input) {
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            Scanner scanner = new Scanner(new StringReader(input));

            mainMenu = new MainMenu(
                scanner,
                customerService,
                accountService,
                transactionService,
                employeeService,
                accountNoteService,
                activityLogService
            );

            mainMenu.display();

            scanner.close();

            return output.toString();

        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void exitsMenuSuccessfully() {
        String result = runMenu("0\n");

        assertTrue(result.contains("Exiting"));

        verifyNoInteractions(customerService);
        verifyNoInteractions(employeeService);
    }

    @Test
    void invalidMenuChoiceDisplaysError() {
        String result = runMenu("9\n0\n");

        assertTrue(result.contains("Invalid option"));

        verifyNoInteractions(customerService);
        verifyNoInteractions(employeeService);
    }

    @Test
    void registersCustomerSuccessfully() throws Exception {
        Customer customer = mock(Customer.class);

        when(customerService.register(
            "jdoe",
            "John",
            "Doe",
            "password123"
        )).thenReturn(customer);

        when(customer.getFirstName()).thenReturn("John");

        String result = runMenu(
            "1\n" +
            "jdoe\n" +
            "John\n" +
            "Doe\n" +
            "password123\n" +
            "0\n"
        );

        verify(customerService).register(
            "jdoe",
            "John",
            "Doe",
            "password123"
        );

        assertTrue(result.contains("Registration successful"));
        assertTrue(result.contains("John"));
    }

    @Test
    void registrationFailureDisplaysError() throws Exception {
        when(customerService.register(
            "jdoe",
            "John",
            "Doe",
            "password123"
        )).thenThrow(new RuntimeException("Username already exists"));

        String result = runMenu(
            "1\n" +
            "jdoe\n" +
            "John\n" +
            "Doe\n" +
            "password123\n" +
            "0\n"
        );

        verify(customerService).register(
            "jdoe",
            "John",
            "Doe",
            "password123"
        );

        assertTrue(result.contains("Registration failed"));
        assertTrue(result.contains("Username already exists"));
    }

    @Test
    void failedCustomerLoginDisplaysError() throws Exception {
        doThrow(new ValidationException("Invalid credentials"))
            .when(customerService).login("jdoe", "wrongpassword");

        String result = runMenu(
            "2\n" +
            "jdoe\n" +
            "wrongpassword\n" +
            "0\n"
        );

        verify(customerService).login("jdoe", "wrongpassword");

        assertTrue(result.contains("Login failed"));
        assertTrue(result.contains("Invalid credentials"));

        verifyNoInteractions(accountService);
        verifyNoInteractions(transactionService);
    }

    @Test
    void failedEmployeeLoginDisplaysError() throws Exception {
        doThrow(new ValidationException("Invalid employee credentials"))
            .when(employeeService).login("employee1", "wrongpassword");

        String result = runMenu(
            "3\n" +
            "employee1\n" +
            "wrongpassword\n" +
            "0\n"
        );

        verify(employeeService).login("employee1", "wrongpassword");

        assertTrue(result.contains("Login failed"));
        assertTrue(result.contains("Invalid employee credentials"));

        verifyNoInteractions(accountService);
        verifyNoInteractions(transactionService);
        verifyNoInteractions(accountNoteService);
        verifyNoInteractions(activityLogService);
    }

    @Test
    void successfulEmployeeLoginOpensEmployeeMenu() throws Exception {
        Employee employee = mock(Employee.class);

        when(employeeService.login("employee1", "password123"))
            .thenReturn(employee);

        when(employee.getFirstName()).thenReturn("Alex");

        String result = runMenu(
            "3\n" +
            "employee1\n" +
            "password123\n" +
            "0\n" +  // Log out of EmployeeMenu
            "0\n"    // Exit MainMenu
        );

        verify(employeeService).login("employee1", "password123");

        assertTrue(result.contains("Welcome, Alex."));
        assertTrue(result.contains("Exiting"));
    }
}