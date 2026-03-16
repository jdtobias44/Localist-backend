-- ============================================================
-- Online Marketplace for Local Businesses - Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS marketplace_db;
USE marketplace_db;

-- ------------------------------------------------------------
-- USERS
-- ------------------------------------------------------------
CREATE TABLE users (
    user_id      INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100)  NOT NULL,
    email        VARCHAR(150)  NOT NULL UNIQUE,
    password     VARCHAR(255)  NOT NULL,   -- store hashed
    role         ENUM('CUSTOMER','SELLER') NOT NULL DEFAULT 'CUSTOMER',
    address      VARCHAR(255),
    phone        VARCHAR(20),
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- PRODUCTS
-- ------------------------------------------------------------
CREATE TABLE products (
    product_id       INT AUTO_INCREMENT PRIMARY KEY,
    seller_id        INT          NOT NULL,
    name             VARCHAR(150) NOT NULL,
    description      TEXT,
    price            DECIMAL(10,2) NOT NULL,
    category         VARCHAR(80),
    condition_type   ENUM('NEW','USED','LIKE_NEW','FAIR') DEFAULT 'NEW',
    stock            INT          NOT NULL DEFAULT 0,
    image_url        VARCHAR(500),
    fulfillment_type ENUM('DELIVERY','PICKUP','BOTH') DEFAULT 'BOTH',
    status           ENUM('ACTIVE','INACTIVE','SOLD_OUT') DEFAULT 'ACTIVE',
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_seller FOREIGN KEY (seller_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- CART
-- ------------------------------------------------------------
CREATE TABLE cart (
    cart_id     INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL UNIQUE,   -- one cart per customer
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cart_customer FOREIGN KEY (customer_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE cart_items (
    cart_item_id INT AUTO_INCREMENT PRIMARY KEY,
    cart_id      INT NOT NULL,
    product_id   INT NOT NULL,
    quantity     INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_cartitem_cart    FOREIGN KEY (cart_id)    REFERENCES cart(cart_id)         ON DELETE CASCADE,
    CONSTRAINT fk_cartitem_product FOREIGN KEY (product_id) REFERENCES products(product_id)  ON DELETE CASCADE,
    CONSTRAINT uq_cart_product     UNIQUE (cart_id, product_id)
);

-- ------------------------------------------------------------
-- ORDERS
-- ------------------------------------------------------------
CREATE TABLE orders (
    order_id         INT AUTO_INCREMENT PRIMARY KEY,
    customer_id      INT           NOT NULL,
    total_price      DECIMAL(10,2) NOT NULL,
    status           ENUM('PENDING','CONFIRMED','SHIPPED','DELIVERED','CANCELLED') DEFAULT 'PENDING',
    fulfillment_type ENUM('DELIVERY','PICKUP') NOT NULL,
    delivery_address VARCHAR(255),
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES users(user_id)
);

CREATE TABLE order_items (
    order_item_id    INT AUTO_INCREMENT PRIMARY KEY,
    order_id         INT           NOT NULL,
    product_id       INT           NOT NULL,
    quantity         INT           NOT NULL,
    price_at_purchase DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_orderitem_order   FOREIGN KEY (order_id)   REFERENCES orders(order_id)      ON DELETE CASCADE,
    CONSTRAINT fk_orderitem_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- ------------------------------------------------------------
-- PAYMENTS
-- ------------------------------------------------------------
CREATE TABLE payments (
    payment_id   INT AUTO_INCREMENT PRIMARY KEY,
    order_id     INT           NOT NULL UNIQUE,
    method       ENUM('CREDIT_CARD','DEBIT_CARD','PAYPAL','CASH') NOT NULL,
    status       ENUM('PENDING','COMPLETED','FAILED','REFUNDED') DEFAULT 'PENDING',
    amount       DECIMAL(10,2) NOT NULL,
    processed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

-- ------------------------------------------------------------
-- SAMPLE DATA
-- ------------------------------------------------------------
INSERT INTO users (name, email, password, role, address) VALUES
('Alice Johnson',  'alice@email.com',  'hashed_pw_1', 'CUSTOMER', '123 Main St, Dallas TX'),
('Bob Smith',      'bob@email.com',    'hashed_pw_2', 'SELLER',   '456 Oak Ave, Fort Worth TX'),
('Carol White',    'carol@email.com',  'hashed_pw_3', 'SELLER',   '789 Pine Rd, Arlington TX');

INSERT INTO products (seller_id, name, description, price, category, condition_type, stock, fulfillment_type) VALUES
(2, 'Phone Case', 'Protective case for iPhone 14', 15.99, 'Electronics', 'NEW',      50, 'BOTH'),
(2, 'Leather Belt', 'Genuine leather belt, size M', 29.99, 'Clothing',   'NEW',      20, 'DELIVERY'),
(3, 'Coffee Table', 'Wooden coffee table, great condition', 75.00, 'Furniture', 'USED', 1, 'PICKUP');
