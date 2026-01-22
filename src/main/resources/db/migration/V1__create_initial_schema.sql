-- Create books table
CREATE TABLE books (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(50) NOT NULL UNIQUE,
    total_copies INTEGER NOT NULL,
    available_copies INTEGER NOT NULL,
    CONSTRAINT chk_copies CHECK (available_copies >= 0 AND available_copies <= total_copies)
);

-- Create users table for authentication
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

-- Create members table
CREATE TABLE members (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT,
    CONSTRAINT fk_member_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT uk_member_user_id UNIQUE (user_id)
);

-- Create loans table
CREATE TABLE loans (
    id BIGSERIAL PRIMARY KEY,
    book_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    borrowed_at TIMESTAMP NOT NULL,
    due_date TIMESTAMP NOT NULL,
    returned_at TIMESTAMP,
    CONSTRAINT fk_loan_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT fk_loan_member FOREIGN KEY (member_id) REFERENCES members(id)
);

-- Create indexes for better query performance
CREATE INDEX idx_loans_member_id ON loans(member_id);
CREATE INDEX idx_loans_book_id ON loans(book_id);
CREATE INDEX idx_loans_returned_at ON loans(returned_at);
CREATE INDEX idx_books_isbn ON books(isbn);
CREATE INDEX idx_members_email ON members(email);
CREATE INDEX idx_members_user_id ON members(user_id);

-- Additional performance indexes
CREATE INDEX idx_books_available_copies ON books(available_copies) WHERE available_copies > 0;
CREATE INDEX idx_loans_member_returned ON loans(member_id, returned_at);
CREATE INDEX idx_loans_due_date_returned ON loans(due_date, returned_at) WHERE returned_at IS NULL;
CREATE INDEX idx_loans_active ON loans(member_id, book_id) WHERE returned_at IS NULL;

-- Add comments for documentation
COMMENT ON TABLE books IS 'Catalog of all books in the library';
COMMENT ON TABLE users IS 'User accounts for authentication';
COMMENT ON TABLE members IS 'Library members who can borrow books';
COMMENT ON TABLE loans IS 'Book loan records';

COMMENT ON INDEX idx_books_available_copies IS 'Optimizes queries for available books';
COMMENT ON INDEX idx_loans_member_returned IS 'Optimizes member loan history queries';
COMMENT ON INDEX idx_loans_due_date_returned IS 'Optimizes overdue loan detection';
COMMENT ON INDEX idx_loans_active IS 'Optimizes active loan queries';
