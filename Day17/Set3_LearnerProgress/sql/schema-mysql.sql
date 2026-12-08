-- MySQL 8.x schema for Day 17 Set 3 (reference; the runnable demo uses H2).
CREATE DATABASE IF NOT EXISTS learner_progress;
USE learner_progress;

DROP VIEW IF EXISTS vw_learner_progress;
DROP TABLE IF EXISTS learners;

CREATE TABLE learners (
    id                INT PRIMARY KEY,
    name              VARCHAR(60) NOT NULL,
    course            VARCHAR(60) NOT NULL,
    completed_lessons INT NOT NULL,
    total_lessons     INT NOT NULL
);

CREATE VIEW vw_learner_progress AS
SELECT id AS learner_id,
       name,
       course,
       completed_lessons,
       total_lessons,
       CAST(completed_lessons * 100.0 / total_lessons AS DECIMAL(5,2)) AS percent
FROM learners;

-- Seed example rows
INSERT INTO learners VALUES (1, 'Learner-001', 'SQL', 1, 100);
INSERT INTO learners VALUES (2, 'Learner-002', 'Spring', 2, 100);
INSERT INTO learners VALUES (3, 'Learner-003', 'Testing', 3, 100);
