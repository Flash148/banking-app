package com.bank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.model.AccountStatus;
import com.bank.model.AccountType;


@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock 
    private AccountDAO accountDAO;
    @Mock
    private TransactionDAO transactionDAO;

    private TransactionService service;

    private static final int CUSTOMER_ID = 10;

    @BeforeEach
    void setUp() {
        service = new TransactionService(accountDAO, transactionDAO);
    }

    private Account account(int accountNum, int customerId, AccountStatus status, String balance) {
        return new Account(accountNum, customerId, AccountType.CHECKING, status, new BigDecimal(balance), LocalDateTime.now());
    }


    // ----- Withdraw ------
    @Test
    void withdraw_moreThanBalance_throwsInsufficientFundsException() {
        when(accountDAO.findById(1)).thenReturn(account(1, CUSTOMER_ID, AccountStatus.ACTIVE, "50.00"));

        assertThrows(InsufficientFundsException.class,
                () -> service.withdraw(CUSTOMER_ID, 1, new BigDecimal("100.00")));

        verify(accountDAO, never()).changeBalance(anyInt(), any());
        verify(transactionDAO, never()).create(any());
    }


    // ----- Deposit -----
    @Test
    void deposit_zeroAmount_throwsInvalidTransactionException() {
        assertThrows(InvalidTransactionException.class,
                () -> service.deposit(CUSTOMER_ID, 1, BigDecimal.ZERO));

        verify(accountDAO, never()).changeBalance(anyInt(), any());
    }


    @Test
    void deposit_frozenAccount_throwsTransactionOnClosedException() {
        when(accountDAO.findById(1)).thenReturn(account(1, CUSTOMER_ID, AccountStatus.FROZEN, "50.00"));

        assertThrows(InvalidTransactionException.class, () -> service.deposit(CUSTOMER_ID, 1, new BigDecimal("50.00")));

        verify(accountDAO, never()).changeBalance(anyInt(), any());
    }

    @Test
    void deposit_otherCustoemrsAccount_throwsInvalidTransactionException() {
        Account account = account(1, 20, AccountStatus.ACTIVE, "50.00");
        when(accountDAO.findById(1)).thenReturn(account);

        assertThrows(InvalidTransactionException.class, () -> service.deposit(CUSTOMER_ID, 1, new BigDecimal("50.00")));

        verify(accountDAO, never()).changeBalance(anyInt(), any());
        verify(transactionDAO, never()).create(any());
    }

    @Test
    void deposit_valid_updatesBalanceAndRecords() throws Exception {
        when(accountDAO.findById(1)).thenReturn(account(1, CUSTOMER_ID, AccountStatus.ACTIVE, "50.00"));

        Account result = service.deposit(CUSTOMER_ID, 1, new BigDecimal("50.00"));

        assertEquals(new BigDecimal("100.00"), result.getBalance());
        verify(transactionDAO).updateBalanceAndRecord(any());
    }

    
    // ---- Transfer ----

    @Test
    void transfer_sameAccount_throwsInvalidTransactionException() {
        // No stubbing: the same-account check fails before the DAO is used
        assertThrows(InvalidTransactionException.class,
                () -> service.transfer(CUSTOMER_ID, 1, 1, new BigDecimal("50.00")));

        verify(transactionDAO, never()).transfer(anyInt(), anyInt(), any(), any());
    }

    @Test
    void transfer_valid_callsTransferWithNoEmployee() throws Exception {
        Account fromAccount = account(1, CUSTOMER_ID, AccountStatus.ACTIVE, "100.00");
        Account toAccount = account(2, CUSTOMER_ID, AccountStatus.ACTIVE, "50.00");
        when(accountDAO.findById(1)).thenReturn(fromAccount);
        when(accountDAO.findById(2)).thenReturn(toAccount);

        service.transfer(CUSTOMER_ID, 1, 2, new BigDecimal("50.00"));

        verify(transactionDAO).transfer(1, 2, new BigDecimal("50.00"), null);
    }

    @Test
    void wireTransfer_valid_recordsEmployeeId() throws Exception {
        when(accountDAO.findById(1)).thenReturn(account(1, CUSTOMER_ID, AccountStatus.ACTIVE, "500.00"));
        when(accountDAO.findById(2)).thenReturn(account(2, 50, AccountStatus.ACTIVE, "0.00"));

        service.wireTransfer(7, 1, 2, new BigDecimal("200.00"));   // employee #7

        verify(transactionDAO).transfer(1, 2, new BigDecimal("200.00"), 7);
    }
}
