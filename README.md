# AI Pricing Simulation Engine

A production-style, multi-module platform for ingesting pricing files, validating incoming data, comparing pricing scenarios, and surfacing audit-friendly results through a secure web experience.

## Project Overview

This repository combines a Java/Spring Boot backend with a React/Vite frontend to support pricing operations workflows such as file ingestion, scenario comparison, and audit review. It is designed to be container-friendly for local development and deployment platforms such as Railway and Docker.

## Architecture Diagram

```mermaid
flowchart LR
    A[React Frontend] --> B[Spring Boot API]
    B --> C[(PostgreSQL)]
    B --> D[File Storage]
    B --> E[Audit / Security Services]
```

## Tech Stack

- Backend: Java 21, Spring Boot, Spring Security, Spring Data JPA
- Frontend: React, TypeScript, Vite, Tailwind CSS
- Database: PostgreSQL
- API: OpenAPI / Swagger
- Containerization: Docker Compose

## Features

- CSV file upload and validation
- Pricing scenario comparison and delta reporting
- Secure authentication and role-based access
- Health endpoints and container-ready deployment
- OpenAPI documentation for backend endpoints

## Screenshots

Placeholder for application screenshots:
- Dashboard view
- Upload workflow
- Scenario comparison results

## Local Setup

1. Clone the repository.
2. Copy the environment template:
   ```bash
   cp .env.example .env
   cp frontend/.env.example frontend/.env
   ```
3. Update the environment values for your local machine.
4. Start the backend and database:
   ```bash
   docker compose up -d postgres
   mvn clean install -DskipTests
   mvn spring-boot:run -pl pricing-ingestion-service
   ```
5. Start the frontend:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## Docker Setup

```bash
docker compose up --build
```

The application will be available at:
- Frontend: http://localhost:3000
- Backend: http://localhost:8080

## API Documentation

The backend exposes OpenAPI documentation and Swagger UI.

- Swagger UI: http://localhost:8080/swagger-ui
- OpenAPI JSON: http://localhost:8080/api-docs

## Future Roadmap

- Expand comparison workflows and reporting
- Add richer audit history and notifications
- Improve deployment automation and observability

## Deployment Instructions

This project is prepared for container-based deployment and can be deployed to platforms such as Railway or Docker hosts.

Recommended steps:
1. Set the required environment variables in your deployment platform.
2. Ensure the database service is reachable.
3. Start the application using the provided Docker configuration or the Maven entrypoint.

## Testing

```bash
mvn test -pl pricing-ingestion-service -am
```
