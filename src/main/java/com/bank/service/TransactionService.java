package com.bank.service;

import java.math.BigDecimal;
import java.util.List;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidTransactionException;
import com.bank.exception.TransactionOnClosedException;
import com.bank.model.Account;
import com.bank.model.AccountStatus;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;

public class TransactionService {
    private final TransactionDAO transactionDAO;
    private final AccountDAO accountDAO;

    public TransactionService(AccountDAO accountDAO, TransactionDAO transactionDAO) {
        this.transactionDAO = transactionDAO;
        this.accountDAO = accountDAO;
    }


    // Deposit funds into an account
    public Account deposit(int customerId, int accountNum, BigDecimal amount) throws InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Invalid deposit amount. Amount must be greater than zero");
        }
        Account account = accountDAO.findById(accountNum);
        if (account == null || account.getCustomerId() != customerId) {
            throw new InvalidTransactionException("Account not found for account number: " + accountNum);
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new TransactionOnClosedException("This account is " + account.getStatus() + ". Please contact the bank for assistance.");
        }

        BigDecimal newBalance = account.getBalance().add(amount);
        
        transactionDAO.updateBalanceAndRecord(
            new Transaction(0, TransactionType.DEPOSIT, amount, null, null, accountNum, newBalance));
        
        account.setBalance(newBalance);
        return account;
    }


    // Withdraw funds from an account
    public Account withdraw(int customerId, int accountNum, BigDecimal amount) throws InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Invalid withdrawal amount. Amount must be greater than zero");
        }
        Account account = accountDAO.findById(accountNum);
        if (account == null || account.getCustomerId() != customerId) {
            throw new InvalidTransactionException("Account not found for account number: " + accountNum);
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new TransactionOnClosedException("This account is " + account.getStatus() + ". Please contact the bank for assistance.");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("Insufficient funds for withdrawal. Your balance is " + account.getBalance());
        }
        
        transactionDAO.updateBalanceAndRecord(
            new Transaction(0, TransactionType.WITHDRAWAL, amount, null, null, accountNum, newBalance));
        
        account.setBalance(newBalance);
        return account;
    }

    
    // Transfer funds between accounts
    public void transfer(int customerId, int fromAccountNum, int toAccountNum, BigDecimal amount) throws InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Invalid transfer amount. Amount must be greater than zero");
        }
        if (fromAccountNum == toAccountNum) {
            throw new InvalidTransactionException("Cannot transfer to the same account");
        }

        Account fromAcc = accountDAO.findById(fromAccountNum);
        if (fromAcc == null || fromAcc.getCustomerId() != customerId) {
            throw new InvalidTransactionException("Account not found for account number: " + fromAccountNum);
        }
        if (fromAcc.getStatus() != AccountStatus.ACTIVE) {
            throw new TransactionOnClosedException("This account is " + fromAcc.getStatus() + ". Please contact the bank for assistance.");
        }
        if (fromAcc.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Your balance is " + fromAcc.getBalance());
        }


        Account toAcc = accountDAO.findById(toAccountNum);
        if (toAcc == null || toAcc.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransactionException("Account not found or inactive for account number: " + toAccountNum);
        }

        transactionDAO.transfer(fromAccountNum, toAccountNum, amount, null);
    }


    // Get transaction history for a specific account
    public List<Transaction> getHistory(int customerId, int accountNum) throws InvalidTransactionException {
        Account account = accountDAO.findById(accountNum);
        if (account == null || account.getCustomerId() != customerId) {
            throw new InvalidTransactionException("Account not found for account number: " + accountNum);
        }
        return transactionDAO.findByAccountNum(accountNum);
    }
    
    public List<Transaction> getHistoryByType(int customerId, int accountNum, TransactionType type) throws InvalidTransactionException {
        Account account = accountDAO.findById(accountNum);
        if (account == null || account.getCustomerId() != customerId) {
            throw new InvalidTransactionException("Account not found for account number: " + accountNum);
        }
        return transactionDAO.findByAccountNumAndType(accountNum, type);
    }

    public List<Transaction> getAccountHistory( int accountNum) throws InvalidTransactionException {
        if (accountDAO.findById(accountNum) == null) {
            throw new InvalidTransactionException("Account not found for account number: " + accountNum);
        }
        return transactionDAO.findByAccountNum(accountNum);
    }


    // Wire transfer initiated by an employee
    public void wireTransfer(int employeeId, int fromAccountNum, int toAccountNum, BigDecimal amount) throws InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Invalid transfer amount. Amount must be greater than zero");
        }

        if (fromAccountNum == toAccountNum) {
            throw new InvalidTransactionException("Cannot wire to the same account");
        }

        Account from = accountDAO.findById(fromAccountNum);
        if (from == null) {
            throw new InvalidTransactionException("Account not found for account number: " + fromAccountNum);
        }

        if (from.getStatus() != AccountStatus.ACTIVE) {
            throw new TransactionOnClosedException("Account #" + fromAccountNum + " is " + from.getStatus() + " and cannot send a wire.");
        }
        
        if (from.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in account #" + fromAccountNum);
        }

        Account to = accountDAO.findById(toAccountNum);
        if (to == null || to.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransactionException("Account #" + toAccountNum + " cannot receive a wire.");
        }

        transactionDAO.transfer(fromAccountNum, toAccountNum, amount, employeeId);

        //Step 2 (after mongo merge): save the required note and an activity log
    }
}
