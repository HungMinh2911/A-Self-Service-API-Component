
# A-Self-Service-API-Component
# Self Service API

This is a Spring Boot 3 Java 21 backend application providing self-service API capabilities, integrating with Mifos/Fineract for core banking functionalities.

## Features

- **Authentication & Authorization:** Secure endpoints using Spring Security and JWT.
- **Account Management:** API endpoints for handling user accounts.
- **Transactions:** Initiation and management of financial transactions.
- **Smart OTP (TOTP):** Enhanced security with Time-Based One-Time Passwords for transaction verification.
- **Fineract Integration:** Dedicated client to communicate with a Fineract instance.
- **Token Blacklisting:** Mechanism to invalidate JWT tokens upon logout or token expiration.

## Tech Stack

- **Java:** 21
- **Framework:** Spring Boot (Web, Data JPA, Security, Validation)
- **Database:** MySQL
- **Mapping:** MapStruct
- **Boilerplate Reduction:** Lombok
- **Security / JWT:** Nimbus JOSE JWT
- **Smart OTP:** Sam Stevens TOTP Library
- **Build Tool:** Maven

## Configuration

The application is configured via `src/main/resources/application.yaml`.

### Database Configuration
Connecting to a local MySQL instance on port 3307. Update `application.yaml` as needed


### Fineract Client Configuration
Provides properties to configure connection to a Fineract backend



## Running the Application

Ensure you have a MySQL server running according to the data source configuration above.

You can run the application directly using Maven:



Or you can package and run it as a JAR:


The server will start on default port `8080` with the context path `/self_service`.

## Project Structure

src/main/java/com/Self_Service/Self_Service/
├── client/        # Fineract HTTP client integration
├── config/        # Spring configuration files (Security, MapStruct, etc.)
├── controller/    # REST API Endpoints (Account, Authentication, Transaction)
├── dto/           # Data Transfer Objects
├── exception/     # Global and custom exception handling
└── service/       # Business logic (Auth, SmartOTP, Accounts, Blacklist)

