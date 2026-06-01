CREATE DATABASE IF NOT EXISTS sgs_atm;
USE sgs_atm;

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    ci VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(150),
    phone_number VARCHAR(30),
    document_front_path VARCHAR(255),
    document_back_path VARCHAR(255),
    encrypted_pin VARCHAR(255) NOT NULL,
    failed_attempts INT DEFAULT 0,
    is_blocked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS roles (
    role_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT,
    role_id BIGINT,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (role_id) REFERENCES roles(role_id)
);

CREATE TABLE IF NOT EXISTS accounts (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(30) UNIQUE NOT NULL,
    account_type ENUM('SAVINGS','CHECKING') NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    status ENUM('ACTIVE','BLOCKED') DEFAULT 'ACTIVE',
    daily_limit DECIMAL(15,2) DEFAULT 1000.00,
    transaction_limit DECIMAL(15,2) NULL,
    limit_expires_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS cards (
    card_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_number VARCHAR(20) UNIQUE NOT NULL,
    expiration_date DATE NOT NULL,
    status ENUM('ACTIVE','BLOCKED') DEFAULT 'ACTIVE',
    account_id BIGINT,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_type ENUM('WITHDRAWAL','DEPOSIT','TRANSFER','SERVICE_PAYMENT'),
    amount DECIMAL(15,2),
    status ENUM('SUCCESS','FAILED') DEFAULT 'SUCCESS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    account_id BIGINT,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

CREATE TABLE IF NOT EXISTS service_payments (
    payment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_type VARCHAR(80) NOT NULL,
    company VARCHAR(100) NOT NULL,
    customer_code VARCHAR(80) NOT NULL,
    holder_name VARCHAR(150) NOT NULL,
    months_due VARCHAR(120),
    payment_mode VARCHAR(30),
    saved_alias VARCHAR(120),
    amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'PAGADO',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    account_id BIGINT,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

CREATE TABLE IF NOT EXISTS transfers (
    transfer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DECIMAL(15,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    source_account_id BIGINT,
    target_account_id BIGINT,
    FOREIGN KEY (source_account_id) REFERENCES accounts(account_id),
    FOREIGN KEY (target_account_id) REFERENCES accounts(account_id)
);

CREATE TABLE IF NOT EXISTS sessions (
    session_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS security_logs (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_type VARCHAR(100),
    description TEXT,
    ip_address VARCHAR(50),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Indices principales ya quedan cubiertos por claves UNIQUE y FK en el prototipo.

CREATE TABLE IF NOT EXISTS banknote_records (
    banknote_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    denomination INT NOT NULL,
    series VARCHAR(5) NOT NULL,
    serial_number VARCHAR(50) NOT NULL,
    status ENUM('NO_OBSERVADO','OBSERVADO','CANJE_RECOMENDADO') NOT NULL,
    reason VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_banknote_record UNIQUE (denomination, series, serial_number)
);

CREATE TABLE IF NOT EXISTS atm_cash_inventory (
    inventory_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    denomination INT NOT NULL UNIQUE,
    quantity_available INT NOT NULL DEFAULT 0,
    minimum_stock INT NOT NULL DEFAULT 0,
    reorder_point INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL
);
