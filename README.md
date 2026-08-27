# Resource Booking System

## Overview

Resource Booking System is a backend-only Spring Boot REST API for managing shared resources and reservations. It provides JWT authentication, ADMIN/USER role-based authorization, reservation ownership checks, validation, filtering, pagination, sorting, and conflict detection.

## Technologies

- Java 17+
- Spring Boot 4.1.1
- Spring Web
- Spring Data JPA
- Hibernate
- Spring Security
- JWT Authentication
- BCrypt Password Hashing
- MySQL
- Maven
- Swagger/OpenAPI
- JUnit
- Spring Boot Integration Testing

## Project Structure

```text
src/main/java/com/booking/resourcebookingsystem
	config/       Security, seed data, and OpenAPI configuration
	controller/   Authentication, resource, and reservation REST endpoints
	dto/          Request and response models
	entity/       JPA entities and enums
	exception/    API error model and global exception handling
	repository/   Spring Data JPA repositories
	security/     JWT service, filter, and user details service
	service/      Authentication, resource, and reservation business logic
src/main/resources/application.properties
src/test/java/com/booking/resourcebookingsystem
```

## Database Setup

Install and start MySQL, then create or allow the application to create the database. The default configuration connects to:

- Database: `resource_booking`
- Host/port: `localhost:3306`
- Username: `root`
- Password: `1234`

The database URL includes `createDatabaseIfNotExist=true`. Update `src/main/resources/application.properties` when using different local credentials. Hibernate uses `ddl-auto=update`.

## Configuration

The application runs on port `8080`. JWT signing and expiration are configured in `application.properties`; the current token lifetime is one hour. This project uses the checked-in properties directly and does not claim environment-variable support.

## Running the Application

From the project directory, with MySQL running:

```cmd
mvn spring-boot:run
```

The Maven wrapper is not included, so use an installed Maven command as shown above.

## Seed Users

Users are created at startup if they do not already exist:

USER:

- Username: `testuser`
- Password: `test123`

ADMIN:

- Username: `admin`
- Password: `admin123`

Passwords are stored using BCrypt.

## Authentication

Login with:

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{"username":"testuser","password":"test123"}
```

The response contains a JWT in the `token` field. Send it on protected requests as:

```http
Authorization: Bearer YOUR_TOKEN
```

Registration is also available at `POST /api/auth/register`.

## Resource APIs

All resource endpoints require authentication.

| Method | Endpoint | Access |
| --- | --- | --- |
| GET | `/api/resources` | USER and ADMIN |
| GET | `/api/resources/{id}` | USER and ADMIN |
| POST | `/api/resources` | ADMIN only |
| PUT | `/api/resources/{id}` | ADMIN only |
| DELETE | `/api/resources/{id}` | ADMIN only |

`GET /api/resources` supports the optional `available` filter, pagination, and sorting.

Example ADMIN request:

```cmd
curl -i -X POST "http://localhost:8080/api/resources" -H "Authorization: Bearer ADMIN_TOKEN" -H "Content-Type: application/json" -d "{\"name\":\"Conference Room A\",\"description\":\"Main meeting room\",\"available\":true}"
```

## Reservation APIs

| Method | Endpoint | Access |
| --- | --- | --- |
| POST | `/api/reservations` | USER and ADMIN |
| GET | `/api/reservations` | USER sees own; ADMIN sees all |
| GET | `/api/reservations/{id}` | Owner or ADMIN |
| PATCH | `/api/reservations/{id}/status` | Owner cancellation or ADMIN |
| DELETE | `/api/reservations/{id}` | Owner or ADMIN |

Create a reservation without a username field:

```http
POST http://localhost:8080/api/reservations
Authorization: Bearer USER_TOKEN
Content-Type: application/json

{"resourceId":1,"startTime":"2027-01-10T10:00:00","endTime":"2027-01-10T11:00:00","price":500.00}
```

## Reservation Ownership

The reservation owner is taken from the authenticated JWT username. The request body cannot choose or override the owner. A USER can view, update, or delete only their own reservation; an ADMIN can manage all reservations.

## Filtering

`GET /api/reservations` supports `status`, `minPrice`, and `maxPrice`:

```text
/api/reservations?status=CONFIRMED
/api/reservations?minPrice=300
/api/reservations?maxPrice=500
/api/reservations?status=PENDING&minPrice=300&maxPrice=1000
```

## Pagination

Spring pagination uses zero-based page indexes:

```text
/api/reservations?page=0&size=10
/api/reservations?page=1&size=5
```

## Sorting

Examples:

```text
/api/reservations?sort=price,asc
/api/reservations?sort=price,desc
/api/reservations?page=0&size=10&sort=price,desc
```

Supported reservation sort fields include `id`, `price`, `startTime`, `endTime`, and `createdAt`.

## Reservation Status

The only statuses are:

- `PENDING`: assigned to new reservations
- `CONFIRMED`: can be assigned by ADMIN
- `CANCELLED`: can be assigned by ADMIN or by the reservation owner

A USER cannot confirm or otherwise change another status.

## Validation

- Required request fields are validated.
- Resource IDs must be positive.
- Reservation prices must be non-negative decimal values.
- Reservation start and end times must be in the future.
- `endTime` must be after `startTime`.
- Reservation status must be one of the defined enum values.
- A resource must be available and cannot have an overlapping active reservation.
- Resource names and descriptions have size limits.

## Error Handling

The API returns structured `ApiError` responses where applicable:

- `400 Bad Request`: invalid fields, time ranges, filters, or sorting
- `401 Unauthorized`: invalid login credentials or invalid authenticated user situations
- `403 Forbidden`: missing/insufficient authorization or ownership violation
- `404 Not Found`: missing resource or reservation
- `409 Conflict`: duplicate registration, unavailable resource, or booking conflict

## Swagger/OpenAPI

With the application running, open:

http://localhost:8080/swagger-ui.html

The OpenAPI JSON document is available at:

http://localhost:8080/v3/api-docs

Use the Swagger **Authorize** button to provide:

Bearer YOUR_TOKEN

for protected operations.

## Testing

Run all tests with installed Maven:

```cmd
mvn clean test
```

The verified suite contains 9 passing tests: 8 integration tests and 1 application context test, with 0 failures, 0 errors, and 0 skipped tests.

## Build

Create the packaged application with:

```cmd
mvn clean package
```

The project has been successfully verified with Maven.

Final verification:

- 9 tests passed
- 0 failures
- 0 errors
- 0 skipped
- Maven package: BUILD SUCCESS

The generated JAR is located at:

```text
target/resource-booking-system-0.0.1-SNAPSHOT.jar
```
