package com.bank.service;
import com.bank.dao.AccountDAO;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.model.AccountStatus;
import com.bank.model.AccountType;
import java.math.BigDecimal;
import java.util.List;

public class AccountService {
    private final AccountDAO accountDAO;

    public AccountService(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    public Account openAccount(int customerId, AccountType type) {
        Account account = new Account(0, customerId, type, AccountStatus.ACTIVE, BigDecimal.ZERO, null);
        return accountDAO.create(account);
    }

    public List<Account> getAccountsForCustomer(int customerId) {
        return accountDAO.findByCustomerId(customerId);
    }

    public void closeAccount(int customerId, int accountNum) throws InvalidTransactionException {
        Account account = accountDAO.findById(accountNum);
        if (account == null || account.getCustomerId() != customerId) {
            throw new InvalidTransactionException("Invalid account or unauthorized access.");
        } else if (account.getStatus() == AccountStatus.CLOSED) {
            throw new InvalidTransactionException("This account is already closed");
        } else if (account.getStatus() == AccountStatus.FROZEN) {
            throw new InvalidTransactionException("This account is frozen. Please contact bank for assistance");
        } else if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new InvalidTransactionException("Account still has a balance of $" + account.getBalance() + ". Withdraw or transfer funds before closing.");
        }
        accountDAO.changeStatus(accountNum, AccountStatus.CLOSED);
    }



    public void freezeAccount(int employeeId, int accountNum) throws InvalidTransactionException {
        Account account = accountDAO.findById(accountNum);

        if (account == null) {
            throw new InvalidTransactionException("Invalid account or unauthorized access.");
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransactionException("Account is not active and cannot be frozen. Account # " + accountNum + " is currently " + account.getStatus());
        }

        accountDAO.changeStatus(accountNum, AccountStatus.FROZEN);
    }

    

    public void unfreezeAccount(int employeeId, int accountNum) throws InvalidTransactionException {
        Account account = accountDAO.findById(accountNum);

        if (account == null) {
            throw new InvalidTransactionException("This account does not exist or unauthorized access.");
        }

        if (account.getStatus() != AccountStatus.FROZEN) {
            throw new InvalidTransactionException("Account is not frozen and cannot be unfrozen. Account # " + accountNum + " is currently " + account.getStatus());
        }

        accountDAO.changeStatus(accountNum, AccountStatus.ACTIVE);
    }
    
}
