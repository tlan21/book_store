# Library Management System API Documentation

## Overview

The Library Management System provides a comprehensive RESTful API for managing all aspects of a library operation, including book management, reader registration, borrowing operations, room bookings, and reporting.

## Base URL
- **Development**: `http://localhost:3000/api`
- **Production**: `https://api.library.com/api`

## Authentication
Currently, the API does not require authentication. In a production environment, you would typically implement JWT or OAuth2 authentication.

## API Endpoints

### 1. Book Management

#### Create a New Book
```http
POST /api/books
Content-Type: application/json

{
  "code": 1001,
  "acquisitionDate": "2024-01-15",
  "status": 1,
  "lifespanMonthsLeft": 180,
  "bookTitleId": 1
}
```

#### Get All Books
```http
GET /api/books?page=0&size=10&status=1&category=Fiction&author=Nguyen Du
```

#### Search Books by Title
```http
GET /api/books/search?title=Truyen Kieu
```

#### Update Book Status
```http
PATCH /api/books/1/status?status=2
```

### 2. Reader Management

#### Register a New Reader
```http
POST /api/readers
Content-Type: application/json

{
  "name": "Nguyen Van An",
  "email": "nguyen.van.an@email.com",
  "phone": "0901234567",
  "address": "123 Nguyen Trai, District 1, Ho Chi Minh City",
  "dateOfBirth": "1990-05-15"
}
```

#### Get Readers with Fines
```http
GET /api/readers/with-fines
```

#### Search Readers by Name
```http
GET /api/readers/search?name=Nguyen
```

### 3. Book Borrowing

#### Borrow Books
```http
POST /api/borrow
Content-Type: application/json

{
  "readerId": 1,
  "librarianId": 1,
  "borrowDate": "2024-01-15",
  "bookIds": [1, 2, 3]
}
```

#### Return Books
```http
POST /api/borrow/return
Content-Type: application/json

{
  "borrowSessionId": 1,
  "returnDate": "2024-01-29",
  "bookIds": [1, 2],
  "librarianId": 1
}
```

#### Get Overdue Books
```http
GET /api/borrow/overdue-books
```

#### Get Books Due Soon
```http
GET /api/borrow/due-soon
```

### 4. Room Booking

#### Book a Reading Room
```http
POST /api/room-bookings
Content-Type: application/json

{
  "readingRoomId": 1,
  "readerId": 1,
  "librarianId": 1,
  "bookingDate": "2024-01-20",
  "startTime": "09:00",
  "endTime": "11:00"
}
```

#### Check Room Availability
```http
GET /api/room-bookings/rooms/1/availability?date=2024-01-20&startTime=09:00&endTime=11:00
```

### 5. Statistics and Reports

#### Get Library Overview
```http
GET /api/statistics/overview
```

#### Get Popular Books Report
```http
GET /api/statistics/books/popular?limit=10
```

#### Get Readers with Highest Fines
```http
GET /api/statistics/readers/highest-fines?limit=10
```

#### Get Monthly Borrowing Report
```http
GET /api/statistics/borrowing/monthly?startDate=2024-01-01&endDate=2024-12-31
```

## Business Rules

### Borrowing Limits
- Maximum 10 books per borrowing session
- Maximum 50 books per reader at any time
- Book lifespan decreases by 1 month each time borrowed

### Late Fees
Late fees are calculated based on book category:

| Category | Base Fee | Daily Fee |
|----------|----------|-----------|
| Fiction | 100,000đ | 10,000đ |
| Reference | 200,000đ | 30,000đ |
| Science | 150,000đ | 20,000đ |
| History | 120,000đ | 15,000đ |
| Technology | 180,000đ | 25,000đ |
| Children | 80,000đ | 8,000đ |

### Book Lifespan
- Fiction: 15 years
- Reference: 10 years
- Science: 12 years
- History: 20 years
- Technology: 8 years
- Children: 10 years

## Response Format

All API responses follow a consistent format:

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {
    // Response data
  },
  "errors": null,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/books"
}
```

### Error Response Example
```json
{
  "success": false,
  "message": "Validation failed",
  "data": null,
  "errors": [
    "name: Reader name is required",
    "email: Email should be valid"
  ],
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/readers"
}
```

## Status Codes

- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

## Book Status Codes

| Status | Description |
|--------|-------------|
| 1 | Available |
| 2 | Borrowed |
| 3 | Damaged |
| 4 | Lost |
| 5 | Expired |

## Service Types (Bill Details)

| Type | Description |
|------|-------------|
| 1 | Late Fee |
| 2 | Room Booking |
| 3 | Book Damage |
| 4 | Membership Fee |
| 5 | Other |

## Examples

### Complete Borrowing Flow

1. **Check Reader Eligibility**
```http
GET /api/readers/1/can-borrow-more
```

2. **Check Book Availability**
```http
GET /api/books/1/availability
```

3. **Borrow Books**
```http
POST /api/borrow
{
  "readerId": 1,
  "librarianId": 1,
  "borrowDate": "2024-01-15",
  "bookIds": [1, 2, 3]
}
```

4. **Return Books (with late fee calculation)**
```http
POST /api/borrow/return
{
  "borrowSessionId": 1,
  "returnDate": "2024-02-05",
  "bookIds": [1, 2, 3],
  "librarianId": 1
}
```

### Room Booking Flow

1. **Check Available Rooms**
```http
GET /api/room-bookings/available-rooms?date=2024-01-20&startTime=09:00&endTime=11:00
```

2. **Book Room**
```http
POST /api/room-bookings
{
  "readingRoomId": 1,
  "readerId": 1,
  "librarianId": 1,
  "bookingDate": "2024-01-20",
  "startTime": "09:00",
  "endTime": "11:00"
}
```

## Database Schema

The system uses PostgreSQL with the following main tables:
- `author` - Book authors
- `book_categories` - Book categories with fee rules
- `book_titles` - Book titles/editions
- `book` - Individual book copies
- `reader` - Library members
- `librarian` - Library staff
- `borrow_sessions` - Borrowing sessions
- `book_borrow_detail` - Individual book borrow details
- `reading_room` - Available rooms
- `room_booking` - Room reservations
- `bill` - Bills for fines and fees
- `bill_detail` - Bill line items

## Swagger Documentation

Interactive API documentation is available at:
- **Development**: `http://localhost:8080/swagger-ui.html`
- **Production**: `https://api.library.com/swagger-ui.html`

## Support

For API support and questions, contact:
- Email: support@library.com
- Documentation: This file
- Interactive Testing: Swagger UI