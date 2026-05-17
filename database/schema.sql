-- -----------------------------------------------------------------------------
-- Database Schema for Antigravity Drink Distribution System
-- -----------------------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS drink_distribution;
USE drink_distribution;

-- 1. Drinks Catalogue
CREATE TABLE IF NOT EXISTS drinks (
    drink_id INT AUTO_INCREMENT PRIMARY KEY,
    drink_name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL
);

-- 2. Customers
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(150) NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL
);

-- 3. Branch Stock
CREATE TABLE IF NOT EXISTS stock (
    branch_name VARCHAR(50) NOT NULL,
    drink_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    minimum_threshold INT NOT NULL DEFAULT 10,
    PRIMARY KEY (branch_name, drink_id),
    FOREIGN KEY (drink_id) REFERENCES drinks(drink_id)
);

-- 4. Customer Orders
CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    drink_id INT NOT NULL,
    quantity INT NOT NULL,
    branch VARCHAR(50) NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (drink_id) REFERENCES drinks(drink_id)
);

-- 5. Low Stock Alerts
CREATE TABLE IF NOT EXISTS stock_alerts (
    alert_id INT AUTO_INCREMENT PRIMARY KEY,
    branch_name VARCHAR(50) NOT NULL,
    drink_id INT NOT NULL,
    quantity INT NOT NULL,
    threshold INT NOT NULL,
    alert_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (drink_id) REFERENCES drinks(drink_id)
);

-- --- Initial Seed Data ---

INSERT INTO drinks (drink_name, price) VALUES 
('Fanta 500ml', 80.00),
('Fanta 1L', 130.00),
('Coca Cola 500ml', 80.00),
('Coca Cola 1L', 130.00),
('Sprite 500ml', 80.00),
('Sprite 1L', 130.00)
ON DUPLICATE KEY UPDATE drink_name=VALUES(drink_name);

-- Mock stock for Mombasa
INSERT INTO stock (branch_name, drink_id, quantity, minimum_threshold) VALUES
('Mombasa', 1, 500, 50),
('Mombasa', 2, 450, 40),
('Mombasa', 3, 380, 100),
('Mombasa', 4, 300, 30),
('Mombasa', 5, 250, 20),
('Mombasa', 6, 200, 10)
ON DUPLICATE KEY UPDATE quantity=VALUES(quantity);
