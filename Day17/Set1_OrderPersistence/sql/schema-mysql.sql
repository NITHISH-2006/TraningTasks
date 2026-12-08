-- MySQL 8.x schema for Day 17 Set 1 (reference; the runnable demo uses H2).
CREATE DATABASE IF NOT EXISTS order_service;
USE order_service;

DROP VIEW IF EXISTS vw_order_summary;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP PROCEDURE IF EXISTS sp_place_order;

CREATE TABLE products (
    id    INT PRIMARY KEY,
    name  VARCHAR(60)    NOT NULL,
    price DECIMAL(10,2)  NOT NULL,
    stock INT            NOT NULL
);

CREATE TABLE orders (
    id         INT PRIMARY KEY,
    product_id INT NOT NULL,
    quantity   INT NOT NULL,
    status     VARCHAR(20) NOT NULL,
    created    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_product FOREIGN KEY (product_id) REFERENCES products (id)
);

CREATE VIEW vw_order_summary AS
SELECT o.id,
       p.name   AS product,
       o.quantity,
       o.status,
       CAST(o.quantity * p.price AS DECIMAL(12,2)) AS amount
FROM orders o
JOIN products p ON p.id = o.product_id;

DELIMITER $$
CREATE PROCEDURE sp_place_order(
    IN  p_order_id   INT,
    IN  p_product_id INT,
    IN  p_qty        INT,
    OUT p_remaining  INT)
BEGIN
    DECLARE v_stock INT;

    SELECT stock INTO v_stock
    FROM products
    WHERE id = p_product_id
    FOR UPDATE;

    IF v_stock IS NULL OR v_stock < p_qty THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'insufficient stock';
    END IF;

    UPDATE products SET stock = stock - p_qty WHERE id = p_product_id;
    INSERT INTO orders (id, product_id, quantity, status)
    VALUES (p_order_id, p_product_id, p_qty, 'PLACED');

    SET p_remaining = v_stock - p_qty;
    COMMIT;
END$$
DELIMITER ;

-- Seed data
INSERT INTO products VALUES (1, 'Product-01', 11.00, 100);
INSERT INTO products VALUES (2, 'Product-02', 12.00, 100);
INSERT INTO products VALUES (999, 'LimitedItem', 999.00, 5);

INSERT INTO orders (id, product_id, quantity, status) VALUES (1, 1, 2, 'PLACED');
INSERT INTO orders (id, product_id, quantity, status) VALUES (2, 2, 2, 'SHIPPED');
