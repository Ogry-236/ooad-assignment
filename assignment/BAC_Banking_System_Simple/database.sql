CREATE DATABASE IF NOT EXISTS banking_system;
USE banking_system;

CREATE TABLE IF NOT EXISTS customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(60) NOT NULL,
    surname VARCHAR(60) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(120) NOT NULL UNIQUE,
    employed BOOLEAN NOT NULL DEFAULT FALSE,
    employer_name VARCHAR(120),
    employer_address VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL UNIQUE,
    username VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    account_number VARCHAR(30) NOT NULL UNIQUE,
    account_type VARCHAR(20) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

-- Ten sample customers, as required for the assignment presentation.
INSERT IGNORE INTO customers
(first_name,surname,address,phone,email,employed,employer_name,employer_address)
VALUES
('Amina','Kebone','Gaborone','712000001','amina.sample1@example.com',TRUE,'ABC Services','Gaborone'),
('Kago','Molefe','Mogoditshane','712000002','kago.sample2@example.com',FALSE,NULL,NULL),
('Neo','Dube','Tlokweng','712000003','neo.sample3@example.com',TRUE,'Delta Ltd','Gaborone'),
('Tumisang','Moyo','Broadhurst','712000004','tumi.sample4@example.com',TRUE,'North Office','Gaborone'),
('Boitumelo','Kgosietsile','Phase 2','712000005','boity.sample5@example.com',FALSE,NULL,NULL),
('Lesego','Phiri','Block 8','712000006','lesego.sample6@example.com',TRUE,'City Clinic','Gaborone'),
('Onalenna','Motsumi','Village','712000007','ona.sample7@example.com',FALSE,NULL,NULL),
('Thato','Nkwe','Extension 12','712000008','thato.sample8@example.com',TRUE,'Tech Hub','Gaborone'),
('Kabelo','Mokgosi','Maruapula','712000009','kabelo.sample9@example.com',TRUE,'Retail Group','Gaborone'),
('Lorato','Masego','Kgale View','712000010','lorato.sample10@example.com',FALSE,NULL,NULL);
