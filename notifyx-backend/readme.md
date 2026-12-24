# NotifyX Backend

**One API. Multiple Applications. Centralized Notifications.**

A notification service built with Spring Boot, Kafka and PostgreSQL.

Because sending emails shouldn't require a PhD.

## Features

- JWT Authentication
- Application & API Key Management
- Email Templates with Dynamic Data
- Email Delivery using Spring Mail
- Asynchronous Processing with Kafka
- Automatic Retries & Dead Letter Topic
- Notification Status Tracking

## Tech Stack

Java • Spring Boot • Spring Security • PostgreSQL • Kafka • Flyway • Docker • Maven

## Getting Started

Start services:

```bash
docker compose up -d
```

Run backend:

```bash
cd notifyx-backend
mvn spring-boot:run
```

Backend: `http://localhost:8080`

Mailpit: `http://localhost:8025`

## Status

Backend core implemented and tested.

Frontend coming soon.

*If an email fails, we retry. If it fails again, we blame the SMTP server.*

**Built with code, caffeine, and unnecessary debugging.**