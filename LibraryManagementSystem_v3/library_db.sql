-- ============================================================
--  Library Management System - MySQL Database Script
--  Run this script FIRST before launching the Java application
-- ============================================================

-- Step 1: Create and select the database
CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- ============================================================
--  TABLE: books
--  Stores all book records in the library
-- ============================================================
CREATE TABLE IF NOT EXISTS books (
    book_id       INT          AUTO_INCREMENT PRIMARY KEY,  -- Unique ID for each book
    title         VARCHAR(200) NOT NULL,                    -- Book title
    author        VARCHAR(150) NOT NULL,                    -- Author name
    genre         VARCHAR(100),                             -- e.g., Fiction, Science, History
    year_published INT,                                     -- Year the book was published
    is_available  BOOLEAN      DEFAULT TRUE                 -- TRUE = available to borrow
);

-- ============================================================
--  TABLE: users
--  Stores library users (Members and Librarians)
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id    INT          AUTO_INCREMENT PRIMARY KEY,  -- Unique user ID
    name       VARCHAR(100) NOT NULL,                    -- Full name
    email      VARCHAR(150) NOT NULL UNIQUE,             -- Unique email (used for login)
    password   VARCHAR(100) NOT NULL,                    -- Password (plain text for demo; hash in production)
    role       ENUM('MEMBER','LIBRARIAN') NOT NULL       -- Role determines access level
);

-- ============================================================
--  SAMPLE DATA: Seed the books table with demo records
-- ============================================================
INSERT INTO books (title, author, genre, year_published, is_available) VALUES
('The Great Gatsby',        'F. Scott Fitzgerald', 'Fiction',  1925, TRUE),
('To Kill a Mockingbird',   'Harper Lee',           'Fiction',  1960, TRUE),
('1984',                    'George Orwell',        'Dystopia', 1949, TRUE),
('Clean Code',              'Robert C. Martin',     'Technology',2008, TRUE),
('The Pragmatic Programmer','Andrew Hunt',          'Technology',1999, FALSE);

-- ============================================================
--  SAMPLE DATA: Seed the users table with demo accounts
-- ============================================================
INSERT INTO users (name, email, password, role) VALUES
('Alice Admin',  'alice@library.com',  'admin123',  'LIBRARIAN'),
('Bob Member',   'bob@library.com',    'member123', 'MEMBER');

-- ============================================================
--  Verify the data was inserted correctly
-- ============================================================
SELECT * FROM books;
SELECT * FROM users;
