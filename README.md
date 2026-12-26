# Roomiez – Flatmate & Roommate Discovery Platform

*Find your space. Find your people.*

## Project Overview

Roomiez is a full-stack web application designed to help users discover compatible roommates and flatmates based on lifestyle preferences, location, budget and living habits.

Unlike traditional roommate discovery platforms, Roomiez focuses on compatibility and mutual interest before connecting users.

## Key Features

- User registration and login
- JWT-based authentication
- User profile management
- Preference-based roommate discovery
- Explainable compatibility scoring
- Like, skip and restore profiles
- Mutual matching
- Discussion requests
- Real-time chat and notifications
- User dashboard
- Responsive user interface

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React.js |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| Communication | REST APIs, WebSocket |
| Build Tools | Maven, npm |

## System Architecture

React Frontend → REST APIs → Spring Boot Backend → PostgreSQL

The backend is organized into separate packages for controllers, services, repositories, entities, configurations and exception handling.

## Getting Started

### Prerequisites

- Java 21
- Maven
- Node.js and npm
- PostgreSQL

### Database Setup

Create a PostgreSQL database named `roomiez`.

### Backend Setup

Configure the following environment variables:

- `DB_USER`
- `DB_PASSWORD`
- `JWT_SECRET`

Navigate to the backend directory and run:

```bash
mvn spring-boot:run
```

### Frontend Setup

Navigate to the frontend directory and run:

```bash
npm install
npm run dev
```

## Security

Database credentials and JWT secrets are managed through environment variables rather than hardcoded in the source code.

## Project Purpose

Roomiez was developed as an MCA capstone project to demonstrate practical full-stack development, REST API design, authentication, relational database management and compatibility-based matching.

## Developer

**Netal Riswal**

MCA – University of Mumbai

Java Backend Developer