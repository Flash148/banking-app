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


-- Integrity check: every balance matches its latest transaction
SELECT a.account_num,
       a.balance                AS current_balance,
       latest.resulting_balance AS last_recorded_balance,
       (a.balance = latest.resulting_balance) AS matches
FROM accounts a
JOIN (SELECT DISTINCT ON (account_num) account_num, resulting_balance
      FROM transactions
      ORDER BY account_num, created_at DESC, transaction_id DESC) latest
  ON latest.account_num = a.account_num
ORDER BY a.account_num;


-- Bad data examples: each of these should fail

-- Negative balance CHECK (balance >= 0)
UPDATE accounts SET balance = -50
WHERE account_num = (SELECT MIN(account_num) FROM accounts);

-- Customer that doesn't exist fk_accounts_customer
INSERT INTO accounts (customer_id, account_type) VALUES (9999, 'CHECKING');

-- Account type we don't offer CHECK (account_type IN ...)
INSERT INTO accounts (customer_id, account_type)
VALUES ((SELECT MIN(customer_id) FROM customers), 'CRYPTO');

-- $0 deposit CHECK (amount > 0)
INSERT INTO transactions (account_num, transaction_type, amount, resulting_balance)
VALUES ((SELECT MIN(account_num) FROM accounts), 'DEPOSIT', 0, 100);

-- Duplicate username UNIQUE
INSERT INTO customers (username, first_name, last_name, password_hash)
SELECT username, 'Dup', 'User', 'x' FROM customers LIMIT 1;