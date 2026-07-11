# 💪 FitFusion — AI-Powered Workout & Diet Planner

<p align="center">

**A secure, scalable Spring Boot backend for personalized fitness management.**

Generate intelligent workout and diet plans, track hydration, manage fitness goals, build custom workout routines, and organize nutrition shopping—all through a modern REST API secured with JWT authentication.

</p>

---

## 📖 Overview

FitFusion is a backend application built using **Spring Boot** that powers a modern fitness platform.

The application enables users to securely manage their health and fitness journey by providing personalized workout plans, diet recommendations, hydration tracking, goal management, custom workout creation, and shopping list management.

The project follows a clean layered architecture and RESTful design principles, making it easy to maintain, extend, and integrate with web or mobile applications.

---

## ✨ Key Features

### 🔐 Authentication & Security

- User Registration
- Secure Login
- JWT Authentication
- Protected REST APIs
- User Profile Management
- Spring Security Integration

---

### 🏋️ Workout Planner

- Generate personalized workout plans
- Weekly workout schedules
- View workout history
- Manage workout routines

---

### 🥗 Diet Planner

- Personalized diet recommendations
- Daily meal plans
- Diet history
- Nutrition planning

---

### 💧 Water Intake Tracker

- Record daily water intake
- View hydration history
- Delete water records
- Monitor daily progress

---

### 🎯 Goal Management

- Create personal fitness goals
- Track goal progress
- Manage completed goals

---

### 💪 Custom Workout Management

- Create custom workouts
- View saved routines
- Delete custom workouts

---

### 🛒 Shopping Cart

- Add nutrition items
- View shopping list
- Remove items
- Manage meal preparation

---

## 🏗️ System Architecture

```
                   Client Application
                (Web / Android / iOS)

                        │
                        ▼

                Spring Boot REST APIs

                        │

      ┌────────────── Controllers ──────────────┐
      │                                         │
      ▼                                         ▼

   Service Layer                      Security Layer
 (Business Logic)                  (JWT + Spring Security)

                        │

                        ▼

                Repository Layer
             (Spring Data JPA)

                        │

                        ▼

                  PostgreSQL Database
```

---

## 🛠️ Technology Stack

### Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Maven

### Database

- PostgreSQL

### Build Tool

- Maven

### Containerization

- Docker

### Version Control

- Git
- GitHub

---

## 📂 Project Structure

```
src
├── main
│   ├── java
│   │   ├── controller
│   │   ├── service
│   │   ├── repository
│   │   ├── model
│   │   ├── dto
│   │   ├── security
│   │   ├── config
│   │   └── exception
│   │
│   └── resources
│       ├── application.properties
│       └── static
│
└── test
```

---

# 🔐 Authentication Flow

```
          Register User
                │
                ▼
          Login Request
                │
                ▼
     Validate Credentials
                │
                ▼
        Generate JWT Token
                │
                ▼
 Store Token on Client Side
                │
                ▼
Authorization: Bearer <JWT_TOKEN>
                │
                ▼
      Access Protected APIs
```

---

# 🚀 Getting Started

## Clone the Repository

```bash
git clone https://github.com/yourusername/FitFusion.git
```

Navigate into the project directory.

```bash
cd FitFusion
```

---

## Configure Database

Update your `application.properties` file.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fitfusion

spring.datasource.username=YOUR_USERNAME

spring.datasource.password=YOUR_PASSWORD

jwt.secret=YOUR_SECRET_KEY
```

---

## Build the Project

```bash
mvn clean install
```

---

## Run the Application

```bash
mvn spring-boot:run
```

The server starts at

```
http://localhost:8080
```

---

# 🐳 Docker Support

### Build Image

```bash
docker build -t fitfusion .
```

### Run Container

```bash
docker run -p 8080:8080 fitfusion
```

---

# 📚 API Documentation

Complete REST API documentation is available here:

**📄 [API Documentation](docs/API.md)**

The documentation includes

- Authentication APIs
- Workout APIs
- Diet APIs
- Water Tracker APIs
- Goal Management APIs
- Shopping Cart APIs
- Request Examples
- Response Examples
- Authentication Guide
- HTTP Status Codes

---

# 📈 Future Enhancements

- 🤖 AI Fitness Coach
- 📊 Progress Analytics Dashboard
- 🧮 BMI & BMR Calculator
- 🍎 Nutrition Database Integration
- 📹 Exercise Video Recommendations
- 📅 Workout Calendar
- 🔔 Push Notifications
- 📧 Email Notifications
- ⌚ Google Fit Integration
- 🍏 Apple Health Integration
- 📱 Mobile Application

---

# 🤝 Contributing

Contributions are welcome.

1. Fork the repository
2. Create a feature branch

```bash
git checkout -b feature/your-feature
```

3. Commit your changes

```bash
git commit -m "Add new feature"
```

4. Push to your branch

```bash
git push origin feature/your-feature
```


---

# 👨‍💻 Author

**Satya Pranay Kotha**

- 💼 Full Stack Developer
- ☕ Java & Spring Boot Enthusiast
- 🚀 Passionate about building scalable backend applications

If you found this project useful, please consider giving it a ⭐ on GitHub.

---

<p align="center">

**Made with ❤️ using Spring Boot**

</p>
