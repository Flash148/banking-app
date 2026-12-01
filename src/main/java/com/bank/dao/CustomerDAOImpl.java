package com.bank.dao;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.bank.model.Customer;

public class CustomerDAOImpl implements CustomerDAO {
    @Override
    public Customer create(Customer customer) {
        Customer createdCustomer = null;
        String query = "INSERT INTO customers (first_name, last_name, username, password_hash) VALUES (?, ?, ?, ?) RETURNING customer_id";


        try (java.sql.Connection conn = com.bank.util.ConnectionUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setString(1, customer.getFirstName());
                    ps.setString(2, customer.getLastName());
                    ps.setString(3, customer.getUsername());
                    ps.setString(4, customer.getPasswordHash());
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        int generatedId = rs.getInt("customer_id");
                        createdCustomer = findById(generatedId);
                    }
                    return createdCustomer;
                } catch (java.sql.SQLException e) {
                    throw new RuntimeException("Error creating customer", e);
                }
        
    }

    @Override 
    public Customer findById(int customerId) {
        Customer foundCustomer = null;
        String query = "SELECT * FROM customers WHERE customer_id = ?";
        try (java.sql.Connection conn = com.bank.util.ConnectionUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                foundCustomer = new Customer(
                    rs.getInt("customer_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("password_hash"),
                    rs.getString("username"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                );
            }
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Error finding customer by ID", e);
        }
        return foundCustomer;
    }


    @Override
    public Customer findByUsername(String username) {
        Customer foundCustomer = null;
        String query = "SELECT * FROM customers WHERE username = ?";
        try (java.sql.Connection conn = com.bank.util.ConnectionUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(query)) {
                    ps.setString(1, username);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        int customerId = rs.getInt("customer_id");
                        foundCustomer = findById(customerId);
                    }
                } catch (java.sql.SQLException e) {
                    throw new RuntimeException("Error finding customer by username", e);
                }
        return foundCustomer;
    }


    @Override
    public void update(Customer customer) {
        String query = "UPDATE customers SET first_name = ?, last_name = ? WHERE customer_id = ?"; 

        try (java.sql.Connection conn = com.bank.util.ConnectionUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
                    stmt.setString(1, customer.getFirstName());
                    stmt.setString(2, customer.getLastName());
                    stmt.setInt(3, customer.getCustomerId());
                    stmt.executeUpdate();
                } catch (java.sql.SQLException e) {
                    throw new RuntimeException("Error updating customer " + customer.getCustomerId(), e);
                }
        
    }


    @Override
    public List<Customer> searchByName(String name) {
        List<Customer> customers = new ArrayList<>();
        String query = "SELECT * FROM customers WHERE first_name ILIKE ? OR last_name ILIKE ?  OR username ILIKE ? ORDER BY last_name, first_name";
        try (java.sql.Connection conn = com.bank.util.ConnectionUtil.getConnection();
               PreparedStatement ps = conn.prepareStatement(query)) {
                
                String pattern = "%" + name + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);

                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    customers.add(findById(rs.getInt("customer_id")));
                }
                return customers;
            } catch (java.sql.SQLException e) {
                throw new RuntimeException("Error searching for customers by name", e);
            }
    }
}
