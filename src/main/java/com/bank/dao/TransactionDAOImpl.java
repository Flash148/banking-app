package com.bank.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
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
        String query = "SELECT * FROM transactions WHERE account_num = ? ORDER BY created_at DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        try (java.sql.Connection conn = ConnectionUtil.getConnection();
                java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {

                    stmt.setInt(1, accountNum);

                    try (java.sql.ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            transactions.add(new Transaction(
                                rs.getInt("transaction_id"),
                                TransactionType.valueOf(rs.getString("transaction_type")),
                                rs.getBigDecimal("amount"),
                                rs.getTimestamp("created_at").toLocalDateTime(),
                                rs.getObject("initiated_by_employee_id", Integer.class),
                                rs.getInt("account_num"),
                                rs.getBigDecimal("resulting_balance")
                            ));
                        }
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("Error finding transactions by account number: " + accountNum, e);
                }
            return transactions;
        }

    @Override 
    public List<Transaction> findByAccountNumAndType(int accountNum, TransactionType type) {
        String query = "SELECT * FROM transactions WHERE account_num = ? AND transaction_type = ? ORDER BY created_at DESC";
        List<Transaction> transactions = new ArrayList<>();

        try (java.sql.Connection conn = ConnectionUtil.getConnection();
                java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
                    
                    stmt.setInt(1, accountNum);
                    stmt.setString(2, type.name());
                    java.sql.ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        transactions.add(new Transaction(
                            rs.getInt("transaction_id"),
                            TransactionType.valueOf(rs.getString("transaction_type")),
                            rs.getBigDecimal("amount"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getObject("initiated_by_employee_id", Integer.class),
                            rs.getInt("account_num"),
                            rs.getBigDecimal("resulting_balance")
                        ));
                    }
                } catch (SQLException e) {
                    throw new RuntimeException("Error filtering transactions for account " + accountNum + " and type " + type, e);
                }
        return transactions;
    }

    @Override 
    public void transfer(int fromAccountNum, int toAccountNum, BigDecimal amount, Integer initiatedByEmployeeId) {
        // Implementation for transferring funds between accounts
        TransactionType outType = (initiatedByEmployeeId == null) ? TransactionType.TRANSFER_OUT : TransactionType.WIRE_OUT;
        TransactionType inType = (initiatedByEmployeeId == null) ? TransactionType.TRANSFER_IN : TransactionType.WIRE_IN;

        String subtractSql = "UPDATE accounts SET balance = balance - ? WHERE account_num = ? RETURNING balance";
        String addSql = "UPDATE accounts SET balance = balance + ? WHERE account_num = ? RETURNING balance";

         try (java.sql.Connection conn = ConnectionUtil.getConnection()) {

            conn.setAutoCommit(false);   // start the all-or-nothing transaction

            try {
                BigDecimal fromBalance;
                try (java.sql.PreparedStatement stmt = conn.prepareStatement(subtractSql)) {
                    stmt.setBigDecimal(1, amount);
                    stmt.setInt(2, fromAccountNum);
                    java.sql.ResultSet rs = stmt.executeQuery();
                    rs.next();
                    fromBalance = rs.getBigDecimal("balance");
                }

                BigDecimal toBalance;
                try (java.sql.PreparedStatement stmt = conn.prepareStatement(addSql)) {
                    stmt.setBigDecimal(1, amount);
                    stmt.setInt(2, toAccountNum);
                    java.sql.ResultSet rs = stmt.executeQuery();
                    rs.next();
                    toBalance = rs.getBigDecimal("balance");
                }

                insertTransaction(conn, fromAccountNum, outType, amount, fromBalance, initiatedByEmployeeId);
                insertTransaction(conn, toAccountNum, inType, amount, toBalance, initiatedByEmployeeId);

                conn.commit();   // all four steps succeeded: make them permanent
            } catch (java.sql.SQLException e) {
                try {
                    conn.rollback();   // something went wrong: undo everything
                } catch (java.sql.SQLException ex) {
                    throw new RuntimeException("Error rolling back transaction", ex);
                }
                throw new RuntimeException("Error transferring funds", e);
            }
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Error connecting to the database", e);
        }
    } 


    @Override
    public void updateBalanceAndRecord(Transaction transaction) {
    String updateSql = "UPDATE accounts SET balance = ? WHERE account_num = ?";

    try (java.sql.Connection conn = ConnectionUtil.getConnection()) {
        conn.setAutoCommit(false);  
        try {
            // Step 1: set the new balance
            try (java.sql.PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setBigDecimal(1, transaction.getResultingBalance());
                stmt.setInt(2, transaction.getAccountNum());
                stmt.executeUpdate();
            }

            insertTransaction(conn, transaction.getAccountNum(), transaction.getTransactionType(),
                    transaction.getAmount(), transaction.getResultingBalance(),
                    transaction.getInitiatedByEmployeeId());

            conn.commit();   

        } catch (java.sql.SQLException e) {
            conn.rollback();
            throw new RuntimeException("Error recording transaction. No changes were made.", e);
        }

    } catch (java.sql.SQLException e) {
        throw new RuntimeException("Could not connect to the database.", e);
    }
}

    private void insertTransaction(java.sql.Connection conn, int accountNum, TransactionType type, BigDecimal amount, BigDecimal balance, Integer initiatedByEmployeeId) throws SQLException {
        String sql = "INSERT INTO transactions (account_num, transaction_type, amount, resulting_balance, initiated_by_employee_id) VALUES (?, ?, ?, ?, ?)";
        try (java.sql.PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountNum);
            stmt.setString(2, type.name());
            stmt.setBigDecimal(3, amount);
            stmt.setBigDecimal(4,balance);
            stmt.setObject(5, initiatedByEmployeeId);
            stmt.executeUpdate();
        }
    }
}

