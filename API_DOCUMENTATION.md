
# Task Management API Documentation

## Base URL
`http://localhost:8080`

## Authentication
Protected endpoints use HTTP Basic Authentication.

Username: Registered user's email  
Password: Original registration password

## User Registration

### POST `/api/users`

Register a new user.

Request:
```json
{
  "id": 1001,
  "name": "Test User",
  "email": "testuser@example.com",
  "password": "TestPassword123"
}
```

Response: `201 Created`

## Get Tasks

### GET `/api/tasks`

Returns tasks belonging to the authenticated user.

Response: `200 OK`

## Create Task

### POST `/api/tasks`

Request:
```json
{
  "id": 1002,
  "title": "Learn Spring Boot",
  "userId": 1001
}
```

Response: `201 Created`

## Get Task by ID

### GET `/api/tasks/{id}`

Returns a task owned by the authenticated user.

Responses:
- `200 OK`
- `404 Not Found`

## Update Task Title

### PATCH `/api/tasks/{id}`

Request:
```json
{
  "title": "Complete Spring Boot project"
}
```

Responses:
- `200 OK`
- `400 Bad Request`
- `404 Not Found`

## Delete Task

### DELETE `/api/tasks/{id}`

Responses:
- `204 No Content`
- `404 Not Found`

## Pagination

### GET `/api/tasks/page?page=0&size=5`

Returns a paginated task list.

## Search

### GET `/api/tasks/search?keyword=Java`

Searches tasks by keyword.

## Error Handling

The API provides JSON error responses for validation failures, missing tasks, and other client errors.

## Security

- Passwords are stored using BCrypt.
- Authentication uses Spring Security HTTP Basic.
- Users can only access their own tasks.
