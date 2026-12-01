package com.bank.dao;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.bank.model.Account;
import com.bank.model.AccountStatus;
import com.bank.model.AccountType;
import com.bank.util.ConnectionUtil;


public class AccountDAOImpl implements AccountDAO {
    @Override 
    public Account create(Account account) {
        Account acc = null;
        String query = "INSERT INTO accounts (customer_id, account_Type) VALUES (?, ?) RETURNING account_num";

        try (java.sql.Connection conn = ConnectionUtil.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, account.getCustomerId());
            stmt.setString(2, account.getAccountType().name());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return findById(rs.getInt("account_num"));
            }
            return null;
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Error creating account", e);
        }
    }

    @Override 
    public Account findById(int accountNum) {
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
        String query = "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_num";
        try (java.sql.Connection conn = ConnectionUtil.getConnection();
                java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setInt(1, customerId);
                    List<Account> accounts = new ArrayList<>();
                    ResultSet rs = stmt.executeQuery();
                    while (rs.next()) {
                        accounts.add(new Account(
                            rs.getInt("account_num"),
                            rs.getInt("customer_id"),
                            AccountType.valueOf(rs.getString("account_type")),
                            AccountStatus.valueOf(rs.getString("status")),
                            rs.getBigDecimal("balance"),
                            rs.getTimestamp("created_at").toLocalDateTime()
                        ));
                    }
                    return accounts;
                }
        catch (java.sql.SQLException e) {
            throw new RuntimeException("Error finding accounts for customer " + customerId, e);
        }
    }

    @Override 
    public void changeStatus(int accountNum, AccountStatus status) {
        String query = "UPDATE accounts SET status = ? WHERE account_num = ?";
        try (java.sql.Connection conn = ConnectionUtil.getConnection();
                java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setString(1, status.name());
                    stmt.setInt(2, accountNum);
                    stmt.executeUpdate();
                } catch (java.sql.SQLException e) {
                    throw new RuntimeException("Error changing status for account " + accountNum, e);
            }
        
    }

    @Override 
    public void changeBalance(int accountNum, BigDecimal balance) {
        String query = "UPDATE accounts SET balance = ? WHERE account_num = ?";
        try (java.sql.Connection conn = ConnectionUtil.getConnection();
                java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setBigDecimal(1, balance);
                    stmt.setInt(2, accountNum);
                    stmt.executeUpdate();
                } catch (java.sql.SQLException e) {
                    throw new RuntimeException("Error changing balance for account " + accountNum, e);
                }
    
    }
}
    

