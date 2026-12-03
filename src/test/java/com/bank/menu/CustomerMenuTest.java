package com.bank.menu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.Customer;
import com.bank.model.TransactionType;
import com.bank.service.AccountService;
import com.bank.service.CustomerService;
import com.bank.service.TransactionService;

@ExtendWith(MockitoExtension.class)
class CustomerMenuTest {

    @Mock
    private Customer customer;

    @Mock
    private AccountService accountService;

    @Mock
    private CustomerService customerService;

    @Mock
    private TransactionService transactionService;

    private CustomerMenu customerMenu;

    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        lenient().when(customer.getCustomerId()).thenReturn(42);
        output = new ByteArrayOutputStream();
    }

    // Simulates user input and captures console output.
    private String runMenu(String input) {
        PrintStream originalOut = System.out;

        try {
            System.setOut(new PrintStream(output));

            Scanner scanner = new Scanner(new StringReader(input));

            customerMenu = new CustomerMenu(
                scanner,
                customer,
                accountService,
                transactionService,
                customerService
            );

            customerMenu.start();

            scanner.close();

            return output.toString();

        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void logsOutSuccessfully() {
        String result = runMenu("0\n");

        assertTrue(result.contains("Successfully logged out."));

        verifyNoInteractions(accountService);
        verifyNoInteractions(transactionService);
    }

    @Test
    void invalidMenuChoiceDisplaysError() {
        String result = runMenu("9\n0\n");

        assertTrue(result.contains("Invalid option."));

        verifyNoInteractions(accountService);
        verifyNoInteractions(transactionService);
    }

    @Test
    void opensCheckingAccountSuccessfully() {
        Account account = mock(Account.class);

        when(accountService.openAccount(42, AccountType.CHECKING))
            .thenReturn(account);

        when(account.getAccountType()).thenReturn(AccountType.CHECKING);
        when(account.getAccountNum()).thenReturn(12345);

        String result = runMenu("1\n1\n0\n");

        verify(accountService).openAccount(42, AccountType.CHECKING);

        assertTrue(result.contains("Opened CHECKING. Your new account #12345"));
    }

    @Test
    void opensSavingsAccountSuccessfully() {
        Account account = mock(Account.class);

        when(accountService.openAccount(42, AccountType.SAVINGS))
            .thenReturn(account);

        when(account.getAccountType()).thenReturn(AccountType.SAVINGS);
        when(account.getAccountNum()).thenReturn(12346);

        String result = runMenu("1\n2\n0\n");

        verify(accountService).openAccount(42, AccountType.SAVINGS);

        assertTrue(result.contains("Opened SAVINGS. Your new account #12346"));
    }

    @Test
    void cancellingAccountCreationDoesNotCallService() {
        runMenu("1\n0\n0\n");

        verifyNoInteractions(accountService);
    }

    @Test
    void invalidAccountTypeDoesNotCallService() {
        String result = runMenu("1\n5\n0\n");

        assertTrue(result.contains("Invalid option"));

        verifyNoInteractions(accountService);
    }

    @Test
    void failedAccountCreationDisplaysError() {
        when(accountService.openAccount(42, AccountType.CHECKING))
            .thenReturn(null);

        String result = runMenu("1\n1\n0\n");

        verify(accountService).openAccount(42, AccountType.CHECKING);

        assertTrue(result.contains("Failed to open an account"));
    }

    @Test
    void viewingAccountsRetrievesCustomerAccounts() {
        when(accountService.getAccountsForCustomer(42))
            .thenReturn(List.of());

        String result = runMenu("2\n0\n");

        verify(accountService).getAccountsForCustomer(42);

        assertTrue(result.contains("You do not have any accounts."));
    }

    @Test
    void depositsSuccessfully() throws Exception {
        Account account = mock(Account.class);

        when(transactionService.deposit(
            42, 12345, new BigDecimal("50.00")
        )).thenReturn(account);

        when(account.getAccountNum()).thenReturn(12345);

        String result = runMenu(
            "3\n" +
            "12345\n" +
            "50.00\n" +
            "0\n"
        );

        verify(transactionService).deposit(
            42, 12345, new BigDecimal("50.00")
        );

        assertTrue(result.contains("Deposited $50.00"));
    }

    @Test
    void failedDepositDisplaysError() throws Exception {
        doThrow(new InvalidTransactionException("Insufficient permissions"))
            .when(transactionService)
            .deposit(42, 12345, new BigDecimal("50.00"));

        String result = runMenu(
            "3\n" +
            "12345\n" +
            "50.00\n" +
            "0\n"
        );

        verify(transactionService).deposit(
            42, 12345, new BigDecimal("50.00")
        );

        assertTrue(result.contains("Failed to deposit"));
        assertTrue(result.contains("Insufficient permissions"));
    }

    @Test
    void cancellingDepositDoesNotCallService() {
        runMenu("3\n\n0\n");

        verifyNoInteractions(transactionService);
    }

    @Test
    void withdrawsSuccessfully() throws Exception {
        Account account = mock(Account.class);

        when(transactionService.withdraw(
            42, 12345, new BigDecimal("25.00")
        )).thenReturn(account);

        when(account.getAccountNum()).thenReturn(12345);

        String result = runMenu(
            "4\n" +
            "12345\n" +
            "25.00\n" +
            "0\n"
        );

        verify(transactionService).withdraw(
            42, 12345, new BigDecimal("25.00")
        );

        assertTrue(result.contains("Withdrew $25.00"));
    }

    @Test
    void failedWithdrawalDisplaysError() throws Exception {
        doThrow(new InvalidTransactionException("Insufficient funds"))
            .when(transactionService)
            .withdraw(42, 12345, new BigDecimal("25.00"));

        String result = runMenu(
            "4\n" +
            "12345\n" +
            "25.00\n" +
            "0\n"
        );

        verify(transactionService).withdraw(
            42, 12345, new BigDecimal("25.00")
        );

        assertTrue(result.contains("Failed to withdraw"));
        assertTrue(result.contains("Insufficient funds"));
    }

    @Test
    void closesAccountAfterConfirmation() throws Exception {
        String result = runMenu(
            "5\n" +
            "12345\n" +
            "yes\n" +
            "0\n"
        );

        verify(accountService).closeAccount(42, 12345);

        assertTrue(result.contains("Account #12345 has been closed."));
    }

    @Test
    void cancellingAccountClosureDoesNotCallService() throws InvalidTransactionException{
        String result = runMenu(
            "5\n" +
            "12345\n" +
            "no\n" +
            "0\n"
        );

        verify(accountService, never()).closeAccount(42, 12345);

        assertTrue(result.contains("Account closure cancelled."));
    }

    @Test
    void failedAccountClosureDisplaysError() throws Exception {
        doThrow(new InvalidTransactionException("Account has a remaining balance"))
            .when(accountService).closeAccount(42, 12345);

        String result = runMenu(
            "5\n" +
            "12345\n" +
            "yes\n" +
            "0\n"
        );

        verify(accountService).closeAccount(42, 12345);

        assertTrue(result.contains("Failed to close account"));
        assertTrue(result.contains("Account has a remaining balance"));
    }

    @Test
    void transfersFundsSuccessfully() throws Exception {
        String result = runMenu(
            "6\n" +
            "12345\n" +
            "67890\n" +
            "100.00\n" +
            "0\n"
        );

        verify(transactionService).transfer(
            42, 12345, 67890, new BigDecimal("100.00")
        );

        assertTrue(result.contains("Transferred $100.00"));
    }

    @Test
    void failedTransferDisplaysError() throws Exception {
        doThrow(new InvalidTransactionException("Insufficient funds"))
            .when(transactionService)
            .transfer(42, 12345, 67890, new BigDecimal("100.00"));

        String result = runMenu(
            "6\n" +
            "12345\n" +
            "67890\n" +
            "100.00\n" +
            "0\n"
        );

        verify(transactionService).transfer(
            42, 12345, 67890, new BigDecimal("100.00")
        );

        assertTrue(result.contains("Failed to transfer funds"));
        assertTrue(result.contains("Insufficient funds"));
    }

    @Test
    void viewingAllTransactionHistoryCallsGetHistory() throws InvalidTransactionException{
        when(transactionService.getHistory(42, 12345))
            .thenReturn(List.of());

        runMenu(
            "7\n" +
            "12345\n" +
            "0\n" +
            "0\n"
        );

        verify(transactionService).getHistory(42, 12345);

        verify(transactionService, never())
            .getHistoryByType(anyInt(), anyInt(), any());
    }

    @Test
    void viewingFilteredTransactionHistoryCallsGetHistoryByType() throws InvalidTransactionException{
        TransactionType selectedType = TransactionType.values()[0];

        when(transactionService.getHistoryByType(42, 12345, selectedType))
            .thenReturn(List.of());

        runMenu(
            "7\n" +
            "12345\n" +
            "1\n" +
            "0\n"
        );

        verify(transactionService).getHistoryByType(
            42, 12345, selectedType
        );

        verify(transactionService, never()).getHistory(42, 12345);
    }

    @Test
    void invalidTransactionHistoryFilterDoesNotCallService() {
        String result = runMenu(
            "7\n" +
            "12345\n" +
            "abc\n" +
            "0\n"
        );

        assertTrue(result.contains("Invalid option."));

        verifyNoInteractions(transactionService);
    }

    @Test
    void outOfRangeTransactionHistoryFilterDoesNotCallService() {
        String result = runMenu(
            "7\n" +
            "12345\n" +
            "99\n" +
            "0\n"
        );

        assertTrue(result.contains("Invalid option."));

        verifyNoInteractions(transactionService);
    }
}
