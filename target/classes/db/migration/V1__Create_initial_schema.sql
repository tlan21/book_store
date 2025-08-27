-- Migration script to create initial database schema for Library Management System
-- Version: V1__Create_initial_schema.sql

-- Create Author table
CREATE TABLE author (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    bio VARCHAR(255),
    birth_date DATE,
    death_date DATE,
    nationality VARCHAR(255)
);

-- Create Book Categories table
CREATE TABLE book_categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    default_lifespan_years VARCHAR(255) NOT NULL,
    late_fee_base VARCHAR(255) NOT NULL,
    late_fee_per_day VARCHAR(255) NOT NULL
);

-- Create Book Shelves table
CREATE TABLE book_shelves (
    id SERIAL PRIMARY KEY,
    code INTEGER NOT NULL,
    location INTEGER NOT NULL,
    book_categoriesid INTEGER NOT NULL,
    book_categoriesid2 INTEGER NOT NULL,
    FOREIGN KEY (book_categoriesid) REFERENCES book_categories(id)
);

-- Create Book Titles table
CREATE TABLE book_titles (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    publisher VARCHAR(255) NOT NULL,
    publish_year VARCHAR(255),
    description VARCHAR(255),
    authorid INTEGER NOT NULL,
    book_categoriesid INTEGER NOT NULL,
    FOREIGN KEY (authorid) REFERENCES author(id),
    FOREIGN KEY (book_categoriesid) REFERENCES book_categories(id)
);

-- Create Book table
CREATE TABLE book (
    id SERIAL PRIMARY KEY,
    code INTEGER NOT NULL,
    acquisition_date DATE NOT NULL,
    status INTEGER NOT NULL,
    lifespan_months_left INTEGER NOT NULL,
    book_titleid INTEGER NOT NULL,
    FOREIGN KEY (book_titleid) REFERENCES book_titles(id)
);

-- Create Reader table
CREATE TABLE reader (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(255),
    address VARCHAR(255),
    date_of_birth DATE,
    registration_date DATE,
    total_fines INTEGER NOT NULL DEFAULT 0
);

-- Create Librarian table
CREATE TABLE librarian (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(255)
);

-- Create Reading Room table
CREATE TABLE reading_room (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    capacity INTEGER NOT NULL,
    hourly_rate DECIMAL(10,2) NOT NULL,
    status VARCHAR(255)
);

-- Create Bill table
CREATE TABLE bill (
    id SERIAL PRIMARY KEY,
    create_at DATE NOT NULL,
    status VARCHAR(255),
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    paid_at DECIMAL(10,2) NOT NULL DEFAULT 0,
    note VARCHAR(255)
);

-- Create Bill Detail table
CREATE TABLE bill_detail (
    id SERIAL PRIMARY KEY,
    billid INTEGER NOT NULL,
    service_type INTEGER NOT NULL,
    description VARCHAR(255),
    created_at DATE NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (billid) REFERENCES bill(id)
);

-- Create Borrow Sessions table
CREATE TABLE borrow_sessions (
    id SERIAL PRIMARY KEY,
    readerid INTEGER NOT NULL,
    librarianid INTEGER NOT NULL,
    borrow_date DATE NOT NULL,
    due_date DATE,
    return_date DATE,
    total_books INTEGER NOT NULL DEFAULT 0,
    total_fine INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (readerid) REFERENCES reader(id),
    FOREIGN KEY (librarianid) REFERENCES librarian(id)
);

-- Create Book Borrow Detail table
CREATE TABLE book_borrow_detail (
    id SERIAL PRIMARY KEY,
    bookid INTEGER NOT NULL,
    borrow_sessionsid INTEGER NOT NULL,
    bill_detailid INTEGER NOT NULL,
    book_titleid INTEGER NOT NULL,
    due_date DATE NOT NULL,
    fine_amount INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (bookid) REFERENCES book(id),
    FOREIGN KEY (borrow_sessionsid) REFERENCES borrow_sessions(id),
    FOREIGN KEY (bill_detailid) REFERENCES bill_detail(id),
    FOREIGN KEY (book_titleid) REFERENCES book_titles(id)
);

-- Create Room Booking table
CREATE TABLE room_booking (
    id SERIAL PRIMARY KEY,
    librarianid INTEGER NOT NULL,
    readerid INTEGER NOT NULL,
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    total_fee DECIMAL(10,2) NOT NULL,
    status VARCHAR(255),
    reading_roomid INTEGER,
    FOREIGN KEY (readerid) REFERENCES reader(id),
    FOREIGN KEY (reading_roomid) REFERENCES reading_room(id)
);

-- Create Room Booking Record table (many-to-many relationship)
CREATE TABLE room_booking_record (
    id SERIAL PRIMARY KEY,
    reading_roomid INTEGER NOT NULL,
    room_bookingid INTEGER NOT NULL,
    bill_detailid INTEGER NOT NULL,
    FOREIGN KEY (reading_roomid) REFERENCES reading_room(id),
    FOREIGN KEY (room_bookingid) REFERENCES room_booking(id),
    FOREIGN KEY (bill_detailid) REFERENCES bill_detail(id)
);

-- Create indexes for better performance
CREATE INDEX idx_book_titles_authorid ON book_titles(authorid);
CREATE INDEX idx_book_titles_categoriesid ON book_titles(book_categoriesid);
CREATE INDEX idx_book_titleid ON book(book_titleid);
CREATE INDEX idx_book_status ON book(status);
CREATE INDEX idx_reader_email ON reader(email);
CREATE INDEX idx_librarian_email ON librarian(email);
CREATE INDEX idx_borrow_sessions_readerid ON borrow_sessions(readerid);
CREATE INDEX idx_borrow_sessions_librarianid ON borrow_sessions(librarianid);
CREATE INDEX idx_borrow_sessions_date ON borrow_sessions(borrow_date);
CREATE INDEX idx_book_borrow_detail_bookid ON book_borrow_detail(bookid);
CREATE INDEX idx_book_borrow_detail_sessionid ON book_borrow_detail(borrow_sessionsid);
CREATE INDEX idx_room_booking_date ON room_booking(booking_date);
CREATE INDEX idx_room_booking_readerid ON room_booking(readerid);
CREATE INDEX idx_bill_detail_billid ON bill_detail(billid);

-- Add comments to tables
COMMENT ON TABLE author IS 'Authors of books in the library';
COMMENT ON TABLE book_categories IS 'Categories of books with fine and lifespan rules';
COMMENT ON TABLE book_shelves IS 'Physical shelves where books are stored';
COMMENT ON TABLE book_titles IS 'Book titles/editions available in the library';
COMMENT ON TABLE book IS 'Individual book copies';
COMMENT ON TABLE reader IS 'Library members who can borrow books';
COMMENT ON TABLE librarian IS 'Library staff members';
COMMENT ON TABLE reading_room IS 'Rooms available for booking';
COMMENT ON TABLE borrow_sessions IS 'Book borrowing sessions';
COMMENT ON TABLE book_borrow_detail IS 'Details of individual books in borrowing sessions';
COMMENT ON TABLE room_booking IS 'Room booking records';
COMMENT ON TABLE bill IS 'Bills for fines and fees';
COMMENT ON TABLE bill_detail IS 'Individual line items in bills';