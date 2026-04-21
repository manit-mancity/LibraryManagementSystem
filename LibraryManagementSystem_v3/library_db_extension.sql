-- ============================================================
--  PART 2: library_db_extension.sql
--  Run AFTER library_db.sql — adds the transactions table
--  and additional test data.
-- ============================================================

USE library_db;

-- ============================================================
--  TABLE: transactions
--  Records every borrow and return event in the library.
--  This is the "audit trail" of the system.
-- ============================================================
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id   INT           AUTO_INCREMENT PRIMARY KEY,
    book_id          INT           NOT NULL,
    user_id          INT           NOT NULL,
    transaction_type ENUM('BORROW','RETURN') NOT NULL,  -- What happened
    transaction_date DATETIME      DEFAULT CURRENT_TIMESTAMP, -- When it happened
    due_date         DATE          NULL,                 -- Only set on BORROW
    notes            VARCHAR(255)  DEFAULT '',           -- Optional remarks

    -- Foreign keys: link to books and users tables
    CONSTRAINT fk_trans_book FOREIGN KEY (book_id) REFERENCES books(book_id)
        ON DELETE CASCADE,    -- If book deleted, remove its transactions too
    CONSTRAINT fk_trans_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- ============================================================
--  TABLE: fines
--  Tracks overdue fines for members who returned books late.
-- ============================================================
CREATE TABLE IF NOT EXISTS fines (
    fine_id        INT           AUTO_INCREMENT PRIMARY KEY,
    transaction_id INT           NOT NULL,
    user_id        INT           NOT NULL,
    fine_amount    DECIMAL(6,2)  NOT NULL DEFAULT 0.00,  -- Amount owed
    is_paid        BOOLEAN       DEFAULT FALSE,           -- Settled?
    issued_date    DATETIME      DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_fine_trans FOREIGN KEY (transaction_id)
        REFERENCES transactions(transaction_id) ON DELETE CASCADE,
    CONSTRAINT fk_fine_user  FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
--  Add more demo users for richer testing
-- ============================================================
INSERT IGNORE INTO users (name, email, password, role) VALUES
('Sid Member',  'sid@library.com',  'sid123',  'MEMBER'),
('Nimesh Member',  'nimeshsiristhebest@library.com',  'nimesh@123',  'MEMBER'),
('Manit Admin',     'manit@library.com',    'manit@123',    'LIBRARIAN');
('Aashriya Member',  'aashriya@gmail.com',   '1506',   'MEMBER');

-- ============================================================
--  Add more demo books
-- ============================================================
INSERT IGNORE INTO books (title, author, genre, year_published, is_available) VALUES
('Sapiens',              'Yuval Noah Harari',   'History',    2011, TRUE),
('Atomic Habits',        'James Clear',         'Self-Help',  2018, TRUE),
('The Alchemist',        'Paulo Coelho',        'Fiction',    1988, TRUE),
('Introduction to Algorithms', 'CLRS',          'Technology', 2009, TRUE),
('Design Patterns',      'Gang of Four',        'Technology', 1994, FALSE),
('Rich Dad Poor Dad',    'Robert Kiyosaki',     'Finance',    1997, TRUE),
('Thinking, Fast & Slow','Daniel Kahneman',     'Psychology', 2011, TRUE);

-- ============================================================
--  Seed a few sample borrow transactions
-- ============================================================
-- Mark "Design Patterns" (book_id=5) as borrowed by Bob (user_id=2)
INSERT INTO transactions (book_id, user_id, transaction_type, due_date)
    VALUES (5, 2, 'BORROW', DATE_ADD(CURDATE(), INTERVAL 14 DAY));

-- Mark book_id=5 as unavailable since it's borrowed
UPDATE books SET is_available = FALSE WHERE book_id = 5;

-- Verify everything
SELECT 'Books' AS tbl, COUNT(*) AS total FROM books
UNION ALL
SELECT 'Users', COUNT(*) FROM users
UNION ALL
SELECT 'Transactions', COUNT(*) FROM transactions;
