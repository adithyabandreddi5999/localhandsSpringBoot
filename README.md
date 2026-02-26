# LocalHands

LocalHands is a Spring Boot web application for managing local household service bookings. It provides flows for customers to request services, partners to accept and manage bookings, and admins/developers to inspect and debug the system.

## Features
- Customer registration and login
- Partner registration and login
- Service type management (e.g., cleaning, repairs)
- Booking creation, status updates, and history
- Separate dashboards for customers and partners
- Database migrations for schema evolution

## Tech Stack
- Java 17
- Spring Boot 3 (Web, Data JPA, Validation, Actuator)
- Maven for build and dependency management
- MySQL as the primary database

## Prerequisites
- JDK 17 or later installed
- Maven 3.8+ installed
- MySQL server running and accessible

## Configuration
Update `localhands/src/main/resources/application.properties` with your local database credentials and any other environment-specific settings (database name, username, password, port, etc.).

## Running the Application
From the project root (`HANDS`), run:

```bash
mvn -f localhands/pom.xml spring-boot:run
```

Alternatively, you can build a JAR and run it:

```bash
mvn -f localhands/pom.xml clean package
java -jar localhands/target/localhands-0.0.1-SNAPSHOT.jar
```

By default, the application will start on port 8080.

## Project Structure
- `localhands/src/main/java/com/localhands` – Spring Boot application, controllers, services, repositories, and models
- `localhands/src/main/resources/static` – HTML pages for customer and partner dashboards and related views
- `localhands/src/main/resources/db/migration` – Database migration scripts
- `localhands/src/test/java/com/localhands` – Test sources (placeholder for unit/integration tests)

## Development Notes
- The project uses a layered architecture (controller → service → repository → database).
- Database migrations are applied at startup using the configured migration scripts.

## License
This project is for learning and demonstration purposes. Add an explicit license here if you plan to share or reuse it publicly.
