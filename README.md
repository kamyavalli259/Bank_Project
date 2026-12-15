# Banking Management System

## Project Overview

A console-based Banking Management System developed using Core Java, JDBC, and MySQL. The application allows users to manage customers, bank accounts, and financial transactions.

## Features

- Customer registration
- Savings and current account creation
- Customer details retrieval
- Money deposits and withdrawals
- Account balance inquiries
- Fund transfers between accounts
- Transaction history with filtering and summaries
- Input validation and custom exception handling
- Minimum balance enforcement
- Database transaction management using commit and rollback

## Technologies Used

- Java 8
- MySQL
- JDBC
- Maven
- JUnit 5
- JaCoCo
- SLF4J and Logback
- Git and GitHub

## Java Concepts Implemented

- Encapsulation
- Inheritance
- Abstraction
- Runtime polymorphism
- Collections Framework
- Lambda expressions
- Stream API
- Exception handling
- BigDecimal for monetary calculations

## Project Structure

- `com.banking` – Main application and abstract banking operations
- `com.banking.model` – Customer, account, and transaction models
- `com.banking.operations` – Banking business logic
- `com.banking.database` – Database connectivity
- `com.banking.exception` – Custom exceptions
- `com.banking.utility` – Input validation
- `src/test/java` – JUnit tests
- `src/main/resources` – Logging configuration

## Database Configuration

The application uses a MySQL database named `BankingManagement`.

Configure the following environment variables before running the application:

- `BANKING_DB_USERNAME`
- `BANKING_DB_PASSWORD`

Database credentials are not hardcoded in the application.

## Business Rules

- Savings accounts require a minimum balance of $100.
- Current accounts require a minimum balance of $0.
- Deposits, withdrawals, and transfers must use valid positive amounts.
- Withdrawals and transfers must maintain the required minimum balance.
- Transfers between the same account are not permitted.

## Testing and Code Coverage

JUnit 5 is used for unit and database integration testing without Mockito.

Database integration tests that modify records use a separate database named `BankingManagementTest`.

Run the following Maven command to execute tests and generate the coverage report:

```bash
mvn clean verify
```

The project achieved over 90% JaCoCo instruction coverage.

The coverage report is available at:

`target/site/jacoco/index.html`

## Logging

Application activities, warnings, and errors are recorded using SLF4J and Logback.

Log file: `logs/banking.log`

## Author

Kamyavalli Mopidevi