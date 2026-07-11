# 📖 FitFusion API Documentation

Welcome to the official API documentation for **FitFusion**.

FitFusion is a Spring Boot–based fitness platform that enables users to manage personalized workout plans, diet plans, water intake, fitness goals, custom workouts, and shopping lists through secure REST APIs.

---

# 🌐 Base URL

```
http://localhost:8080
```

For production deployments, replace the localhost URL with your deployed server endpoint.

---

# 🔐 Authentication

FitFusion uses **JWT (JSON Web Token)** authentication to secure protected endpoints.

After a successful login, the server returns a JWT token that must be included in every authenticated request.

### Header

```http
Authorization: Bearer <JWT_TOKEN>
```

---

# 📌 Authentication APIs

## Register User

Creates a new user account.

| Property | Value |
|----------|-------|
| Method | POST |
| Endpoint | `/api/auth/register` |
| Authentication | ❌ No |

### Request

```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```

### Success Response

```json
{
  "message": "User registered successfully"
}
```

---

## Login

Authenticates a user and returns a JWT access token.

| Property | Value |
|----------|-------|
| Method | POST |
| Endpoint | `/api/auth/login` |
| Authentication | ❌ No |

### Request

```json
{
  "email":"john@example.com",
  "password":"password123"
}
```

### Response

```json
{
  "token":"eyJhbGciOiJIUzI1NiJ9..."
}
```

---

## Current User

Returns the currently authenticated user's profile.

| Property | Value |
|----------|-------|
| Method | GET |
| Endpoint | `/api/auth/me` |
| Authentication | ✅ Required |

---

# 🏋️ Workout APIs

Workout endpoints help users generate and manage personalized fitness plans.

---

## Generate Workout Plan

Creates a customized workout plan.

| Method | POST |
|---------|------|
| Endpoint | `/api/workout/generate` |

---

## Get User Workout Plan

Returns the user's current workout plan.

| Method | GET |
|---------|------|
| Endpoint | `/api/workout/user` |

---

## Weekly Workout Schedule

Returns the weekly workout schedule.

| Method | GET |
|---------|------|
| Endpoint | `/api/workout/weekly` |

---

# 🥗 Diet APIs

Diet APIs generate personalized meal plans.

---

## Generate Diet Plan

| Method | POST |
|---------|------|
| Endpoint | `/api/diet/generate` |

---

## Get Current Diet Plan

| Method | GET |
|---------|------|
| Endpoint | `/api/diet/plan` |

---

## View Diet History

| Method | GET |
|---------|------|
| Endpoint | `/api/diet/all` |

---

# 💧 Water Intake APIs

Track daily hydration records.

---

## Add Water Intake

| Method | POST |
|---------|------|
| Endpoint | `/api/water/add` |

---

## View Water Intake History

| Method | GET |
|---------|------|
| Endpoint | `/api/water/list` |

---

## Delete Water Entry

| Method | DELETE |
|---------|------|
| Endpoint | `/api/water/delete/{id}` |

---

# 🎯 Goal Management APIs

Manage personal fitness goals.

---

## Delete Goal

| Method | DELETE |
|---------|------|
| Endpoint | `/api/goals/{id}` |

---

# 💪 Custom Workout APIs

Create your own workout routines.

---

## Add Custom Workout

| Method | POST |
|---------|------|
| Endpoint | `/api/custom/add` |

---

## View Custom Workouts

| Method | GET |
|---------|------|
| Endpoint | `/api/custom/get` |

---

## Delete Custom Workout

| Method | DELETE |
|---------|------|
| Endpoint | `/api/custom/delete/{id}` |

---

# 🛒 Shopping Cart APIs

Manage nutrition and grocery items.

---

## Add Item

| Method | POST |
|---------|------|
| Endpoint | `/api/cart/add` |

---

## View Shopping Cart

| Method | GET |
|---------|------|
| Endpoint | `/api/cart/all` |

---

## Remove Item

| Method | DELETE |
|---------|------|
| Endpoint | `/api/cart/delete/{id}` |

---

# 🔒 Authentication Flow

```text
User Registers
       │
       ▼
User Login
       │
       ▼
JWT Token Generated
       │
       ▼
Client Stores Token
       │
       ▼
Authorization: Bearer <TOKEN>
       │
       ▼
Access Protected APIs
```

---

# 📊 HTTP Status Codes

| Status Code | Meaning |
|-------------|---------|
| **200** | Request completed successfully |
| **201** | Resource created successfully |
| **400** | Invalid request or validation failed |
| **401** | Authentication required |
| **403** | Access denied |
| **404** | Resource not found |
| **500** | Internal server error |

---

# 📦 API Modules

| Module | Description |
|---------|-------------|
| Authentication | User registration, login, JWT authentication |
| Workout | Personalized workout planning |
| Diet | AI-generated diet plans |
| Water Tracker | Daily hydration tracking |
| Goals | Fitness goal management |
| Custom Workout | User-defined workout routines |
| Shopping Cart | Nutrition shopping management |

---

# 🛠 Technology Stack

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL
- JWT Authentication
- Maven
- Docker

---

# 📬 Testing the APIs

You can test every endpoint using:

- **Postman**
- **Insomnia**
- **Swagger UI** (if enabled)

Include the JWT token in the `Authorization` header when accessing protected endpoints.

---

# 📄 License

This project is intended for educational and portfolio purposes. Feel free to fork and extend it for learning.
