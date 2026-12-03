# Banking Transaction Processing System

## PayTabs – Java Internship Assessment

## Project Overview

This project is a simplified banking proof of concept developed
using Java and Spring Boot. It demonstrates core banking
operations, including transaction processing, card validation,
balance management, secure PIN verification and role-based
transaction monitoring.

The application consists of two interconnected systems that
separate transaction routing from banking operations. It also
provides dedicated dashboards for customers and administrators.

## Key Features

- Withdrawal and top-up transaction processing
- Card number validation and range-based routing
- Secure PIN verification using salted SHA-256 hashing
- AES encryption for card storage
- HMAC-based card lookup
- Customer and Super Admin authentication
- Role-based access control using Spring Security
- Customer balance and transaction history
- Administrator transaction monitoring and analytics
- Transaction search and filtering
- Responsive web interface
- In-memory database for demonstration purposes

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| Backend Framework | Spring Boot 3.3.5 |
| Security | Spring Security |
| Frontend | Thymeleaf, HTML, CSS, JavaScript |
| Database | H2 |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Apache Maven |
| Communication | REST APIs |
| Development Environment | Visual Studio Code |

## System Architecture

```text
             Customer / Super Admin
                       |
                       v
              Web Banking Portal
                       |
                       v
          System 1 - Gateway (8080)
          - Request validation
          - Card range validation
          - Authentication
          - Role-based dashboards
                       |
                 REST API
                       |
                       v
        System 2 - Processor (8081)
          - Card verification
          - PIN authentication
          - Balance validation
          - Transaction processing
          - Transaction records
                       |
                       v
               H2 Database
```

## System 1 - Transaction Gateway

System 1 receives transaction requests and performs initial
validation before forwarding supported transactions to System 2.

Responsibilities:

- Validate required transaction fields.
- Ensure the transaction amount is positive.
- Accept withdrawal and top-up transaction types.
- Route cards beginning with the digit 4.
- Decline unsupported card ranges.
- Provide customer and administrator interfaces.
- Manage authentication and role-based access.

## System 2 - Transaction Processor

System 2 handles the core banking operations.

Responsibilities:

- Verify whether a card exists.
- Authenticate the provided PIN.
- Check available account balance.
- Process withdrawals and top-ups.
- Update account balances.
- Maintain transaction records.
- Return transaction success or decline responses.

## Project Structure

```text
banking-poc/
|
|-- system1/
|   |-- src/
|   |   |-- main/
|   |       |-- java/
|   |       |-- resources/
|   |           |-- templates/
|   |           |-- static/
|   |           |-- application.properties
|   |-- pom.xml
|
|-- system2/
|   |-- src/
|   |   |-- main/
|   |       |-- java/
|   |       |-- resources/
|   |           |-- application.properties
|   |-- pom.xml
|
|-- pom.xml
|-- .gitignore
|-- README.md
```

## Prerequisites

Before running the application, ensure that the following
software is installed:

- Java JDK 17 or later
- Apache Maven
- Git (optional)
- A modern web browser

The application was developed and tested using Java 21
on Windows 11.

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/anusreepradeep0304-ship-it/paytabs-java-banking-poc.git
cd paytabs-java-banking-poc
```

Alternatively, download the repository as a ZIP file and
extract it.

### 2. Build the Application

Run the following command from the root project directory:

```bash
mvn clean install
```

This builds both System 1 and System 2.

### 3. Configure the Administrator Password

The administrator password is not stored directly in the
source code.

Generate a BCrypt hash for a password of your choice using
Spring Security's BCryptPasswordEncoder.

On Windows PowerShell, the following commands can be used
after completing the Maven build.

```powershell
$crypto = Get-ChildItem "$env:USERPROFILE\.m2\repository\org\springframework\security\spring-security-crypto" -Recurse -Filter "spring-security-crypto-*.jar" | Select-Object -Last 1

$logging = Get-ChildItem "$env:USERPROFILE\.m2\repository\org\springframework\spring-jcl" -Recurse -Filter "spring-jcl-*.jar" | Select-Object -Last 1
```

Create a temporary Java file named GenerateHash.java:

```java
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerateHash {
    public static void main(String[] args) {
        char[] password = System.console()
            .readPassword("Enter admin password: ");

        BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

        System.out.println(
            encoder.encode(java.nio.CharBuffer.wrap(password))
        );

        java.util.Arrays.fill(password, '\0');
    }
}
```

Run the file from its containing directory:

```powershell
java -cp "$($crypto.FullName);$($logging.FullName)" GenerateHash.java
```

Copy the generated hash and configure it in PowerShell:

```powershell
$env:ADMIN_PASSWORD_HASH = 'YOUR_GENERATED_BCRYPT_HASH'
```

Keep this terminal open when starting System 1.

The administrator username is admin.

### 4. Start System 2

Open a terminal in the root project directory:

```bash
java -jar system2/target/system2-1.0.0.jar
```

System 2 runs on port 8081.

### 5. Start System 1

In the terminal containing the administrator password hash,
run the following command from the root project directory:

```bash
java -jar system1/target/system1-1.0.0.jar
```

System 1 runs on port 8080.

Both services must remain running.

### 6. Access the Application

Open the following URL in a web browser:

http://localhost:8080/login

## Demo Login Credentials

The application contains two simulated customer accounts
for testing.

| Account | Login ID | PIN | Initial Balance |
|---|---|---|---:|
| Customer One | 4111111111111111 | 1234 | 5000.00 |
| Customer Two | 4222222222222222 | 4321 | 2500.00 |
| Super Admin | admin | Configured password | N/A |

All customer credentials are fictional demonstration data.

## Customer Dashboard

The customer dashboard allows authenticated customers to:

- View their current account balance.
- View masked card details.
- Perform top-up transactions.
- Perform withdrawals.
- View their own transaction history.
- Search transaction records.
- Receive transaction success and failure notifications.

## Super Admin Dashboard

The administrator dashboard is designed to provide:

- Transaction monitoring across customer accounts.
- Total transaction count.
- Successful transaction count.
- Declined transaction count.
- Total successful transaction volume.
- Transaction success-rate visualization.
- Transaction search and filtering.

## API Documentation

### Transaction Gateway

Endpoint:

```text
POST http://localhost:8080/transaction
```

Request content type:

```text
application/json
```

### Withdrawal Request

```json
{
  "card_number": "4111111111111111",
  "pin": "1234",
  "amount": 500,
  "type": "withdraw"
}
```

### Top-up Request

```json
{
  "card_number": "4111111111111111",
  "pin": "1234",
  "amount": 1000,
  "type": "topup"
}
```

### Example Using PowerShell

```powershell
$body = @{
    card_number = "4111111111111111"
    pin = "1234"
    amount = 500
    type = "withdraw"
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri "http://localhost:8080/transaction" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body
```

### Example Using cURL

```bash
curl -X POST http://localhost:8080/transaction \
  -H "Content-Type: application/json" \
  -d '{"card_number":"4111111111111111","pin":"1234","amount":500,"type":"withdraw"}'
```

### Example Successful Response

Assuming an initial balance of 5000.00:

```json
{
  "status": "SUCCESS",
  "balance": 4500.00,
  "transactionId": 1
}
```

### Example Declined Response

```json
{
  "status": "DECLINED",
  "reason": "Card range not supported"
}
```

### Internal Processor API

```text
POST http://localhost:8081/process
```

This endpoint is intended for internal communication between
System 1 and System 2.

Requests require the configured X-Internal-Key header.

Other internal endpoints support customer authentication,
account summaries and transaction monitoring.

## Test Cases

| Test Scenario | Expected Result | Verification |
|---|---|---|
| Valid withdrawal | Transaction successful | Passed |
| Valid top-up | Balance increased | Passed |
| Invalid PIN | Transaction declined | Passed |
| Invalid card | Transaction declined | Passed |
| Insufficient balance | Transaction declined | Passed |
| Unsupported card range | Transaction declined | Passed |
| Negative amount | Request rejected | Passed |
| Customer login | Customer dashboard displayed | Passed |
| Customer dashboard top-up | Balance updated | Passed |
| Customer dashboard withdrawal | Balance reduced correctly | Passed |
| Customer account isolation | Separate customer records | Passed |
| Super Admin login | Admin dashboard displayed | Passed |
| Customer-to-admin access | HTTP 403 Forbidden | Passed |
| Admin transaction monitoring | All five processed transactions displayed | Passed |
| Admin dashboard statistics | Correct transaction metrics displayed | Passed |

The backend APIs and web dashboards were manually tested using successful and declined transactions, customer authentication, account isolation, and administrator monitoring.

All scenarios listed above passed during manual testing. Automated tests and comprehensive security testing have not yet been implemented.

## Security Implementation

The application demonstrates the following security measures:

- Salted SHA-256 hashing for customer PIN verification.
- BCrypt hashing for administrator authentication.
- AES encryption for stored card information.
- HMAC-based card lookup.
- Masked card numbers in the user interface.
- Internal API authentication using a shared key.
- Environment-based security configuration.
- Role-based authorization using Spring Security.
- CSRF protection for web forms.
- Session-based authentication.
- Avoidance of sensitive request-body logging.

The default security configuration is intended only for
local demonstration. Deployment requires unique secrets
and additional security controls.

## Known Limitations

- The application uses an in-memory H2 database.
- Account balances and transaction history reset when
  System 2 is restarted.
- Only simulated cards beginning with 4 are supported.
- Transactions rejected at the gateway before reaching
  System 2 are not included in the processor's transaction
  history.
- The application is a proof of concept and is not intended
  for production banking operations.
- Automated testing and full security verification remain
  areas for improvement.

## Future Enhancements

- Persistent database integration.
- Centralized transaction auditing.
- Automated unit and integration testing.
- Improved monitoring and exception handling.
- Transaction report export.
- Containerized deployment using Docker.
- Additional card network support.

## Conclusion

This project demonstrates the implementation of a
two-system banking architecture using Java and Spring Boot.

It combines REST API communication, transaction validation,
database operations, cryptographic security and role-based
web interfaces within a single banking proof of concept.

## Author

Anusree P B

M.Sc. Applied Data Science

Developed as part of the PayTabs Java Internship Assessment.

## Application Screenshots

### Login Page
![Login Page](screenshots/login.png)

### Customer Dashboard
![Customer Dashboard](screenshots/customer-dashboard.png)

### Super Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

### Transaction Monitoring
![Transaction History](screenshots/transaction-history.png)

### Role-Based Access Control
Unauthorized customer access to administrator pages is restricted with an HTTP 403 Forbidden response.

![Authorization Test](screenshots/authorization-test.png)

### Customer Account Isolation
Customer Two's dashboard displays a separate account balance and transaction history.

![Customer Isolation](screenshots/customer-isolation.png)
