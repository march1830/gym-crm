# Gym CRM

Core microservice of the Gym CRM system responsible for managing trainees, trainers, training sessions, and JWT authentication.

## Architecture

This repository works alongside two sibling microservices:
- **gym-crm** (port `8080`): Core REST API, PostgreSQL + Flyway, JWT security, ActiveMQ producer.
- **[workload-service](https://github.com/march1830/workload-service)** (port `8081`): Consumes training workload events from ActiveMQ (`workload.topic`) and aggregates trainer hours in MongoDB.
- **[discovery-service](https://github.com/march1830/discovery-service)** (port `8761`): Netflix Eureka service registry.

## Tech Stack

- Java 21, Spring Boot 3.2.5, Spring Cloud 2023.0.1
- Spring Data JPA, PostgreSQL, Flyway
- Spring Security + JJWT + Caffeine (login brute-force protection)
- ActiveMQ (JMS messaging)
- Spring Boot Actuator & Micrometer Prometheus metrics

## Prerequisites & Running with Docker Compose

`docker-compose.yml` expects `workload-service` and `discovery-service` to be cloned in sibling directories and pre-built into `target/*.jar`:

```bash
git clone https://github.com/march1830/gym-crm.git
git clone https://github.com/march1830/workload-service.git
git clone https://github.com/march1830/discovery-service.git

# Build JARs for each service
mvn -f gym-crm/pom.xml clean package -DskipTests
./workload-service/mvnw -f workload-service/pom.xml clean package -DskipTests
./discovery-service/mvnw -f discovery-service/pom.xml clean package -DskipTests

# Start the full stack (PostgreSQL, MongoDB, ActiveMQ, Eureka, gym-crm, workload-service)
cd gym-crm
docker compose up --build
```

## Main API Endpoints

- `POST /api/register/trainee`, `POST /api/register/trainer` — public registration
- `POST /api/auth/login`, `POST /api/auth/logout` — JWT authentication
- `PUT /api/credentials/change` — change password
- `/api/trainees/**` — trainee profile management, assigned trainers, training history
- `/api/trainers/**` — trainer profile management and training history
- `POST /api/trainings` — add a training session and publish a workload event
- `GET /api/training-types` — list training types
- `/actuator/health`, `/actuator/prometheus` — health & metrics
