# Employee Management System

A Spring Boot REST API for managing employees, backed by PostgreSQL with input validation, DTO mapping, soft delete, pagination & sorting, global exception handling, Swagger UI, and a Postman collection.

- **GitHub Repository:** https://github.com/plabon00/Employee-Management-System

---

## Tech Stack

- **Java:** 17
- **Spring Boot:** 4.2.1 (Spring Web MVC, Spring Data JPA, Bean Validation)
- **Database:** PostgreSQL
- **Utilities / Docs:** Lombok, SpringDoc OpenAPI (`swagger-ui`), Maven Wrapper (`./mvnw`)

---

## Project Structure

```text
├── API_DOCUMENTATION.md                              # Detailed API endpoint & error reference
├── database/
│   └── schema.sql                                    # PostgreSQL table schema & indexes
├── postman/
│   └── Employee_Management_System.postman_collection.json
├── pom.xml
└── src/main/
    ├── java/com/apex/employeemanagementsystem/
    │   ├── EmployeeManagementSystem.java             # Spring Boot entry point
    │   ├── config/WebConfig.java                     # CORS configuration
    │   ├── controller/EmployeeController.java        # REST API endpoints
    │   ├── dto/                                      # Request, Response, and Error DTOs
    │   ├── entity/                                   # Employee entity & EmployeeStatus enum
    │   ├── exception/                                # Custom exceptions & GlobalExceptionHandler
    │   ├── mapper/EmployeeMapper.java                # DTO <-> Entity mapping
    │   ├── repository/EmployeeRepository.java        # Spring Data JPA repository
    │   └── service/EmployeeService.java              # Business logic
    └── resources/
        └── template_application.properties           # Configuration template (no credentials)
```

---

## Setup & Installation

### 1. Clone the Repository
```bash
git clone https://github.com/plabon00/Employee-Management-System.git
cd Employee-Management-System
```

### 2. Set Up PostgreSQL Database
Create the database in PostgreSQL:
```sql
CREATE DATABASE "employeeManagementSystem";
```
You can either let Hibernate create/update tables automatically (`spring.jpa.hibernate.ddl-auto=update`) or run [database/schema.sql](database/schema.sql) manually:
```bash
psql -U postgres -d employeeManagementSystem -f database/schema.sql
```

### 3. Configure Application Properties
Copy the template file and fill in your local PostgreSQL credentials (`src/main/resources/application.properties` is gitignored so passwords are never committed):
```bash
cp src/main/resources/template_application.properties src/main/resources/application.properties
```
Update `src/main/resources/application.properties`:
```properties
spring.application.name=Employee Management System - Assignment
spring.datasource.url=jdbc:postgresql://localhost:5432/employeeManagementSystem
spring.datasource.username=YOUR_POSTGRES_USERNAME
spring.datasource.password=YOUR_POSTGRES_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```

---

## Running the Application

Using Maven Wrapper:
```bash
./mvnw spring-boot:run
```
Or using your local Maven installation:
```bash
mvn spring-boot:run
```
The server starts on **`http://localhost:8080`**.

> **Interactive API Testing (Swagger UI):**
> Once the application is running, open Swagger UI in your browser:
> - **Swagger UI:** `http://localhost:8080/swagger-ui/index.html` (or `http://localhost:8080/swagger-ui.html`)
> - **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

---

## Key Features & API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/employees` | Create a new employee (`201 Created`) |
| `GET` | `/api/employees` | Get paginated & sorted active employees (`page`, `size`, `sortBy`, `direction`) |
| `GET` | `/api/employees/{id}` | Get an active employee by ID (`200 OK` / `404 Not Found`) |
| `PUT` | `/api/employees/{id}` | Update an employee with validation & email/mobile uniqueness check |
| `DELETE` | `/api/employees/{id}` | Soft-delete an employee (`deleted = true`, returns `204 No Content`) |
| `GET` | `/api/employees/search` | Search active employees by `name` and/or `department` |
| `GET` | `/api/employees/department/{department}` | Filter active employees by department |
| `GET` | `/api/employees/status/{status}` | Filter active employees by status (`ACTIVE` / `INACTIVE`) |

### Documentation & Testing Tools
- **Swagger UI (Interactive Docs):** `http://localhost:8080/swagger-ui/index.html` (or `http://localhost:8080/swagger-ui.html`)
- **OpenAPI Spec (JSON):** `http://localhost:8080/v3/api-docs`
- **API Reference:** [API_DOCUMENTATION.md](API_DOCUMENTATION.md)
- **Postman Collection:** Import `postman/Employee_Management_System.postman_collection.json` in Postman Desktop (**Import** button).
