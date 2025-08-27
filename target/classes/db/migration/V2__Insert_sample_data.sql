-- Migration script to insert sample data for Library Management System
-- Version: V2__Insert_sample_data.sql

-- Insert Book Categories
INSERT INTO book_categories (id, name, description, default_lifespan_years, late_fee_base, late_fee_per_day) VALUES
(1, 'Fiction', 'Novels, short stories, and fictional works', '15', '100000', '10000'),
(2, 'Reference', 'Reference books, encyclopedias, dictionaries', '10', '200000', '30000'),
(3, 'Science', 'Scientific books and research materials', '12', '150000', '20000'),
(4, 'History', 'Historical books and biographies', '20', '120000', '15000'),
(5, 'Technology', 'Computer science and technology books', '8', '180000', '25000'),
(6, 'Children', 'Children books and educational materials', '10', '80000', '8000');

-- Reset sequence for book_categories table
SELECT setval('book_categories_id_seq', (SELECT MAX(id) FROM book_categories));

-- Insert Authors
INSERT INTO author (id, name, bio, birth_date, nationality) VALUES
(1, 'Nguyen Du', 'Vietnamese poet and author of The Tale of Kieu', '1765-01-03', 'Vietnamese'),
(2, 'Tran Duc Thao', 'Vietnamese philosopher and writer', '1917-09-26', 'Vietnamese'),
(3, 'Pham Thi Hoai', 'Contemporary Vietnamese novelist', '1960-04-15', 'Vietnamese'),
(4, 'Nguyen Nhat Anh', 'Popular Vietnamese children''s author', '1955-05-07', 'Vietnamese'),
(5, 'Doan Gioi', 'Vietnamese science fiction writer', '1925-03-12', 'Vietnamese'),
(6, 'Le Luu', 'Vietnamese war literature author', '1942-11-20', 'Vietnamese'),
(7, 'Bao Ninh', 'Vietnamese novelist, The Sorrow of War author', '1952-10-18', 'Vietnamese'),
(8, 'Duong Thu Huong', 'Vietnamese novelist and political activist', '1947-01-17', 'Vietnamese'),
(9, 'Nguyen Huy Thiep', 'Vietnamese short story writer', '1950-04-29', 'Vietnamese'),
(10, 'Ho Anh Thai', 'Contemporary Vietnamese novelist', '1960-02-10', 'Vietnamese');

-- Reset sequence for author table
SELECT setval('author_id_seq', (SELECT MAX(id) FROM author));

-- Insert Book Titles
INSERT INTO book_titles (id, title, publisher, publish_year, description, authorid, book_categoriesid) VALUES
(1, 'Truyen Kieu', 'Kim Dong Publishing', '2020', 'Classic Vietnamese epic poem', 1, 1),
(2, 'Phenomenology and Dialectical Materialism', 'Tri Thuc Publishing', '2018', 'Philosophy and dialectical materialism', 2, 2),
(3, 'Crystal Messenger', 'Tre Publishing', '2019', 'Contemporary Vietnamese novel', 3, 1),
(4, 'Mat Biec', 'Tre Publishing', '2021', 'Popular youth novel', 4, 1),
(5, 'Space Journey', 'Science Publishing', '2020', 'Science fiction adventure', 5, 3),
(6, 'War and Peace in Vietnam', 'Military Publishing', '2019', 'Historical war account', 6, 4),
(7, 'The Sorrow of War', 'Writers Association Publishing', '2020', 'Vietnam War novel', 7, 1),
(8, 'Paradise of the Blind', 'Women Publishing', '2018', 'Social criticism novel', 8, 1),
(9, 'The General Retires', 'Literature Publishing', '2019', 'Post-war social commentary', 9, 1),
(10, 'Behind the Red Mist', 'Tre Publishing', '2021', 'Contemporary social novel', 10, 1),
(11, 'Vietnamese History Encyclopedia', 'Education Publishing', '2020', 'Comprehensive Vietnamese history', 6, 2),
(12, 'Computer Programming Fundamentals', 'Science & Technology Publishing', '2021', 'Programming basics and algorithms', 5, 5),
(13, 'Children''s Folk Tales', 'Kim Dong Publishing', '2020', 'Traditional Vietnamese folk stories', 4, 6),
(14, 'Modern Physics Principles', 'Education Publishing', '2019', 'University level physics textbook', 5, 3),
(15, 'Vietnamese Literature History', 'Literature Publishing', '2020', 'Complete history of Vietnamese literature', 2, 2);

-- Reset sequence for book_titles table
SELECT setval('book_titles_id_seq', (SELECT MAX(id) FROM book_titles));

-- Insert Book Shelves
INSERT INTO book_shelves (code, location, book_categoriesid, book_categoriesid2) VALUES
(101, 1, 1, 1), -- Fiction shelf
(102, 1, 1, 1), -- Fiction shelf 2
(201, 2, 2, 2), -- Reference shelf
(202, 2, 2, 2), -- Reference shelf 2
(301, 3, 3, 3), -- Science shelf
(401, 4, 4, 4), -- History shelf
(501, 5, 5, 5), -- Technology shelf
(601, 6, 6, 6); -- Children shelf

-- Insert Books (multiple copies of each title)
INSERT INTO book (id, code, acquisition_date, status, lifespan_months_left, book_titleid) VALUES
-- Truyen Kieu copies
(1, 1001, '2020-01-15', 1, 180, 1),
(2, 1002, '2020-01-15', 1, 180, 1),
(3, 1003, '2020-01-15', 2, 180, 1), -- Borrowed
-- Phenomenology copies
(4, 2001, '2018-06-20', 1, 120, 2),
(5, 2002, '2018-06-20', 1, 120, 2),
-- Crystal Messenger copies
(6, 1004, '2019-03-10', 1, 168, 3),
(7, 1005, '2019-03-10', 1, 168, 3),
(8, 1006, '2019-03-10', 2, 168, 3), -- Borrowed
-- Mat Biec copies
(9, 1007, '2021-01-05', 1, 179, 4),
(10, 1008, '2021-01-05', 2, 179, 4), -- Borrowed
(11, 1009, '2021-01-05', 1, 179, 4),
-- Science books
(12, 3001, '2020-08-15', 1, 144, 5),
(13, 3002, '2020-08-15', 1, 144, 5),
-- History books
(14, 4001, '2019-09-20', 1, 240, 6),
(15, 4002, '2019-09-20', 1, 240, 6),
-- War novels
(16, 1010, '2020-05-12', 1, 180, 7),
(17, 1011, '2020-05-12', 2, 180, 7), -- Borrowed
-- Other titles
(18, 1012, '2018-11-08', 1, 180, 8),
(19, 1013, '2019-07-14', 1, 180, 9),
(20, 1014, '2021-02-18', 1, 180, 10),
(21, 2003, '2020-10-25', 1, 120, 11), -- Encyclopedia
(22, 5001, '2021-03-30', 1, 96, 12), -- Programming book
(23, 6001, '2020-12-05', 1, 120, 13), -- Children's book
(24, 3003, '2019-04-18', 1, 144, 14), -- Physics book
(25, 2004, '2020-08-22', 1, 120, 15); -- Literature history

-- Reset sequence for book table
SELECT setval('book_id_seq', (SELECT MAX(id) FROM book));

-- Insert Readers
INSERT INTO reader (name, email, phone, address, date_of_birth, registration_date, total_fines) VALUES
('Tran Van An', 'tran.van.an@email.com', '0901234567', '123 Nguyen Trai, District 1, Ho Chi Minh City', '1990-05-15', '2021-01-10', 0),
('Le Thi Bich', 'le.thi.bich@email.com', '0912345678', '456 Le Loi, District 3, Ho Chi Minh City', '1988-08-22', '2021-01-15', 50000),
('Pham Minh Duc', 'pham.minh.duc@email.com', '0923456789', '789 Tran Hung Dao, District 5, Ho Chi Minh City', '1995-12-03', '2021-02-01', 0),
('Nguyen Thi Em', 'nguyen.thi.em@email.com', '0934567890', '321 Vo Van Tan, District 3, Ho Chi Minh City', '1992-03-18', '2021-02-10', 120000),
('Hoang Van Phong', 'hoang.van.phong@email.com', '0945678901', '654 Hai Ba Trung, District 1, Ho Chi Minh City', '1987-11-25', '2021-02-20', 0),
('Vu Thi Giang', 'vu.thi.giang@email.com', '0956789012', '987 Nguyen Hue, District 1, Ho Chi Minh City', '1993-07-08', '2021-03-01', 80000),
('Do Minh Hai', 'do.minh.hai@email.com', '0967890123', '147 Dong Khoi, District 1, Ho Chi Minh City', '1991-09-14', '2021-03-10', 0),
('Bui Thi Yen', 'bui.thi.yen@email.com', '0978901234', '258 Pasteur, District 3, Ho Chi Minh City', '1989-01-30', '2021-03-15', 200000),
('Dang Van Khanh', 'dang.van.khanh@email.com', '0989012345', '369 Cach Mang Thang 8, District 3, Ho Chi Minh City', '1994-06-12', '2021-04-01', 0),
('Ngo Thi Lan', 'ngo.thi.lan@email.com', '0990123456', '741 Nguyen Thi Minh Khai, District 1, Ho Chi Minh City', '1990-10-05', '2021-04-10', 15000);

-- Insert Librarians
INSERT INTO librarian (name, email, phone) VALUES
('Nguyen Van Minh', 'nguyen.van.minh@library.edu.vn', '0281234567'),
('Tran Thi Lan Anh', 'tran.thi.lan.anh@library.edu.vn', '0282345678'),
('Le Van Duc', 'le.van.duc@library.edu.vn', '0283456789'),
('Pham Thi Hong', 'pham.thi.hong@library.edu.vn', '0284567890'),
('Vo Van Toan', 'vo.van.toan@library.edu.vn', '0285678901');

-- Insert Reading Rooms
INSERT INTO reading_room (name, location, capacity, hourly_rate, status) VALUES
('Study Room A1', 'First Floor, East Wing', 4, 50000.00, 'AVAILABLE'),
('Study Room A2', 'First Floor, East Wing', 6, 75000.00, 'AVAILABLE'),
('Study Room B1', 'Second Floor, West Wing', 8, 100000.00, 'AVAILABLE'),
('Study Room B2', 'Second Floor, West Wing', 10, 125000.00, 'OCCUPIED'),
('Conference Room C1', 'Third Floor, Center', 20, 200000.00, 'AVAILABLE'),
('Group Study Room D1', 'First Floor, West Wing', 12, 150000.00, 'AVAILABLE'),
('Silent Study Room E1', 'Second Floor, East Wing', 2, 40000.00, 'MAINTENANCE'),
('Research Room F1', 'Third Floor, East Wing', 6, 80000.00, 'AVAILABLE');

-- Insert Bills
INSERT INTO bill (id, create_at, status, discount_amount, paid_at, note) VALUES
(1, '2021-06-01', 'PAID', 0, 50000, 'Late fee for overdue books'),
(2, '2021-06-15', 'PENDING', 10000, 0, 'Late fee with 10% discount'),
(3, '2021-07-01', 'PAID', 0, 120000, 'Multiple late fees'),
(4, '2021-07-10', 'PARTIALLY_PAID', 0, 50000, 'Partial payment on late fees'),
(5, '2021-08-01', 'PAID', 5000, 75000, 'Room booking fee with student discount');

-- Reset sequence for bill table
SELECT setval('bill_id_seq', (SELECT MAX(id) FROM bill));

-- Insert Bill Details
INSERT INTO bill_detail (billid, service_type, description, created_at, price) VALUES
(1, 1, 'Late fee for Fiction book - 5 days overdue', '2021-06-01', 50000.00),
(2, 1, 'Late fee for Reference book - 4 days overdue', '2021-06-15', 120000.00),
(3, 1, 'Late fee for Fiction book - 12 days overdue', '2021-07-01', 120000.00),
(4, 1, 'Late fee for Reference book - 2 days overdue', '2021-07-10', 200000.00),
(5, 2, 'Room booking fee for Study Room A2 - 2 hours', '2021-08-01', 150000.00);

-- Insert Borrow Sessions (Historical data for 3 months)
INSERT INTO borrow_sessions (readerid, librarianid, borrow_date, due_date, return_date, total_books, total_fine) VALUES
-- June 2021 sessions
(1, 1, '2021-06-01', '2021-06-15', '2021-06-20', 2, 50000), -- Returned late
(2, 2, '2021-06-05', '2021-06-19', '2021-06-18', 1, 0), -- Returned on time
(3, 1, '2021-06-10', '2021-06-24', '2021-06-23', 3, 0), -- Returned on time
(4, 3, '2021-06-15', '2021-06-29', '2021-07-03', 1, 120000), -- Returned late
(5, 2, '2021-06-20', '2021-07-04', '2021-07-02', 2, 0), -- Returned on time

-- July 2021 sessions
(6, 4, '2021-07-01', '2021-07-15', '2021-07-27', 2, 120000), -- Returned late
(7, 1, '2021-07-05', '2021-07-19', '2021-07-18', 1, 0), -- Returned on time
(8, 5, '2021-07-10', '2021-07-24', '2021-07-26', 3, 200000), -- Returned late
(9, 2, '2021-07-15', '2021-07-29', '2021-07-28', 1, 0), -- Returned on time
(10, 3, '2021-07-20', '2021-08-03', '2021-08-02', 2, 0), -- Returned on time

-- August 2021 sessions (some still active)
(1, 1, '2021-08-01', '2021-08-15', NULL, 1, 0), -- Still borrowed
(3, 2, '2021-08-05', '2021-08-19', NULL, 2, 0), -- Still borrowed
(4, 4, '2021-08-10', '2021-08-24', NULL, 1, 0), -- Still borrowed
(6, 5, '2021-08-15', '2021-08-29', NULL, 1, 0), -- Still borrowed
(8, 1, '2021-08-20', '2021-09-03', NULL, 2, 0); -- Still borrowed

-- Insert Book Borrow Details
INSERT INTO book_borrow_detail (bookid, borrow_sessionsid, bill_detailid, book_titleid, due_date, fine_amount) VALUES
-- June sessions details
(3, 1, 1, 1, '2021-06-15', 50000), -- Late return (book ID 3 = code 1003)
(8, 1, 1, 3, '2021-06-15', 0), -- book ID 8 = code 1006
(10, 2, 1, 4, '2021-06-19', 0), -- book ID 10 = code 1008
(11, 3, 1, 4, '2021-06-24', 0), -- book ID 11 = code 1009
(17, 4, 2, 7, '2021-06-29', 120000), -- Late return (book ID 17 = code 1011)

-- July sessions details  
(4, 5, 1, 2, '2021-07-04', 0), -- book ID 4 = code 2001
(12, 6, 3, 5, '2021-07-15', 120000), -- Late return (book ID 12 = code 3001)
(14, 7, 1, 6, '2021-07-19', 0), -- book ID 14 = code 4001
(18, 8, 4, 8, '2021-07-24', 200000), -- Late return (book ID 18 = code 1012)

-- August sessions details (currently borrowed)
(9, 11, 1, 4, '2021-08-15', 0), -- Currently borrowed (book ID 9 = code 1007)
(13, 12, 1, 5, '2021-08-19', 0), -- Currently borrowed (book ID 13 = code 3002)
(15, 13, 1, 6, '2021-08-24', 0), -- Currently borrowed (book ID 15 = code 4002)
(23, 14, 1, 13, '2021-08-29', 0), -- Currently borrowed (book ID 23 = code 6001)
(22, 15, 1, 12, '2021-09-03', 0); -- Currently borrowed (book ID 22 = code 5001)

-- Insert Room Bookings
INSERT INTO room_booking (librarianid, readerid, booking_date, start_time, end_time, total_fee, status, reading_roomid) VALUES
(1, 1, '2021-06-15', '09:00:00', '11:00:00', 100000.00, 'COMPLETED', 1),
(2, 3, '2021-06-20', '14:00:00', '16:00:00', 150000.00, 'COMPLETED', 2),
(3, 5, '2021-07-05', '10:00:00', '14:00:00', 400000.00, 'COMPLETED', 3),
(1, 7, '2021-07-15', '13:00:00', '15:00:00', 100000.00, 'COMPLETED', 1),
(4, 9, '2021-08-01', '09:00:00', '12:00:00', 225000.00, 'COMPLETED', 2),
(2, 2, '2021-08-10', '15:00:00', '17:00:00', 100000.00, 'CONFIRMED', 1), -- Future booking
(5, 4, '2021-08-25', '10:00:00', '13:00:00', 300000.00, 'CONFIRMED', 3); -- Future booking

-- Insert Room Booking Records
INSERT INTO room_booking_record (reading_roomid, room_bookingid, bill_detailid) VALUES
(1, 1, 5),
(2, 2, 5),
(3, 3, 5),
(1, 4, 5),
(2, 5, 5),
(1, 6, 5),
(3, 7, 5);