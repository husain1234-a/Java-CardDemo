# CardDemo Java Modernization

Modern Java Spring Boot implementation of the CardDemo mainframe application.

## Overview
This application modernizes the COBOL/CICS CardDemo system to Java/Spring Boot while maintaining 100% functional equivalence with the original mainframe logic.

## Architecture
- **Framework**: Spring Boot 3.x
- **Database**: H2 (development) / PostgreSQL (production)
- **Batch Processing**: Spring Batch
- **Security**: Spring Security
- **API**: REST endpoints

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Running the Application
```bash
mvn spring-boot:run
```

### API Endpoints

#### Authentication
- `POST /api/auth/login` - User login (COSGN00C)

#### Menus
- `GET /api/menu/main` - Main menu (COMEN01C)
- `GET /api/menu/admin` - Admin menu (COADM01C)

#### Accounts
- `GET /api/accounts/{accountId}` - View account (COACTVWC)
- `PUT /api/accounts/{accountId}` - Update account (COACTUPC)

#### Cards
- `GET /api/cards` - List cards (COCRDLIC)
- `GET /api/cards/{cardNumber}` - View card (COCRDSLC)
- `PUT /api/cards/{cardNumber}` - Update card (COCRDUPC)

#### Transactions
- `GET /api/transactions` - List transactions (COTRN00C)
- `GET /api/transactions/{transactionId}` - View transaction (COTRN01C)
- `POST /api/transactions` - Add transaction (COTRN02C)

#### Users (Admin)
- `GET /api/users` - List users (COUSR00C)
- `POST /api/users` - Add user (COUSR01C)
- `PUT /api/users/{userId}` - Update user (COUSR02C)
- `DELETE /api/users/{userId}` - Delete user (COUSR03C)

#### Reports & Payments
- `POST /api/reports/generate` - Generate reports (CORPT00C)
- `POST /api/bill-payment` - Process payment (COBIL00C)

#### Batch Jobs
- `POST /api/batch/transaction-processing` - Process transactions (CBTRN02C)
- `POST /api/batch/interest-calculation` - Calculate interest (CBACT04C)

## Testing
```bash
mvn test
```

## Database
The application uses H2 in-memory database for development. Schema and sample data are automatically loaded on startup.

## Mainframe Equivalence
All business logic, validation rules, and error messages maintain exact equivalence with the original COBOL programs.