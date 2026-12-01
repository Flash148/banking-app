package com.bank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.model.AccountStatus;
import com.bank.model.AccountType;


@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock 
    private AccountDAO accountDAO;

    private AccountService service;

    private static final int CUSTOMER_ID = 10;
    private static final int EMPLOYEE_ID = 7;

    @BeforeEach 
    void setUp() {
        service = new AccountService(accountDAO);
    }

    private Account account(int accountNum, int customerId, AccountStatus status, String balance) {
        return new Account(accountNum, customerId, AccountType.CHECKING, status,
                new BigDecimal(balance), LocalDateTime.now());
    }
    

    // ----- Close Account Tests -----
    @Test 
    void closeAccount_emptyAccount_setsStatusClosed() throws Exception {
        when(accountDAO.findById(1)).thenReturn(account(1, CUSTOMER_ID, AccountStatus.ACTIVE, "0.00"));
        service.closeAccount(CUSTOMER_ID, 1);
        verify(accountDAO).changeStatus(1, AccountStatus.CLOSED);
    }

    @Test 
    void closeAccount_withBalance_throwsAndStaysOpen() {
        when(accountDAO.findById(1)).thenReturn(account(1, CUSTOMER_ID, AccountStatus.ACTIVE, "100.00"));
        assertThrows(InvalidTransactionException.class, () -> service.closeAccount(CUSTOMER_ID, 1));
        verify(accountDAO, never()).changeStatus(anyInt(), any());
    }


    @Test 
    void closeAccount_otherCustomersAccount_throws() {
        when(accountDAO.findById(1)).thenReturn(account(1, 20, AccountStatus.ACTIVE, "0.00"));
        assertThrows(InvalidTransactionException.class, () -> service.closeAccount(CUSTOMER_ID, 1));
        verify(accountDAO, never()).changeStatus(anyInt(), any());
    }


    // ----- Freeze / Unfreeze Account Tests -----
    @Test 
    void freezeAccount_activeAccount_setsStatusFrozen() throws Exception {
        when(accountDAO.findById(1)).thenReturn(account(1, CUSTOMER_ID, AccountStatus.ACTIVE, "0.00"));
        service.freezeAccount(EMPLOYEE_ID, 1);
        verify(accountDAO).changeStatus(1, AccountStatus.FROZEN);
    }

    @Test 
    void unfreezeAccount_frozenAccount_setsStatusActive() throws Exception {
        when(accountDAO.findById(1)).thenReturn(account(1, CUSTOMER_ID, AccountStatus.FROZEN, "0.00"));
        service.unfreezeAccount(EMPLOYEE_ID, 1);
        verify(accountDAO).changeStatus(1, AccountStatus.ACTIVE);
    }

    @Test
    void freezeAccount_missingAccount_throws() {
        when(accountDAO.findById(99)).thenReturn(null);

        assertThrows(InvalidTransactionException.class, () -> service.freezeAccount(EMPLOYEE_ID, 99));
    };
    
}
