# Employee Management System API Documentation

- **Base URL:** `http://localhost:8080/api/employees`
- **Produces / Content-Type:** `application/json`
- **Postman Collection:** `postman/Employee_Management_System.postman_collection.json`

---

## Project Architecture

```text
EmployeeController  ──►  EmployeeService  ──►  EmployeeRepository (PostgreSQL)
        │                       │
        ▼                       ▼
EmployeeRequest /         EmployeeMapper
EmployeeResponse       (DTO ↔ Employee Entity)
        │
        ▼
GlobalExceptionHandler (400, 404, 409, 500 -> ErrorResponse)
```

| Package | Responsibility |
|---|---|
| `controller` | REST endpoints (`EmployeeController`) |
| `service` | Business logic & uniqueness checks (`EmployeeService`) |
| `mapper` | DTO ↔ Entity conversions & HTML escaping (`EmployeeMapper`) |
| `repository` | PostgreSQL database operations (`EmployeeRepository`) |
| `entity` | JPA entity & status enum (`Employee`, `EmployeeStatus`) |
| `dto` | Request, response, and error payloads (`EmployeeRequest`, `EmployeeResponse`, `ErrorResponse`) |
| `exception` | Custom exceptions & global handler (`GlobalExceptionHandler`) |
| `config` | CORS configuration (`WebConfig`) |

---

## Quick Start

1. Ensure PostgreSQL is running on `localhost:5432` with database `employeeManagementSystem` (see `src/main/resources/application.properties`).
2. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Import `postman/Employee_Management_System.postman_collection.json` into Postman Desktop to test all endpoints.

---

## Data Models

### EmployeeRequest
| Field | Type | Validation Rules |
|---|---|---|
| `name` | `String` | Required (`@NotBlank`) |
| `email` | `String` | Required (`@NotBlank`), valid email (`@Email`), unique |
| `mobileNumber` | `String` | Required (`@NotBlank`), 10–15 digits with optional `+` (`^\+?[0-9]{10,15}$`), unique |
| `department` | `String` | Required (`@NotBlank`) |
| `designation` | `String` | Required (`@NotBlank`) |
| `salary` | `BigDecimal` | Required (`@NotNull`), greater than `0` (`@Positive`) |
| `joiningDate` | `LocalDate` | Required (`@NotNull`), format `YYYY-MM-DD` |
| `status` | `EmployeeStatus` | `ACTIVE` or `INACTIVE` (defaults to `ACTIVE` if omitted) |

### EmployeeResponse
```json
{
  "id": 1,
  "name": "Alice Johnson",
  "email": "alice.johnson@apex.com",
  "mobileNumber": "+15551234567",
  "department": "Engineering",
  "designation": "Backend Engineer",
  "salary": 85000.00,
  "joiningDate": "2026-01-15",
  "status": "ACTIVE"
}
```

---

## Error Responses (`GlobalExceptionHandler`)

All errors return an `ErrorResponse` JSON object:

| HTTP Status | Trigger | Example `message` | `errors` field |
|---|---|---|---|
| `400 Bad Request` | `@Valid` field validation fails (`MethodArgumentNotValidException`) | `"Validation failed"` | Map of `field -> message` |
| `400 Bad Request` | Invalid JSON, date, enum, or URL ID type | `"Invalid request format or parameter value"` | `null` |
| `404 Not Found` | Employee ID does not exist (`ResourceNotFoundException`) | `"Employee not found with id: 99"` | `null` |
| `409 Conflict` | Duplicate email or mobile number (`DuplicateResourceException`) | `"Employee already exists with email: ..."` | `null` |
| `500 Internal Server Error` | Any unexpected server error | `"Something went wrong: ..."` | `null` |

Example `400` validation response:
```json
{
  "timestamp": "2026-12-29T00:10:00",
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "email": "Please enter a valid email address",
    "salary": "Salary must be greater than 0"
  }
}
```

---

## Endpoints

### 1. Create Employee
- **POST** `/api/employees`
- **Request Body:** `EmployeeRequest`
  ```json
  {
    "name": "Alice Johnson",
    "email": "alice.johnson@apex.com",
    "mobileNumber": "+15551234567",
    "department": "Engineering",
    "designation": "Backend Engineer",
    "salary": 85000.00,
    "joiningDate": "2026-01-15",
    "status": "ACTIVE"
  }
  ```
- **Responses:**
  - `201 Created` — Returns created `EmployeeResponse`
  - `400 Bad Request` — Validation error or invalid JSON
  - `409 Conflict` — Duplicate `email` or `mobileNumber`

### 2. Get All Employees (Paginated & Sorted)
- **GET** `/api/employees`
- **Optional Query Parameters:**
  - `page` (default `0`) — Zero-based page index
  - `size` (default `10`) — Number of employees per page
  - `sortBy` (default `id`) — Field name to sort by (e.g. `id`, `name`, `salary`, `joiningDate`)
  - `direction` (default `asc`) — `asc` or `desc`
  - Example: `GET /api/employees?page=0&size=5&sortBy=salary&direction=desc`
- **Response:** `200 OK` — Spring `Page<EmployeeResponse>` (`content`, `totalElements`, `totalPages`, `number`, `size`)

### 3. Get Employee by ID
- **GET** `/api/employees/{id}`
- **Path Variable:** `id` (`Long`)
- **Responses:**
  - `200 OK` — Returns `EmployeeResponse`
  - `400 Bad Request` — Invalid ID type (e.g. non-numeric)
  - `404 Not Found` — Employee does not exist

### 4. Search Employees
- **GET** `/api/employees/search`
- **Optional Query Parameters:**
  - `name` — Partial, case-insensitive match
  - `department` — Exact, case-insensitive match
  - Examples:
    - `GET /api/employees/search?name=Alice`
    - `GET /api/employees/search?name=Alice&department=Engineering`
- **Response:** `200 OK` — JSON array of `EmployeeResponse`

### 5. Filter Employees by Department
- **GET** `/api/employees/department/{department}`
- **Path Variable:** `department` (`String`, case-insensitive)
- **Response:** `200 OK` — JSON array of `EmployeeResponse`

### 6. Filter Employees by Status
- **GET** `/api/employees/status/{status}`
- **Path Variable:** `status` (`ACTIVE` or `INACTIVE`)
- **Responses:**
  - `200 OK` — JSON array of `EmployeeResponse`
  - `400 Bad Request` — Invalid status value

### 7. Update Employee
- **PUT** `/api/employees/{id}`
- **Path Variable:** `id` (`Long`)
- **Request Body:** `EmployeeRequest`
- **Responses:**
  - `200 OK` — Returns updated `EmployeeResponse`
  - `400 Bad Request` — Validation error or invalid JSON
  - `404 Not Found` — Employee does not exist
  - `409 Conflict` — `email` or `mobileNumber` already belongs to another employee

### 8. Delete Employee (Soft Delete)
- **DELETE** `/api/employees/{id}`
- **Path Variable:** `id` (`Long`)
- **Responses:**
  - `204 No Content` — Employee marked `deleted = true` in the database (excluded from `GET` / `PUT` / search queries)
  - `404 Not Found` — Employee does not exist or is already deleted
