
# Task Management REST API

A backend task management application built using Java, Spring Boot, Spring Security, and PostgreSQL.

## Features

- User registration
- BCrypt password encryption
- Database-backed authentication using HTTP Basic Auth
- User-specific task authorization
- Create, read, update, and delete tasks
- Task pagination
- Task search and filtering
- Input validation
- Consistent JSON error responses
- Application logging
- Integration and authorization tests

## Technologies

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Spring Security
- PostgreSQL
- Maven
- JUnit 5
- MockMvc
- Git

## Database Configuration

Configure PostgreSQL in `application.properties`.

Set your database password using the `DB_PASSWORD` environment variable.

## Running the Application

Clone the repository and navigate to the project directory.

Run the application:

```bash
mvn spring-boot:run
```

Run the tests:

```bash
mvn clean test
```

## API

Base URL:

`http://localhost:8080`

Main endpoints:

- `POST /api/users` — Register user
- `GET /api/tasks` — List authenticated user's tasks
- `POST /api/tasks` — Create task
- `GET /api/tasks/{id}` — Get task
- `PATCH /api/tasks/{id}` — Update task
- `DELETE /api/tasks/{id}` — Delete task

Other endpoints support pagination, search, and task filtering.

## Security

Passwords are stored as BCrypt hashes. Task access is restricted to the authenticated owner.

## Project Status

Backend development completed with automated tests.
