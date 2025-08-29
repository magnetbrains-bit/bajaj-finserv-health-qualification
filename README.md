# Bajaj Finserv Health Qualification Application

## Overview
This is a Spring Boot application that automatically completes the Bajaj Finserv Health qualification task. The application runs on startup and performs the following steps:

1. **Generates a webhook** by sending a POST request to the specified API endpoint
2. **Determines the assigned question** based on the registration number (odd/even logic)
3. **Generates and stores the SQL solution** for the assigned question
4. **Submits the solution** to the returned webhook URL using JWT authentication

## Requirements
- Java 17 or higher
- Maven 3.6 or higher
- Spring Boot 3.2.5

## Configuration
The application is configured with the following constants in `QualificationApplication.java`:
- **Name**: John Doe
- **Registration Number**: REG12347
- **Email**: john@example.com

## Question Assignment Logic
- **Odd last two digits** (47 in REG12347) → Question 1: Find the top 10 most sold products
- **Even last two digits** → Question 2: Find all employees hired more than 5 years ago

## API Endpoints Used
1. **Generate Webhook**: `POST https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
2. **Submit Solution**: Uses the webhook URL returned from step 1 with JWT authentication

## How to Run

### Prerequisites
Ensure you have Java 17+ and Maven installed on your system.

### Build the Application
```bash
mvn clean package
```

### Run the Application
```bash
java -jar target/qualification-app-0.0.1-SNAPSHOT.jar
```

Or using Maven:
```bash
mvn spring-boot:run
```

## What Happens on Startup
1. The application starts and immediately begins the qualification process
2. Sends a POST request to generate a webhook with your details
3. Receives a webhook URL and access token
4. Determines which question you're assigned based on your registration number
5. Generates the appropriate SQL query
6. Submits the solution to the webhook URL with JWT authentication
7. Displays success/error messages in the console

## Expected Output
```
Starting Bajaj Finserv Health Qualification Process...
Sending POST request to generate webhook...
Webhook URL received: [webhook_url]
Access Token received: [access_token]
Assigned: Question 1 (Odd): Find the top 10 most sold products
Generated SQL Query: [SQL_QUERY]
Submitting solution to webhook...
✅ Solution submitted successfully!
Process completed successfully.
```

## Technical Details
- **Framework**: Spring Boot with WebFlux for reactive HTTP client
- **HTTP Client**: WebClient for making HTTP requests
- **Authentication**: JWT Bearer token in Authorization header
- **Startup Trigger**: CommandLineRunner bean for automatic execution
- **Error Handling**: Comprehensive try-catch with detailed logging

## Troubleshooting
- Ensure you have a stable internet connection
- Check that the API endpoints are accessible
- Verify Java 17+ is installed: `java -version`
- Check Maven installation: `mvn -version`

## Files Structure
```
src/
├── main/
│   └── java/
│       └── com/
│           └── example/
│               └── qualification/
│                   └── QualificationApplication.java
├── pom.xml
└── README.md
```

## Build Output
The application generates a JAR file at: `target/qualification-app-0.0.1-SNAPSHOT.jar`

This JAR file can be run independently on any system with Java 17+ installed. 