package com.bank.service;
import com.bank.dao.AccountDAO;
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
    
}
