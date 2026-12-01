package com.bank.menu;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.StringReader;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.exception.InvalidTransactionException;
import com.bank.model.AccountNote;
import com.bank.model.Employee;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;
import com.bank.service.AccountNoteService;
import com.bank.service.ActivityLogService;

@ExtendWith(MockitoExtension.class)
class EmployeeMenuTest {

    @Mock
    private Employee employee;

    @Mock
    private CustomerService customerService;

    @Mock
    private AccountService accountService;

    @Mock
    private TransactionService transactionService;

    @Mock
    private AccountNoteService accountNoteService;

    @Mock
    private ActivityLogService activityLogService;

    private EmployeeMenu employeeMenu;

    @BeforeEach
    void setUp() {
        lenient().when(employee.getEmployeeId()).thenReturn(7);
    }

    // Simulates employee keyboard input
    private void runMenu(String input) {

        Scanner scanner = new Scanner(new StringReader(input));

        employeeMenu = new EmployeeMenu(
            scanner,
            employee,
            customerService,
            accountService,
            transactionService,
            accountNoteService,
            activityLogService
        );

        employeeMenu.displayMenu();

        scanner.close();
    }

    // --------------------------------
    // Menu navigation tests
    // --------------------------------

    @Test
    void logoutSuccessfully() {

        assertDoesNotThrow(() -> runMenu("0\n"));

        verifyNoInteractions(
            customerService,
            accountService,
            transactionService,
            accountNoteService,
            activityLogService
        );
    }

    @Test
    void invalidMenuChoiceDoesNotCallServices() {

        runMenu("9\n0\n");

        verifyNoInteractions(
            customerService,
            accountService,
            transactionService,
            accountNoteService,
            activityLogService
        );
    }

    // --------------------------------
    // Freeze account tests
    // --------------------------------

    @Test
    void freezesAccountAndRecordsActivity() throws InvalidTransactionException {

        runMenu("4\n12345\nyes\n0\n");

        verify(accountService).freezeAccount(7, 12345);

        verify(activityLogService).recordActivity(
            eq(12345),
            eq(0),
            eq(7),
            eq("ACCOUNT_STATUS"),
            eq("Account Frozen"),
            eq("Employee froze account #12345"),
            eq(List.of("account-update", "employee-action"))
        );
    }

    @Test
    void cancellingFreezeDoesNotFreezeAccount() {

        runMenu("4\n12345\nno\n0\n");

        verifyNoInteractions(accountService);
        verifyNoInteractions(activityLogService);
    }

    @Test
    void failedFreezeDoesNotRecordSuccessfulActivity() throws Exception {

        doThrow(new InvalidTransactionException("Account not found"))
            .when(accountService).freezeAccount(7, 12345);

        runMenu("4\n12345\nyes\n0\n");

        verify(accountService).freezeAccount(7, 12345);

        verifyNoInteractions(activityLogService);
    }

    // --------------------------------
    // Unfreeze account tests
    // --------------------------------

    @Test
    void unfreezesAccountAndRecordsActivity() throws InvalidTransactionException{

        runMenu("5\n12345\nyes\n0\n");

        verify(accountService).unfreezeAccount(7, 12345);

        verify(activityLogService).recordActivity(
            eq(12345),
            eq(0),
            eq(7),
            eq("ACCOUNT_STATUS"),
            eq("Account Unfrozen"),
            eq("Employee unfroze account #12345"),
            eq(List.of("account-update", "employee-action"))
        );
    }

    @Test
    void cancellingUnfreezeDoesNotUnfreezeAccount() {

        runMenu("5\n12345\nno\n0\n");

        verifyNoInteractions(accountService);
        verifyNoInteractions(activityLogService);
    }

    @Test
    void failedUnfreezeDoesNotRecordSuccessfulActivity() throws Exception {

        doThrow(new InvalidTransactionException("Account is not frozen"))
            .when(accountService).unfreezeAccount(7, 12345);

        runMenu("5\n12345\nyes\n0\n");

        verify(accountService).unfreezeAccount(7, 12345);

        verifyNoInteractions(activityLogService);
    }

    // --------------------------------
    // Wire transfer tests
    // --------------------------------

    @Test
    void performsWireTransferAndRecordsActivity() throws Exception {

        runMenu(
            "6\n" +
            "10001\n" +
            "10002\n" +
            "50.00\n" +
            "Customer requested transfer\n" +
            "y\n" +
            "0\n"
        );

        verify(transactionService).wireTransfer(
            7,
            10001,
            10002,
            new BigDecimal("50.00")
        );

        verify(activityLogService).recordActivity(
            eq(10001),
            eq(0),
            eq(7),
            eq("WIRE_TRANSFER"),
            eq("Wire transfer"),
            eq("Customer requested transfer"),
            eq(List.of("wire-transfer", "employee-action"))
        );
    }

    @Test
    void cancellingWireTransferDoesNotCallService() {

        runMenu(
            "6\n" +
            "10001\n" +
            "10002\n" +
            "50.00\n" +
            "Customer requested transfer\n" +
            "n\n" +
            "0\n"
        );

        verifyNoInteractions(transactionService);
        verifyNoInteractions(activityLogService);
    }

    @Test
    void wireTransferWithoutReasonIsCancelled() {

        runMenu(
            "6\n" +
            "10001\n" +
            "10002\n" +
            "50.00\n" +
            "\n" +
            "0\n"
        );

        verifyNoInteractions(transactionService);
        verifyNoInteractions(activityLogService);
    }

    @Test
    void failedWireTransferDoesNotRecordSuccessfulActivity()
            throws Exception {

        doThrow(new InvalidTransactionException("Insufficient funds"))
            .when(transactionService)
            .wireTransfer(
                7,
                10001,
                10002,
                new BigDecimal("50.00")
            );

        runMenu(
            "6\n" +
            "10001\n" +
            "10002\n" +
            "50.00\n" +
            "Customer requested transfer\n" +
            "y\n" +
            "0\n"
        );

        verify(transactionService).wireTransfer(
            7,
            10001,
            10002,
            new BigDecimal("50.00")
        );

        verifyNoInteractions(activityLogService);
    }

    // --------------------------------
    // Account note tests
    // --------------------------------

    @Test
    void createsAccountNoteAndRecordsActivity() {

        runMenu(
            "7\n" +
            "1\n" +
            "12345\n" +
            "0\n" +
            "Customer Follow-up\n" +
            "Customer requested a callback\n" +
            "account-update\n" +
            "0\n" +
            "0\n"
        );

        ArgumentCaptor<AccountNote> noteCaptor =
            ArgumentCaptor.forClass(AccountNote.class);

        verify(accountNoteService).createNote(noteCaptor.capture());

        AccountNote savedNote = noteCaptor.getValue();

        assertEquals(12345, savedNote.getAccountNum());
        assertEquals(0, savedNote.getTransactionID());
        assertEquals(7, savedNote.getEmployeeID());
        assertEquals("Customer Follow-up", savedNote.getTitle());

        assertEquals(
            "Customer requested a callback",
            savedNote.getDescription()
        );

        assertEquals(
            List.of("account-update"),
            savedNote.getTags()
        );

        verify(activityLogService).recordActivity(
            eq(12345),
            eq(0),
            eq(7),
            eq("NOTE_CREATION"),
            eq("Note Creation"),
            eq("Employee created a note for account #12345"),
            eq(List.of("account-update"))
        );
    }

    @Test
    void viewingAccountNotesRetrievesNotesForAccount() {

        when(accountNoteService.getNotesByAccount(12345))
            .thenReturn(List.of());

        runMenu("7\n2\n12345\n0\n0\n");

        verify(accountNoteService).getNotesByAccount(12345);
    }

    // --------------------------------
    // Activity log tests
    // --------------------------------

    @Test
    void viewingActivityLogsRetrievesLogsForAccount() {

        when(activityLogService.getActivitiesByAccount(12345))
            .thenReturn(List.of());

        runMenu("8\n12345\n0\n");

        verify(activityLogService).getActivitiesByAccount(12345);
    }
}