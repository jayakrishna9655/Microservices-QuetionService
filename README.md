# 📝 Question Service — Microservice

A **Spring Boot 4.1** microservice responsible for managing quiz questions as part of a larger **Microservices-based Quiz Application**. This service handles the full lifecycle of questions — CRUD operations, random question generation for quizzes, and automated score evaluation.

> **Role in the system:** This is the **data-owner microservice** for the `Question` domain. The companion **Quiz Service** orchestrates quiz creation by calling this service's internal APIs via REST (OpenFeign), delegating question storage, retrieval, and grading entirely to this service.

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                      Quiz Service                           │
│              (Orchestrator / BFF Layer)                      │
│                                                             │
│  ┌───────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │  Create Quiz  │  │  Get Quiz    │  │  Submit Quiz     │  │
│  └──────┬────────┘  └──────┬───────┘  └──────┬───────────┘  │
│         │                  │                 │              │
└─────────┼──────────────────┼─────────────────┼──────────────┘
          │ REST             │ REST            │ REST
          ▼                  ▼                 ▼
┌─────────────────────────────────────────────────────────────┐
│                  Question Service (this repo)               │
│                                                             │
│  ┌───────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │  /generate    │  │ /getQuetion  │  │  /getScore       │  │
│  │  Random IDs   │  │ Fetch by IDs │  │  Evaluate answers│  │
│  └──────┬────────┘  └──────┬───────┘  └──────┬───────────┘  │
│         │                  │                 │              │
│         └──────────────────┼─────────────────┘              │
│                            ▼                                │
│                    ┌──────────────┐                          │
│                    │   MySQL DB   │                          │
│                    │ question tbl │                          │
│                    └──────────────┘                          │
└─────────────────────────────────────────────────────────────┘
```

This service is designed to be **independently deployable** and communicates with other microservices via HTTP REST. Service discovery (Eureka) and declarative REST clients (OpenFeign) are pre-configured but currently commented out — ready to be enabled for a production deployment.

---

## 🛠️ Tech Stack

| Layer            | Technology                                  |
|------------------|---------------------------------------------|
| **Framework**    | Spring Boot 4.1.0                           |
| **Web**          | Spring WebMVC (`spring-boot-starter-webmvc`) |
| **Persistence**  | Spring Data JPA + Hibernate                 |
| **Database**     | MySQL 8.x                                   |
| **Serialization**| Jackson Databind                            |
| **Build Tool**   | Maven (with Maven Wrapper)                  |
| **Java Version** | 17                                          |
| **Lombok**       | Compile-time annotation processing          |
| **Cloud-Ready**  | Spring Cloud 2025.1.2 (Eureka + OpenFeign — commented, ready to enable) |

---

## 🧬 Microservices Patterns & Concepts Demonstrated

> ⚡ **For Interviewers:** This section maps each microservice principle applied in this project to its implementation.

### ✅ Patterns Implemented

| # | Pattern / Concept | Where It's Applied | How It Works |
|---|-------------------|---------------------|--------------|
| 1 | **Single Responsibility Microservice** | Entire service | This service owns **only** the `Question` domain — CRUD, random selection, and scoring. It does NOT manage quizzes, users, or authentication. Each microservice = one bounded context. |
| 2 | **Database-per-Service** | `microQuestiondb` (MySQL) | This service has its **own dedicated database**. The Quiz Service has a separate DB. No shared tables — services communicate only via APIs, not by joining across databases. |
| 3 | **DTO Pattern (Data Transfer Object)** | `QuestionWrapper`, `Response` | `QuestionWrapper` strips out `rightAnswer` before sending data to the Quiz Service — enforcing **data encapsulation across service boundaries**. The full `Question` entity never leaks outside. |
| 4 | **Synchronous Inter-Service Communication (REST)** | `/generate`, `/getQuetion`, `/getScore` | The Quiz Service calls these endpoints over HTTP REST to compose quiz functionality. This is the **Request-Response** communication pattern. |
| 5 | **Service Discovery (Eureka Client)** | `pom.xml` (commented, ready to enable) | Pre-wired with `spring-cloud-starter-netflix-eureka-client` — enables dynamic service registration so the Quiz Service can locate this service by **name** (`question-service`) instead of hardcoded URLs. |
| 6 | **Declarative REST Client (OpenFeign)** | `pom.xml` (commented, ready to enable) | Pre-wired with `spring-cloud-starter-openfeign` — allows the Quiz Service to call this service's APIs using a **Java interface** instead of manual `RestTemplate`/`WebClient` boilerplate. |
| 7 | **API-First Design** | `QuestionController` | Clean RESTful endpoints with proper HTTP methods (`GET`, `POST`), status codes (`200`, `201`, `400`), and `ResponseEntity` wrappers. Each endpoint has a single, well-defined purpose. |
| 8 | **Layered Architecture** | `controller → service → dao` | Strict separation: Controller handles HTTP, Service handles business logic, DAO handles persistence. Each layer is independently testable and replaceable. |

### 🏛️ Architecture Principles Applied

```
┌─────────────────────────────────────────────────────────────────────┐
│                    MICROSERVICE PRINCIPLES                          │
│                                                                     │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────────┐ │
│  │ 🔒 BOUNDED      │  │ 🗄️ DATABASE     │  │ 📡 API CONTRACT    │ │
│  │    CONTEXT       │  │    PER SERVICE   │  │    BASED COMMS     │ │
│  │                  │  │                  │  │                    │ │
│  │ Question domain  │  │ microQuestiondb  │  │ REST endpoints     │ │
│  │ is fully owned   │  │ is private to    │  │ are the ONLY way   │ │
│  │ by this service  │  │ this service     │  │ to access data     │ │
│  └─────────────────┘  └─────────────────┘  └─────────────────────┘ │
│                                                                     │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────────┐ │
│  │ 🚀 INDEPENDENT  │  │ 🔄 LOOSE        │  │ 📦 SELF-CONTAINED  │ │
│  │    DEPLOYMENT    │  │    COUPLING      │  │    DATA MODEL      │ │
│  │                  │  │                  │  │                    │ │
│  │ Can be built,    │  │ Quiz Service     │  │ Question entity,   │ │
│  │ deployed & run   │  │ only knows API   │  │ DTOs, and DB       │ │
│  │ without Quiz Svc │  │ contract, not    │  │ schema live here   │ │
│  │                  │  │ internals        │  │ — no shared jars   │ │
│  └─────────────────┘  └─────────────────┘  └─────────────────────┘ │
└─────────────────────────────────────────────────────────────────────┘
```

### 🔐 Data Isolation Strategy

One of the key microservice concerns is **preventing data leakage across service boundaries**:

```
Question Service internally stores:
┌──────────────────────────────────────────────────────────┐
│  Question Entity (FULL — stays inside this service)      │
│  ┌────────────────┬──────────┬──────────┬──────────────┐ │
│  │ questionTitle  │ option1  │ option2  │ option3      │ │
│  │ option4        │✅ right  │ level    │ category     │ │
│  │                │  Answer  │          │              │ │
│  └────────────────┴──────────┴──────────┴──────────────┘ │
└──────────────────────────────────────────────────────────┘
                         │
                    DTO Transform
                    (strips answer)
                         ▼
Sent to Quiz Service / Client:
┌──────────────────────────────────────────────────────────┐
│  QuestionWrapper DTO (SAFE — answer removed)             │
│  ┌────────────────┬──────────┬──────────┬──────────────┐ │
│  │ questionTitle  │ option1  │ option2  │ option3      │ │
│  │ option4        │ ❌ NO    │ ❌ NO   │ ❌ NO        │ │
│  │                │  answer  │  level   │  category    │ │
│  └────────────────┴──────────┴──────────┴──────────────┘ │
└──────────────────────────────────────────────────────────┘
```

### 🌐 Full System Topology (When All Services Are Enabled)

```
                    ┌──────────────────────┐
                    │   Eureka Server      │
                    │  (Service Registry)  │
                    └──────────┬───────────┘
                       ▲ register │ discover
            ┌──────────┘         └──────────┐
            │                               │
   ┌────────┴─────────┐          ┌──────────┴────────┐
   │  Question Service │◄────────│   Quiz Service     │
   │  (this repo)      │ Feign   │   (orchestrator)   │
   │  Port: 8080       │ REST    │   Port: 8090       │
   │                   │         │                    │
   │  Own DB:          │         │  Own DB:           │
   │  microQuestiondb  │         │  microQuizdb       │
   └───────────────────┘         └────────────────────┘
```

---

## 📁 Project Structure

```
question-service/
├── pom.xml                                          # Maven config & dependencies
├── mvnw / mvnw.cmd                                  # Maven Wrapper (no global Maven needed)
├── src/
│   ├── main/
│   │   ├── java/com/jai/question_service/
│   │   │   ├── QuestionServiceApplication.java      # Spring Boot entry point
│   │   │   ├── controller/
│   │   │   │   └── QuestionController.java          # REST API endpoints
│   │   │   ├── service/
│   │   │   │   └── QuestionService.java             # Business logic layer
│   │   │   ├── dao/
│   │   │   │   └── QuestionDao.java                 # JPA Repository (Data Access)
│   │   │   └── model/
│   │   │       ├── Question.java                    # JPA Entity — full question with answer
│   │   │       ├── QuestionWrapper.java             # DTO — question without answer (for quiz-takers)
│   │   │       └── Response.java                    # DTO — user's submitted answer
│   │   └── resources/
│   │       └── application.properties               # DB config, JPA settings
│   └── test/
│       └── java/com/jai/question_service/
│           └── QuestionServiceApplicationTests.java # Spring context load test
└── README.md
```

---

## 🗄️ Database Schema

**Database:** `microQuestiondb` (MySQL)

The `question` table is auto-created/updated by Hibernate (`ddl-auto=update`):

| Column            | Type         | Constraints        | Description                            |
|-------------------|--------------|--------------------|----------------------------------------|
| `id`              | `INT`        | PK, AUTO_INCREMENT | Unique question identifier             |
| `question_title`  | `VARCHAR`    |                    | The question text                      |
| `option1`         | `VARCHAR`    |                    | First answer option                    |
| `option2`         | `VARCHAR`    |                    | Second answer option                   |
| `option3`         | `VARCHAR`    |                    | Third answer option                    |
| `option4`         | `VARCHAR`    |                    | Fourth answer option                   |
| `right_answer`    | `VARCHAR`    |                    | The correct answer string              |
| `difficultylevel` | `VARCHAR`    |                    | Difficulty: Easy / Medium / Hard       |
| `category`        | `VARCHAR`    |                    | Subject category (e.g., Java, Python)  |

---

## 🔌 API Reference

**Base URL:** `http://localhost:8080/question`

### Public / Admin APIs

#### 1. Get All Questions
```http
GET /question/allQuestions
```
**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "questionTitle": "What is JVM?",
    "option1": "Java Virtual Machine",
    "option2": "Java Version Manager",
    "option3": "Java Variable Method",
    "option4": "None of the above",
    "rightAnswer": "Java Virtual Machine",
    "difficultylevel": "Easy",
    "category": "Java"
  }
]
```

---

#### 2. Get Questions by Category
```http
GET /question/category/{category}
```
**Path Parameter:** `category` — e.g., `Java`, `Python`, `SQL`

**Response:** `200 OK` — Array of `Question` objects filtered by category.

---

#### 3. Add a New Question
```http
POST /question/add
Content-Type: application/json
```
**Request Body:**
```json
{
  "questionTitle": "Which keyword is used to inherit a class in Java?",
  "option1": "implements",
  "option2": "extends",
  "option3": "inherits",
  "option4": "super",
  "rightAnswer": "extends",
  "difficultylevel": "Easy",
  "category": "Java"
}
```
**Response:** `201 Created` — `"success"`

---

### Inter-Service APIs (Called by Quiz Service)

> These endpoints are **not meant for direct client consumption**. They are internal APIs consumed by the **Quiz Service** via OpenFeign.

#### 4. Generate Random Question IDs for a Quiz
```http
GET /question/generate?category=Java&numOfQuestions=5
```
**Query Parameters:**

| Param            | Type    | Description                          |
|------------------|---------|--------------------------------------|
| `category`       | String  | Question category to pick from       |
| `numOfQuestions`  | Integer | Number of random questions to select |

**Response:** `200 OK`
```json
[3, 7, 12, 1, 9]
```
> Uses a **native SQL query** with `ORDER BY RANDOM()` for true random selection.

---

#### 5. Fetch Questions by IDs (Without Answers)
```http
POST /question/getQuetion
Content-Type: application/json
```
**Request Body:**
```json
[3, 7, 12, 1, 9]
```
**Response:** `200 OK` — Returns `QuestionWrapper` DTOs (answers are **stripped out** for quiz integrity):
```json
[
  {
    "id": 3,
    "questionTitle": "What is polymorphism?",
    "option1": "...",
    "option2": "...",
    "option3": "...",
    "option4": "..."
  }
]
```

---

#### 6. Calculate Score
```http
POST /question/getScore
Content-Type: application/json
```
**Request Body:** Array of user responses:
```json
[
  { "id": 3, "response": "Option A" },
  { "id": 7, "response": "Option C" },
  { "id": 12, "response": "Option B" }
]
```
**Response:** `200 OK`
```json
2
```
> Returns the count of correct answers by comparing each `response` against the `rightAnswer` stored in the database.

---

## 📐 Domain Models

### `Question` (JPA Entity)
The core domain entity persisted to MySQL. Contains the full question data **including the correct answer**.

### `QuestionWrapper` (DTO)
A **projection/subset** of `Question` that **excludes** `rightAnswer`, `difficultylevel`, and `category`. Used when serving questions to quiz-takers so the correct answer is never leaked to the client.

### `Response` (DTO)
Represents a user's answer submission — a pair of `(questionId, selectedAnswer)`. Used by the scoring endpoint to evaluate correctness.

---

## 🔄 Inter-Service Communication Flow

```
Quiz Service                           Question Service
    │                                        │
    │  1. POST /quiz/create                  │
    │     { category, numQ, title }          │
    │                                        │
    ├──── GET /question/generate ───────────►│  ← Returns random question IDs
    │     ?category=Java&numOfQuestions=5     │
    │◄──── [3, 7, 12, 1, 9] ────────────────┤
    │                                        │
    │  2. GET /quiz/get/{id}                 │
    │                                        │
    ├──── POST /question/getQuetion ────────►│  ← Returns questions WITHOUT answers
    │     [3, 7, 12, 1, 9]                   │
    │◄──── [QuestionWrapper, ...] ───────────┤
    │                                        │
    │  3. POST /quiz/submit/{id}             │
    │     [{ id, response }, ...]            │
    │                                        │
    ├──── POST /question/getScore ──────────►│  ← Returns score count
    │     [{ id, response }, ...]            │
    │◄──── 4 ────────────────────────────────┤
    │                                        │
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 17** or higher
- **MySQL 8.x** running on `localhost:3306`
- **Maven 3.9+** (or use the included Maven Wrapper)

### 1. Create the MySQL Database

```sql
CREATE DATABASE microQuestiondb;
```

### 2. Configure Database Credentials

Edit `src/main/resources/application.properties` if your MySQL credentials differ:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/microQuestiondb
spring.datasource.username=root
spring.datasource.password=12345
```

### 3. Build & Run

```bash
# Using Maven Wrapper (no global Maven install needed)
./mvnw spring-boot:run

# Or with globally installed Maven
mvn spring-boot:run
```

The service starts on **`http://localhost:8080`**.

### 4. Seed Sample Data

```bash
curl -X POST http://localhost:8080/question/add \
  -H "Content-Type: application/json" \
  -d '{
    "questionTitle": "What is the size of int in Java?",
    "option1": "16 bit",
    "option2": "32 bit",
    "option3": "64 bit",
    "option4": "8 bit",
    "rightAnswer": "32 bit",
    "difficultylevel": "Easy",
    "category": "Java"
  }'
```

### 5. Verify

```bash
curl http://localhost:8080/question/allQuestions
```

---

## ⚙️ Configuration Reference

| Property                              | Value                                     | Purpose                                |
|---------------------------------------|-------------------------------------------|----------------------------------------|
| `spring.application.name`            | `question-service`                        | Service identity for discovery         |
| `spring.datasource.url`              | `jdbc:mysql://localhost:3306/microQuestiondb` | MySQL connection URL              |
| `spring.datasource.driver-class-name`| `com.mysql.cj.jdbc.Driver`                | JDBC driver                            |
| `spring.jpa.hibernate.ddl-auto`      | `update`                                  | Auto-create/update schema on startup   |
| `spring.jpa.show-sql`               | `true`                                    | Log all SQL queries to console         |
| `spring.jpa.open-in-view`           | `false`                                   | Disabled — prevents lazy-loading anti-pattern |

---

## 🧩 Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| **`QuestionWrapper` DTO separates concerns** | The correct answer is never sent to quiz-takers. Only the scoring endpoint accesses `rightAnswer` server-side. |
| **Native SQL for random selection** | `ORDER BY RANDOM() LIMIT :numQ` — JPA's JPQL doesn't support `RANDOM()`, so a native query is used for performant random sampling. |
| **`ResponseEntity` returned from Service layer** | Couples HTTP semantics to the service (debatable), but simplifies the controller to a pure pass-through — a deliberate trade-off for this project's scope. |
| **`ddl-auto=update`** | Convenient for development. In production, this should be replaced with a migration tool like Flyway or Liquibase. |
| **`open-in-view=false`** | Explicitly disabled to avoid the [Open Session in View anti-pattern](https://vladmihalcea.com/the-open-session-in-view-anti-pattern/), preventing unexpected lazy-loading queries outside the transactional context. |
| **Eureka + OpenFeign commented out** | Infrastructure dependencies (service registry) are pre-wired but disabled to allow standalone development and testing. |

---

## 🔮 Future Enhancements

- [ ] Enable **Eureka Client** for service discovery
- [ ] Enable **OpenFeign** for declarative inter-service calls
- [ ] Add **API Gateway** (Spring Cloud Gateway) in front of services
- [ ] Add **pagination** to `GET /allQuestions` for large datasets
- [ ] Introduce **global exception handling** (`@ControllerAdvice`)
- [ ] Replace `ddl-auto=update` with **Flyway** database migrations
- [ ] Add **Swagger/OpenAPI** documentation (`springdoc-openapi`)
- [ ] Containerize with **Docker** + `docker-compose` for MySQL

---

## 📄 License

This project is for educational and portfolio purposes.

---

## 👤 Author

**Jaya Krishna**
- GitHub: [@jayakrishna9655](https://github.com/jayakrishna9655)
