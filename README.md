# Library Management System

A comprehensive library management system built with Spring Boot and PostgreSQL, implementing object-oriented design principles and providing complete functionality for managing books, readers, borrowing operations, and room bookings.

## Features

### 📚 Core Library Management
- **Book Management**: Add, update, search, and track book lifecycle
- **Reader Management**: Register members, track borrowing history and fines
- **Author & Category Management**: Organize books by authors and categories
- **Book Shelf Management**: Track physical book locations

### 🔄 Borrowing System
- **Smart Borrowing**: Maximum 10 books per session, 50 books per reader
- **Automatic Fine Calculation**: Category-based late fees
- **Lifespan Tracking**: Books age with each borrowing
- **Due Date Management**: Flexible due dates based on book categories

### 🏢 Room Booking
- **Reading Room Reservations**: Book study rooms for individuals or groups
- **Availability Checking**: Real-time room availability
- **Billing Integration**: Automatic fee calculation for room usage

### 📊 Comprehensive Reporting
- **Statistical Reports**: Library usage, popular books, reader activity
- **Financial Reports**: Fine collection, room booking revenue
- **Overdue Tracking**: Books and readers with outstanding items
- **Trend Analysis**: Monthly borrowing patterns

### 🔧 Technical Features
- **RESTful API**: Complete REST API with Swagger documentation
- **Database Migrations**: Flyway-managed schema versioning
- **Validation**: Comprehensive input validation and error handling
- **Object-Oriented Design**: Clean architecture with service layers

## Technology Stack

- **Backend**: Spring Boot 3.2.0, Java 17
- **Database**: PostgreSQL (Production), H2 (Testing)
- **API Documentation**: Swagger/OpenAPI 3
- **Build Tool**: Maven
- **Migration**: Flyway
- **Testing**: JUnit 5, Spring Boot Test

## Database Design

The system implements a well-normalized database schema with the following entities:

- **Author**: Book authors with biographical information
- **BookCategories**: Book categories with fee rules and lifespan settings
- **BookTitle**: Book titles/editions with metadata
- **Book**: Individual book copies with status tracking
- **Reader**: Library members with contact and fine information
- **Librarian**: Library staff members
- **BorrowSessions**: Borrowing transactions
- **BookBorrowDetail**: Individual book borrowing details
- **ReadingRoom**: Available study rooms
- **RoomBooking**: Room reservation records
- **Bill/BillDetail**: Financial transactions

## Setup Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher

### Database Setup

1. **Install PostgreSQL** and create a database:
```sql
CREATE DATABASE book_store;
CREATE USER postgres WITH PASSWORD '123456';
GRANT ALL PRIVILEGES ON DATABASE book_store TO postgres;
```

2. **Configure Database Connection** (already configured in `application.properties`):
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/book_store
spring.datasource.username=postgres
spring.datasource.password=123456
```

### Application Setup

1. **Clone or extract the project** to your desired directory

2. **Build the application**:
```bash
cd java_mvc
mvn clean install
```

3. **Run database migrations**:
```bash
mvn flyway:migrate
```

4. **Start the application**:
```bash
mvn spring-boot:run 
or $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"; mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Accessing the Application

- **API Base URL**: `http://localhost:3000/api`
- **Swagger UI**: `http://localhost:3000/swagger-ui.html`
- **API Documentation**: `http://localhost:3000/api-docs`

## Business Rules

### Borrowing Rules
- **Session Limit**: Maximum 10 books per borrowing session
- **Reader Limit**: Maximum 50 books per reader at any time
- **Lifespan Impact**: Each borrowing reduces book lifespan by 1 month
- **Due Dates**: Calculated based on book category (7-21 days)

### Late Fee Structure
| Category | Base Fee | Daily Fee |
|----------|----------|-----------|
| Fiction | 100,000đ | 10,000đ |
| Reference | 200,000đ | 30,000đ |
| Science | 150,000đ | 20,000đ |
| History | 120,000đ | 15,000đ |
| Technology | 180,000đ | 25,000đ |
| Children | 80,000đ | 8,000đ |

### Book Lifespan Rules
| Category | Default Lifespan |
|----------|------------------|
| Fiction | 15 years |
| Reference | 10 years |
| Science | 12 years |
| History | 20 years |
| Technology | 8 years |
| Children | 10 years |

## API Usage Examples

### 1. Register a New Reader
```bash
curl -X POST http://localhost:3000/api/readers \\
  -H "Content-Type: application/json" \\
  -d '{
    "name": "Nguyen Van An",
    "email": "nguyen.van.an@email.com",
    "phone": "0901234567",
    "address": "123 Nguyen Trai, District 1, Ho Chi Minh City",
    "dateOfBirth": "1990-05-15"
  }'
```

### 2. Borrow Books
```bash
curl -X POST http://localhost:3000/api/borrow \\
  -H "Content-Type: application/json" \\
  -d '{
    "readerId": 1,
    "librarianId": 1,
    "borrowDate": "2024-01-15",
    "bookIds": [1, 2, 3]
  }'
```

### 3. Return Books
```bash
curl -X POST http://localhost:3000/api/borrow/return \\
  -H "Content-Type: application/json" \\
  -d '{
    "borrowSessionId": 1,
    "returnDate": "2024-01-29",
    "bookIds": [1, 2, 3],
    "librarianId": 1
  }'
```

### 4. Get Overdue Books
```bash
curl http://localhost:3000/api/borrow/overdue-books
```

### 5. Get Library Statistics
```bash
curl http://localhost:3000/api/statistics/overview
```

## Sample Data

The system comes with comprehensive sample data including:

- **6 Book Categories** with different fee structures
- **10 Authors** (Vietnamese authors)
- **15 Book Titles** across various categories
- **20+ Individual Book Copies**
- **10 Readers** with varied profiles
- **5 Librarians**
- **8 Reading Rooms** with different capacities
- **3 Months of Historical Data** including:
  - 15+ Borrowing sessions
  - Room bookings
  - Fine calculations
  - Overdue scenarios

## Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Test with Sample Data
The application includes comprehensive sample data that demonstrates:
- Various borrowing scenarios
- Overdue books with calculated fines
- Room booking examples
- Statistical reporting data

## Project Structure

```
src/
├── main/
│   ├── java/com/library/management/
│   │   ├── controller/          # REST Controllers
│   │   ├── service/             # Business Logic
│   │   ├── repository/          # Data Access Layer
│   │   ├── entity/              # JPA Entities
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── config/              # Configuration Classes
│   │   └── exception/           # Exception Handling
│   └── resources/
│       ├── db/migration/        # Flyway Migration Scripts
│       └── application.properties
├── test/
│   ├── java/                    # Test Classes
│   └── resources/
│       └── application-test.properties
└── target/                      # Build Output
```

## Architecture

The application follows a layered architecture:

1. **Controller Layer**: REST endpoints with Swagger documentation
2. **Service Layer**: Business logic and transaction management
3. **Repository Layer**: Data access with custom queries
4. **Entity Layer**: JPA entities with relationships
5. **DTO Layer**: Data transfer objects for API communication

## Development Guidelines

### Code Style
- Follow Java naming conventions
- Use Lombok to reduce boilerplate code
- Implement proper validation using Bean Validation
- Write comprehensive JavaDoc comments

### Database
- Use Flyway for all schema changes
- Follow naming conventions for tables and columns
- Implement proper foreign key relationships
- Add appropriate indexes for performance

### API Design
- Follow RESTful principles
- Use consistent response formats
- Implement proper HTTP status codes
- Provide comprehensive Swagger documentation

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Verify PostgreSQL is running
   - Check database credentials in `application.properties`
   - Ensure database `book_store` exists

2. **Application Won't Start**
   - Check Java version (requires Java 17+)
   - Verify Maven dependencies are downloaded
   - Check for port conflicts (default port 8080)

3. **Migration Errors**
   - Ensure database is empty for first run
   - Check Flyway migration scripts for syntax errors
   - Verify database user has necessary privileges

### Getting Help

- Check the Swagger UI for API documentation
- Review the sample data in migration scripts
- Examine the comprehensive test cases
- Refer to the API documentation file

## Contributing

1. Follow the established code structure
2. Add appropriate tests for new features
3. Update API documentation
4. Ensure all migrations are backward compatible

## License

This project is developed for educational purposes and demonstrates a complete library management system implementation.