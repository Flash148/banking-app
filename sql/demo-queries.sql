-- Every customers account
SELECT c.username, c.first_name || ' ' || c.last_name AS customer,
       a.account_num, a.account_type, a.balance, a.status
FROM customers c
JOIN accounts a ON a.customer_id = c.customer_id
ORDER BY c.username, a.account_num;



-- Total money per customer
SELECT c.username,
       COUNT(a.account_num) AS num_accounts,
       COALESCE(SUM(a.balance) FILTER (WHERE a.status <> 'CLOSED'), 0) AS total_balance
FROM customers c
LEFT JOIN accounts a ON a.customer_id = c.customer_id
GROUP BY c.username
ORDER BY total_balance DESC;


-- One account's history
SELECT created_at, transaction_type, amount, resulting_balance
FROM transactions
WHERE account_num = 1
ORDER BY created_at DESC;


-- Each transfer and wire as one row
SELECT t_out.created_at, t_out.account_num AS from_account, t_in.account_num AS to_account,
       t_out.amount, t_out.transaction_type
FROM transactions t_out
JOIN transactions t_in
  ON t_in.created_at = t_out.created_at
 AND t_in.amount = t_out.amount
 AND ((t_out.transaction_type = 'TRANSFER_OUT' AND t_in.transaction_type = 'TRANSFER_IN')
   OR (t_out.transaction_type = 'WIRE_OUT'     AND t_in.transaction_type = 'WIRE_IN'))
ORDER BY t_out.created_at DESC;


-- Transactions initiated by employees
SELECT t.created_at, t.transaction_type, t.account_num, t.amount, e.username AS employee
FROM transactions t
JOIN employees e ON e.employee_id = t.initiated_by_employee_id
ORDER BY t.created_at DESC;

-- Passwords are hashed
SELECT username, LEFT(password_hash, 20) || '...' AS stored_password
FROM customers;