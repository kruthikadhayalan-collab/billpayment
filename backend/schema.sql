-- Rupaiya - Mobile Recharge & Bill Payment System
-- MySQL schema, matches the project ER diagram plus the reminders table
-- that was missing from it (payment reminders is a core requirement).

CREATE DATABASE IF NOT EXISTS rupaiya;
USE rupaiya;

-- ============ USERS ============
CREATE TABLE users (
    id            VARCHAR(36)  PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    phone         VARCHAR(15)  NOT NULL,
    password_hash VARCHAR(255) NOT NULL,        -- BCrypt hash, never plaintext
    role          ENUM('CUSTOMER', 'ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    city          VARCHAR(100),
    state         VARCHAR(100),
    pin_code      VARCHAR(10),
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============ OPERATORS (mobile network providers) ============
CREATE TABLE operators (
    id   VARCHAR(36)  PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

-- ============ RECHARGE PLANS ============
CREATE TABLE plans (
    id             VARCHAR(36)  PRIMARY KEY,
    operator_id    VARCHAR(36)  NOT NULL,
    name           VARCHAR(150) NOT NULL,
    price          DECIMAL(10,2) NOT NULL,
    validity_days  INT NOT NULL,
    FOREIGN KEY (operator_id) REFERENCES operators(id) ON DELETE CASCADE
);

-- ============ BILLERS (utility providers) ============
CREATE TABLE billers (
    id       VARCHAR(36)  PRIMARY KEY,
    name     VARCHAR(150) NOT NULL,
    category ENUM('Electricity', 'Water', 'Gas', 'Broadband') NOT NULL
);

-- ============ PAYMENTS (one row per attempted payment, success or fail) ============
CREATE TABLE payments (
    id           VARCHAR(36)  PRIMARY KEY,
    user_id      VARCHAR(36)  NOT NULL,
    type         ENUM('RECHARGE', 'BILL') NOT NULL,
    amount       DECIMAL(10,2) NOT NULL,
    method       ENUM('UPI', 'Debit Card', 'Credit Card', 'Net Banking') NOT NULL,
    status       ENUM('SUCCESS', 'FAILED') NOT NULL,
    gateway_ref  VARCHAR(64),
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============ RECHARGES (detail row, links a payment to a plan) ============
CREATE TABLE recharges (
    id             VARCHAR(36)  PRIMARY KEY,
    payment_id     VARCHAR(36)  NOT NULL,
    plan_id        VARCHAR(36)  NOT NULL,
    mobile_number  VARCHAR(10)  NOT NULL,
    FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE,
    FOREIGN KEY (plan_id) REFERENCES plans(id)
);

-- ============ BILL PAYMENTS (detail row, links a payment to a biller) ============
CREATE TABLE bill_payments (
    id                VARCHAR(36)  PRIMARY KEY,
    payment_id        VARCHAR(36)  NOT NULL,
    biller_id         VARCHAR(36)  NOT NULL,
    consumer_number   VARCHAR(50)  NOT NULL,
    FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE,
    FOREIGN KEY (biller_id) REFERENCES billers(id)
);

-- ============ TRANSACTIONS (the user-facing record of every payment) ============
CREATE TABLE transactions (
    id            VARCHAR(36)  PRIMARY KEY,
    payment_id    VARCHAR(36)  NOT NULL,
    status        ENUM('SUCCESS', 'FAILED') NOT NULL,
    completed_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE
);

-- ============ INVOICES (only generated for successful transactions) ============
CREATE TABLE invoices (
    id              VARCHAR(36)  PRIMARY KEY,
    transaction_id  VARCHAR(36)  NOT NULL UNIQUE,
    invoice_number  VARCHAR(30)  NOT NULL UNIQUE,
    issued_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE
);

-- ============ REMINDERS (was missing from the earlier ER diagram) ============
CREATE TABLE reminders (
    id             VARCHAR(36)  PRIMARY KEY,
    user_id        VARCHAR(36)  NOT NULL,
    biller_id      VARCHAR(36)  NOT NULL,
    due_date       DATE NOT NULL,
    amount         DECIMAL(10,2) NOT NULL,
    status         ENUM('PENDING', 'PAID', 'DISMISSED') NOT NULL DEFAULT 'PENDING',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (biller_id) REFERENCES billers(id)
);

-- ============ SESSIONS (replaces the fake window.storage session) ============
CREATE TABLE sessions (
    token       VARCHAR(64)  PRIMARY KEY,
    user_id     VARCHAR(36)  NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at  TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============ SEED DATA ============
INSERT INTO operators (id, name) VALUES
    ('op-airtel', 'Airtel'), ('op-jio', 'Jio'), ('op-vi', 'Vi'), ('op-bsnl', 'BSNL');

INSERT INTO plans (id, operator_id, name, price, validity_days) VALUES
    ('plan-1', 'op-airtel', 'Rs 179 - 1.5GB/day, 24 days', 179, 24),
    ('plan-2', 'op-airtel', 'Rs 299 - 2GB/day, 28 days', 299, 28),
    ('plan-3', 'op-jio', 'Rs 155 - 1GB/day, 20 days', 155, 20),
    ('plan-4', 'op-jio', 'Rs 349 - 2.5GB/day, 28 days', 349, 28),
    ('plan-5', 'op-vi', 'Rs 199 - 1.5GB/day, 28 days', 199, 28),
    ('plan-6', 'op-bsnl', 'Rs 187 - 2GB/day, 24 days', 187, 24);

INSERT INTO billers (id, name, category) VALUES
    ('bill-tneb', 'TNEB', 'Electricity'),
    ('bill-twad', 'TWAD Board', 'Water'),
    ('bill-agni', 'Agni Gas', 'Gas'),
    ('bill-act', 'ACT Fibernet', 'Broadband');

-- Demo customer account so the login page's demo hint works out of the box.
-- Password is 'demo123' - hashed with BCrypt, never stored in plain text.
INSERT INTO users (id, name, email, phone, password_hash, role) VALUES
    ('demo-user-1', 'Demo User', 'demo@rupaiya.com', '9876543210',
     '$2b$10$QNzoZG2jjUFIq8KAc4vYHu957Rb2HucCyFDJKcau.3OQdYq0K3p4m', 'CUSTOMER');
