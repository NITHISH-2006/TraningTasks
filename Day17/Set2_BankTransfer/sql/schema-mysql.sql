-- MySQL 8.x schema for Day 17 Set 2 (reference; the runnable demo uses H2).
CREATE DATABASE IF NOT EXISTS bank_transfer;
USE bank_transfer;

DROP PROCEDURE IF EXISTS sp_transfer;
DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    id      INT PRIMARY KEY,
    name    VARCHAR(60)  NOT NULL,
    balance DECIMAL(12,2) NOT NULL
);

DELIMITER $$
CREATE PROCEDURE sp_transfer(
    IN  p_from   INT,
    IN  p_to     INT,
    IN  p_amount DECIMAL(12,2),
    OUT p_remaining DECIMAL(12,2))
BEGIN
    DECLARE v_balance DECIMAL(12,2);

    IF p_amount <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'amount must be positive';
    END IF;

    SELECT balance INTO v_balance
    FROM accounts
    WHERE id = p_from
    FOR UPDATE;

    IF v_balance IS NULL OR v_balance < p_amount THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'insufficient funds';
    END IF;

    UPDATE accounts SET balance = balance - p_amount WHERE id = p_from;
    UPDATE accounts SET balance = balance + p_amount WHERE id = p_to;

    SET p_remaining = v_balance - p_amount;
    COMMIT;
END$$
DELIMITER ;

INSERT INTO accounts VALUES (1, 'Asha', 1000.00);
INSERT INTO accounts VALUES (2, 'Rahul', 1500.00);
INSERT INTO accounts VALUES (3, 'Neha', 2000.00);
INSERT INTO accounts VALUES (4, 'Vikram', 500.00);
INSERT INTO accounts VALUES (5, 'Sara', 800.00);
