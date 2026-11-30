package com.bank.dao;

import java.math.BigDecimal;
import java.util.List;

import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.util.ConnectionUtil;


public class TransactionDAOImpl implements TransactionDAO {
    @Override 
    public Transaction create(Transaction transaction) {
        String query = "INSERT INTO transactions (account_num, transaction_type, amount, resulting_balance, initiated_by_employee_id) VALUES (?, ?, ?, ?, ?) RETURNING transaction_id";

        try (java.sql.Connection conn = ConnectionUtil.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, transaction.getAccountNum());
                stmt.setString(2, transaction.getTransactionType().name());
                stmt.setBigDecimal(3, transaction.getAmount());
                stmt.setBigDecimal(4, transaction.getResultingBalance());
                stmt.setObject(5, transaction.getInitiatedByEmployeeId());
                
                try (java.sql.ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        transaction.setTransactionId(rs.getInt("transaction_id"));
                    }
                }
             } catch (java.sql.SQLException e) {
                throw new RuntimeException("Error creating transaction", e);
             }
        return transaction;
    }

    @Override 
    public List<Transaction> findByAccountNum(int accountNum) {
        return null;
    }

    @Override 
    public List<Transaction> findByAccountNumAndType(int accountNum, TransactionType type) {
        return null;
    }

    @Override 
    public void transfer(int fromAccountNum, int toAccountNum, BigDecimal amount, Integer initiatedByEmployeeId) {
        // Implementation for transferring funds between accounts
    }
    
}
