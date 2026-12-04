# Console Banking App

A console-based banking application written in Java (Revature Project 1).
**Customers** register, open accounts, deposit, withdraw, transfer money, and review their
transaction history. **Bank employees** look up customers, perform wire transfers, freeze and
unfreeze accounts, and record notes and activity logs.

The app uses **two databases, each for what it does best**:

- **PostgreSQL** (via JDBC) is the system of record for customers, employees, accounts, balances, and transactions.
- **MongoDB** (via the MongoDB Java Driver) stores employee-written account notes and activity logs.

---

## Table of Contents

1. [Features](#features)
2. [Technologies](#technologies)
3. [Architecture](#architecture)
4. [PostgreSQL Design](#postgresql-design)
5. [MongoDB Design](#mongodb-design)
6. [Why Two Databases](#why-two-databases)
7. [Cross-Database Consistency](#cross-database-consistency)
8. [Configuration](#configuration)
9. [Setup and Running](#setup-and-running)
10. [Employee Accounts (Seeding)](#employee-accounts-seeding)
11. [Testing](#testing)
12. [DAO Implementation](#dao-implementation)
13. [Known Limitations](#known-limitations)
14. [Optional Enhancements](#optional-enhancements)

---

## Features

### Customer

| Feature | User stories |
|---|---|
| Register with a unique username; passwords stored as BCrypt hashes | US-01, US-04 |
| Log in securely | US-02 |
| Open checking and savings accounts | US-05, US-06 |
| View all accounts with balances and status | US-07, US-08 |
| Close an account (only when its balance is $0.00) | US-09 |
| Deposit and withdraw money; overdrafts are rejected | US-10 – US-12 |
| Transfer between own accounts or to another customer's account, as one all-or-nothing operation | US-13 – US-15 |
| View transaction history (newest first) showing date, type, amount, and resulting balance | US-16, US-18 |
| Filter transaction history by type | US-17 |
| Clear message when an account is frozen or closed | US-26 |

### Employee

| Feature | User stories |
|---|---|
| Separate employee login; customers cannot reach employee features | US-19, US-21 |
| Search customers by name or username; view their accounts and history | US-20 |
| Wire transfer on a customer's behalf, with a required note | US-22, US-23 |
| Freeze and unfreeze accounts | US-24, US-25 |
| Account notes and activity logs | US-27 – US-37

---

## Technologies

| Technology | Purpose |
|---|---|
| Java 17 | Application language |
| Maven | Build and dependency management |
| PostgreSQL + JDBC (`org.postgresql:postgresql` 42.7.14) | Banking data |
| MongoDB + MongoDB Java Driver (`mongodb-driver-sync` 5.14.0) | Notes and activity logs |
| jBCrypt 0.4 | Password hashing |
| JUnit 5 + Mockito 5 | Unit testing |
| Git / GitHub | Version control |

---

## Architecture

The application follows a layered architecture. Each layer only talks to the layer directly below it.

```
Presentation (menu)      Console menus: read input, show results. No business rules.
        │
Service (service)        Business rules: validation, ownership, account status, balances, roles.
        │
Data Access (dao)        DAO interfaces + JDBC / MongoDB implementations. The only code that talks to a database.
        │
PostgreSQL / MongoDB
```

**Models** (`model`) are plain Java objects passed between layers.
**Configuration** (`util`, `App`) reads connection settings and wires DAOs into services and services into menus.

### Package structure

```
com.bank
├── App.java                 Entry point: creates DAOs, services, and menus
├── menu/                    MainMenu, CustomerMenu, EmployeeMenu
├── service/                 CustomerService, AccountService, TransactionService, EmployeeService
├── dao/                     DAO interfaces and their JDBC implementations
├── model/                   Customer, Employee, Account, Transaction + enums
├── exception/               Custom exceptions (validation, transactions, permissions)
└── util/                    ConnectionUtil, MongoConnectionManager, EmployeeSeeder
```

### Key design decisions

- **Services depend only on DAO interfaces.** Each service receives its DAO through its constructor, so tests can pass in a Mockito mock instead of a real database.
- **Enums for fixed values** (`AccountType`, `AccountStatus`, `TransactionType`). The enum names match the values stored in PostgreSQL exactly, so conversion is a simple `valueOf()` / `name()`.
- **`BigDecimal` for all money**, matching `NUMERIC(15,2)` in PostgreSQL.
- **Role-based access through separate menus.** Customers and employees log in against different tables and see different menus, so customers can never reach employee features.

---

## PostgreSQL Design

The full DDL is in [`sql/schema.sql`](sql/schema.sql).

### Entity-relationship diagram

```mermaid
erDiagram
    CUSTOMERS ||--o{ ACCOUNTS : owns
    ACCOUNTS ||--o{ TRANSACTIONS : has
    EMPLOYEES |o--o{ TRANSACTIONS : "initiates (optional)"

    CUSTOMERS {
        serial customer_id PK
        varchar username UK
        varchar first_name
        varchar last_name
        varchar password_hash
        timestamp created_at
    }
    EMPLOYEES {
        serial employee_id PK
        varchar username UK
        varchar first_name
        varchar last_name
        varchar password_hash
    }
    ACCOUNTS {
        serial account_num PK
        int customer_id FK
        varchar account_type
        numeric balance
        varchar status
        timestamp created_at
    }
    TRANSACTIONS {
        serial transaction_id PK
        int account_num FK
        varchar transaction_type
        numeric amount
        numeric resulting_balance
        int initiated_by_employee_id FK
        timestamp created_at
    }
```


![alt text](BankAppERD.png)


### Tables

| Table | Purpose | Key rules |
|---|---|---|
| `customers` | Bank customers | `username` is `UNIQUE`; only a password hash is stored |
| `employees` | Bank staff | Separate from customers; `username` is `UNIQUE` |
| `accounts` | Checking / savings accounts | `balance >= 0`; `account_type` must be `CHECKING` or `SAVINGS`; `status` must be `ACTIVE`, `FROZEN`, or `CLOSED` |
| `transactions` | Permanent history of every balance change | `amount > 0`; `resulting_balance >= 0`; type must be one of six allowed values |

### Design notes

- **Customers and employees are separate tables**, which keeps logins and permissions cleanly apart.
- **One account belongs to one customer** (`accounts.customer_id` → `customers`), so a customer can own many accounts.
- **Every balance change writes a transaction row**, including its `resulting_balance`, so history can be shown without recalculating.
- **A transfer creates two rows**: `TRANSFER_OUT` on the sending account and `TRANSFER_IN` on the receiving account (`WIRE_OUT` / `WIRE_IN` for employee wire transfers).
- **`initiated_by_employee_id`** records which employee, if any, started a transaction. It is `NULL` when the customer acted on their own.
- **Accounts are never deleted**, only marked `CLOSED`, so their transaction history is preserved.
- **The database enforces rules too.** Even if the Java code had a bug, the `CHECK`, `UNIQUE`, and foreign key constraints would reject invalid data such as a negative balance.

Sample queries for exploring the data are in [`sql/demo-queries.sql`](sql/demo-queries.sql).

---

## MongoDB Design

- Utilizes MongoDB database containing the collections of `account_notes`, and `activity_logs`. Account Notes stores the employee-created notes, and Activity Log automatically records events that happen throughout the app, such as an employee freezing or unfreezing an account. These documents contain the fields `account_num`, `transaction_id`, `employee_id`, `type`, `title`, `description`, and `tags`. Automatic fields include `_id`, which is created with every document insertion, and `created_at`, which records the date of the note or log creation.

- Types of tags that can be used is restricted to certain kinds for the case of searching purposes. Any number of tags can be used, and duplicate tags for the same document are removed. Multiple unique tags would make it harder to find notes and logs. The specified list of tags include:

```bash
        general
        customer-request
        wire-transfer
        suspicious-activity
        resolved
        complaint
        fraud-concern
        employee-action
        account-update
```

### Account Note Example

```mermaid
{
  _id: ObjectId('6b11f6eb274b3c6482e14244'),
  account_num: NumberInt('1001'),
  transaction_id: NumberInt('400'),
  employee_id: NumberInt('501'),
  type: 'NOTE',
  title: 'Customer Wire Transfer Request',
  description: 'Customer requested an employee complete a $3,000 wire transfer to an external bank account.',
  tags: [
    'wire-transfer',
    'customer-request'
  ],
  created_at: ISODate('2026-11-27T14:30:00.000Z')
}
```

### Activity Log Example
```mermaid
{
  _id: ObjectId('6b11f626274b3c6482e14235'),
  account_num: NumberInt('1001'),
  transaction_id: NumberInt('400'),
  employee_id: NumberInt('501'),
  type: 'ACTIVITY',
  title: 'Wire Transfer Deposit',
  description: 'Employee processed a $3,000 wire transfer after verifying the customer\'s account and identification.',
  tags: [
    'customer-request'
  ],
  created_at: ISODate('2026-11-29T14:35:00.000Z')
}
```

- The collections utilize indexes for increased efficiency when searching for a note or log. Employees can search the documents by querying for `_id`, `account_num`, `employee_id`, or any of the `tags` that could be associated with a document.

---

## Why Two Databases

| Data | Database | Reason |
|---|---|---|
| Customers, employees, accounts, balances, transactions | **PostgreSQL** | Money requires exact values, strict rules, relationships between tables, and ACID transactions (a transfer must fully happen or not happen at all). |
| Account notes, activity logs | **MongoDB** | Notes are free-text and vary in shape (optional transaction ID, any number of tags). They are written often, never edited, and searched by account, employee, or tag, which suits a flexible document store. |

---

## Cross-Database Consistency

**PostgreSQL is the system of record for money.** A banking transaction is never rolled back or left incomplete because a MongoDB write failed (US-41).

For operations that touch both databases (for example, a wire transfer that requires a note):

1. The employee enters all details, **including the required note, before any money moves**.
2. The service validates every rule.
3. The money moves in PostgreSQL inside a single JDBC transaction (commit or rollback).
4. **Only after the commit**, the note and activity log are written to MongoDB.
5. If the MongoDB write fails, the money transfer **stays completed**. The employee sees a clear warning that the note was not saved and can re-enter it.

---

## Configuration

Connection settings are kept out of the source code and out of Git in a .gitignore file.

### PostgreSQL

1. Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties`.
2. Fill in your values (no quotes around values):

```properties
CONNECTION_URL=jdbc:postgresql://localhost:5432/bankdb
CONNECTION_USERNAME=postgres
CONNECTION_PASSWORD=your_password_here
```

### MongoDB

The following credentials are for use as an employee admin and is under the assumption that MongoDB Compass is used.
1. Copy
```properties
   mongodb+srv://<db_username>:<db_password>@account-notes-and-activ.4ybobfb.mongodb.net/
```
Into your URI

2. Set the username and password to
```properties
MONGO_USERNAME=employee_admin
MONGO_PASSWORD=admin_1
```
After which, access to the database will be granted.

Both `application.properties` and `.env.local` are listed in `.gitignore`, so real credentials are never committed.

---

## Setup and Running

### Prerequisites

- Java 17 or newer (`java -version`)
- Maven (`mvn -version`)
- PostgreSQL running locally
- Access to the MongoDB database *(see MongoDB configuration)*

### Steps

1. **Clone the repository**
   ```bash
   git clone <repo-url>
   cd banking-app
   ```
2. **Create the PostgreSQL database.** In pgAdmin (or `psql`), create a database named `bankdb`.
3. **Create the tables.** Run [`sql/schema.sql`](sql/schema.sql) against `bankdb` (pgAdmin → Query Tool → open the file → Execute).
4. **Configure connections** as described in [Configuration](#configuration).
5. **Build**
   ```bash
   mvn clean compile
   ```
6. **Create the employee accounts** (see [Employee Accounts](#employee-accounts-seeding)).
7. **Run the app**
   ```bash
   mvn compile exec:java -Dexec.mainClass=com.bank.App
   ```
   Or open `App.java` in VS Code and click **Run** above `main`.

---

## Employee Accounts (Seeding)

Employees **cannot register through the app**. A self-service "register as employee" option would let any customer give themselves employee access.

Instead, employee accounts are created by the standalone seeder `com.bank.util.EmployeeSeeder`:

```bash
mvn compile exec:java -Dexec.mainClass=com.bank.util.EmployeeSeeder
```

It creates these accounts, with BCrypt-hashed passwords:

| Username | Password |
|---|---|
| `admin` | `Admin123!` |
| `user` | `User123!` |

The seeder is safe to run more than once: it skips employees that already exist.

> These passwords are for development and grading only. A real bank would never store seed credentials in source code.

---

## Testing

Unit tests use **JUnit 5** and **Mockito**. Services are tested with **mock DAOs**, so these tests **do not need a running database**.

```bash
mvn test
```

| Test class | What it covers |
|---|---|
| `CustomerServiceTest` | Blank input rejected, duplicate usernames rejected, passwords hashed, login failures use one generic message, successful login |
| `TransactionServiceTest` | Overdrafts rejected, frozen accounts blocked, customers cannot use other customers' accounts, deposits update balance and record a transaction, transfers to the same account rejected, transfers and wire transfers call the all-or-nothing DAO method with the correct employee ID |
| `AccountNoteServiceTest` | Creates notes successfully, rejects null notes, rejects invalid account numbers, rejects invalid employee ID, rejects blank titles and descriptions, normalizes tags and removes duplicates, rejects unapproved tags, and successfully finding notes based on tags, `_id`, account number, and employee number |
| `ActivityLogServiceTest` | Successfully records activity, rejects invalid account numbers and employee IDs, rejects blank titles and descriptions, normalizes tags, rejects unapproved tags, and successfully finding logs based on `_id`, account number, and employee number |
| `AccountServiceTest` | Successfully closes an empty account while ensuring it isn't another customers account nor has a balance, freezes an unfreezes an account while setting the status to `FROZEN` or `ACTIVE` respectively, and ensuring an account that doesn't exist isn't frozen |
| `EmployeeServiceTest` | Tests that the employee logging in is in the SQL database by checking the username and password, checks if a new employee doesn't have an already existing username when registering, and saving the hashed password of the employee |

Failed operations are verified with `verify(..., never())` to prove that **nothing was saved** when a rule was broken.

---

## DAO Implementation

Each table or collection has a DAO **interface** and an **implementation**:

| Interface | Implementation | Database |
|---|---|---|
| `CustomerDAO` | `CustomerDAOImpl` | PostgreSQL (JDBC) |
| `EmployeeDAO` | `EmployeeDAOImpl` | PostgreSQL (JDBC) |
| `AccountDAO` | `AccountDAOImpl` | PostgreSQL (JDBC) |
| `TransactionDAO` | `TransactionDAOImpl` | PostgreSQL (JDBC) |
| `AccountNoteDAO` | `MongoAccountNoteDAO` | MongoDB |
| `ActivityLogDAO` | `MongoActivityLogDAO` | MongoDB |

JDBC practices used throughout:

- **Prepared statements** with `?` placeholders for every query, which prevents SQL injection.
- **try-with-resources**, so connections, statements, and result sets always close.
- **`RETURNING`** to get database-generated IDs from inserts.
- **`SQLException` is translated** into a `RuntimeException` with a clear message, so services never depend on JDBC classes.
- **Transfers use one JDBC transaction.** `TransactionDAOImpl.transfer()` turns off auto-commit, updates both balances and inserts both transaction rows on a single connection, then commits. Any failure triggers a rollback, so money is never lost or duplicated (US-15).

---

## Known Limitations

- **Deposits and withdrawals use two separate database calls** (update the balance, then record the transaction) rather than one JDBC transaction. Transfers and wire transfers are fully atomic.
- **Passwords are visible while typing.** `System.console().readPassword()` does not work in IDE terminals.
- **Seed employee passwords are stored in source code** (development only).

---
