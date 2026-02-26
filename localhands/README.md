# LocalHands - Household Service Booking Platform

This is a Spring Boot web application for booking household service partners (electrician, plumbing, carpentry, babysitting, cleaning, cooking, gardening, painting, appliance repair, and more).

## Features
- Partner enrollment for various services
- User booking with time slot and OTP confirmation
- Hourly payment in rupees
- SQL database (H2, dbname: localhands_db)

## Getting Started

1. Ensure you have Java 17+ and Maven installed.
2. In the `localhands` directory, run:
   ```
mvn spring-boot:run
   ```
3. Access the app at `http://localhost:8080`.

## Project Structure
- `src/main/java/com/localhands/` - Java source code
- `src/main/resources/` - Configuration files
- `pom.xml` - Maven configuration

## Database
- Uses H2 in-memory database for development.
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:localhands_db`)

---
Replace this file with more detailed documentation as the project evolves.
