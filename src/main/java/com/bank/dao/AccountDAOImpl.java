package com.bank.dao;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.List;

import com.bank.model.Account;
import com.bank.model.AccountStatus;
import com.bank.model.AccountType;
import com.bank.util.ConnectionUtil;

public class AccountDAOImpl implements AccountDAO {
    @Override 
    public Account create(Account account) {
        Account acc = null;
        String query = "INSERT INTO accounts (account_num, customer_id, account_type, account_status, balance) VALUES (?, ?, ?, ?, ?)";

        try (java.sql.Connection conn = ConnectionUtil.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, account.getAccountNum());
            stmt.setInt(2, account.getCustomerId());
            stmt.setString(3, account.getAccountType().name());
            stmt.setString(4, account.getStatus().name());
            stmt.setBigDecimal(5, account.getBalance());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
            acc = account;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return acc;
    }

    @Override 
    public Account findById(int accountNum) {
        Account acc = null;
        String query = "SELECT * FROM accounts WHERE account_num = ?";
        try (java.sql.Connection conn = ConnectionUtil.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, accountNum);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Account( 
                    rs.getInt("account_num"),
                    rs.getInt("customer_id"),
                    AccountType.valueOf(rs.getString("account_type")),
                    AccountStatus.valueOf(rs.getString("status")),
                    rs.getBigDecimal("balance"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                );
            }

            return null;
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Error finding account " + accountNum, e);
        }
    }

    @Override 
    public List<Account> findByCustomerId(int customerId) {
        return null;
    }

    @Override 
    public void changeStatus(int accountNum, AccountStatus status) {
        
    }

    @Override 
    public void changeBalance(int accountNum, BigDecimal balance) {
    
    }
    
}
