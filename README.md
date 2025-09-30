
## Visa Challenge API

- RESTful API for secure card management, built with Spring Boot 3, Java 21, and MySQL 8, using JWT authentication and AES-GCM encryption for sensitive data.

## Features

# Authentication

- User registration (/auth/register)

- Login with JWT token generation (/auth/login)

# Cards

- Insert a single card (POST /api/v1/cards/insertOne)

- Insert cards via .txt file

- Query card by full number (GET /api/v1/cards/getCardNumber/{pan})

# Security

- Sensitive data (PAN, CVV, expiry date, holder name) stored with AES-GCM encryption

- PAN hashed for secure lookups

- Luhn validation for card numbers

- JWT authentication with expiration and validation

# Infrastructure

- MySQL 8 database with persistence

- phpMyAdmin for database management via browser

- Docker Compose setup for app + DB + phpMyAdmin

# Quality

- Unit test coverage with JUnit 5 and Jacoco

- Code following SOLID principles

## How to run
1. Prerequisites
   - Docker and Docker Compose installed
   - (Optional) JDK 21 + Gradle, if you want to run locally without Docker

2. Start with Docker Compose
   - docker-compose down -v
   - docker-compose build --no-cache
   - docker-compose up -d

3. Check services
   - App: http://localhost:8080
   - phpMyAdmin: http://localhost:8082

4. Running Tests and Coverage Report
 - To run tests and generate a coverage report, use the following command:
 - ./gradlew clean test jacocoTestReport
 - The coverage report will be generated in build/reports/jacoco/test/html/index.html

5. Test Coverage
 - The project aims for at least 87% test coverage. You can check the coverage report generated in the previous step to see the current coverage percentage.


# .env.example
JWT_SECRET=
JWT_EXP_MINUTES=120
SPRING_DATASOURCE_USERNAME=
SPRING_DATASOURCE_PASSWORD=