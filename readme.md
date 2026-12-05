# NotifyX — Notification-as-a-Service Platform

NotifyX is a developer-focused notification platform that allows applications to send and manage notifications through a simple REST API.

Instead of implementing email delivery, retry handling, and notification tracking separately in every application, developers can integrate NotifyX and manage these responsibilities from one place.

The platform uses asynchronous processing with Apache Kafka to handle notification requests reliably and efficiently.

## Key Features

- **Developer Authentication:** Secure registration and login using Spring Security and JWT.
- **Application Management:** Register and manage multiple applications from one dashboard.
- **API Key Management:** Generate, regenerate, and revoke API keys for individual applications.
- **REST API Integration:** Allow external applications to submit notification requests.
- **Email Notifications:** Send dynamic emails using reusable templates.
- **Asynchronous Processing:** Process notification requests using Apache Kafka.
- **Notification Tracking:** Track notification status such as Pending, Processing, Sent, and Failed.
- **Retry Mechanism:** Retry failed notification deliveries.
- **Dead Letter Queue (DLQ):** Keep track of messages that cannot be processed successfully.
- **Dashboard:** View applications, notification history, delivery status, and basic statistics.
- **Admin Monitoring:** Provide a simple administrative view for monitoring platform activity.

## How NotifyX Works

NotifyX acts as a central notification service for other applications.

For example, imagine an application called Sniply that allows users to share code snippets.

When someone shares a snippet with another person, Sniply's backend sends a request to NotifyX with the recipient's email address and the required notification data.

NotifyX processes the request and sends the email.

### Notification Flow

1. A developer registers and logs in to NotifyX.
2. The developer registers an application, such as Sniply.
3. NotifyX generates a unique API key for that application.
4. The developer integrates the API key into their application's backend.
5. Whenever the application needs to send an email, it calls the NotifyX REST API.
6. NotifyX validates the API key and stores the notification request.
7. The request is published to an Apache Kafka topic.
8. A Kafka consumer processes the notification.
9. The email is sent using Spring Mail and SMTP.
10. NotifyX updates the notification status and makes the result available on the dashboard.

## Architecture

NotifyX follows a **Modular Monolith Architecture** for the initial version. Its backend is built as one Spring Boot application with clearly separated modules. Kafka handles asynchronous notification processing.

```mermaid
flowchart TD
    A["External Application<br/>(Sniply, ShopKart, etc.)"]
    B["NotifyX REST API"]
    C["API Key Validation"]
    D["Notification Service"]
    E[("PostgreSQL")]
    F["Apache Kafka"]
    G["Notification Consumer / Worker"]
    H["Email Service<br/>(Spring Mail + SMTP)"]
    I["Notification Status Update"]
    J["React Dashboard"]
    K["Developer / Admin"]

    A --> B
    B --> C
    C --> D
    D --> E
    D --> F
    F --> G
    G --> H
    H --> I
    I --> E
    E --> J
    K --> J
```

### Architecture Components

| Component | Responsibility |
|---|---|
| React Dashboard | Developer interface for managing applications and viewing notifications |
| Spring Boot Backend | Handles REST APIs, authentication, application management, and notification requests |
| Spring Security + JWT | Secures developer dashboard APIs |
| API Key Authentication | Authenticates external applications sending notifications |
| PostgreSQL | Stores users, applications, API keys, templates, and notification records |
| Apache Kafka | Transfers notification events for asynchronous processing |
| Notification Consumer | Consumes events and handles email delivery |
| Spring Mail + SMTP | Sends email notifications |
| Retry and DLQ | Handles unsuccessful notification processing |

## Technology Stack

### Backend

- **Java 21** — Primary programming language.
- **Spring Boot** — Backend application framework.
- **Spring Web** — REST API development.
- **Spring Data JPA / Hibernate** — Database operations and ORM.
- **Spring Security** — Application security.
- **JWT** — Token-based developer authentication.
- **Spring Kafka** — Kafka producer and consumer integration.
- **Spring Validation** — Request validation.
- **Spring Mail** — Email delivery.
- **Maven** — Dependency and build management.

### Database and Messaging

- **PostgreSQL** — Relational database.
- **Apache Kafka** — Asynchronous event processing.
- **Flyway** — Database schema migrations.

### Frontend

- **React** — User interface.
- **Vite** — Frontend development and build tool.
- **Tailwind CSS** — Styling.
- **Axios** — HTTP requests.
- **React Router** — Frontend navigation.


### DevOps and Tools

- Docker
- Docker Compose
- Git and GitHub
- GitHub Actions (planned)
- Swagger / OpenAPI

### Email Testing

- Mailpit — Local SMTP testing and email preview.
- SMTP — Email delivery configuration.

## Authentication and API Security

NotifyX uses two separate authentication mechanisms.

**1. Developer Dashboard Authentication**

Developers register and log in using their email and password. After successful login, they receive a JWT that is used to access protected dashboard APIs.

**2. Application API Key Authentication**

Every registered application receives its own API key. External applications use this key when submitting notification requests.

Each API key is associated with a specific application, ensuring that notification records remain isolated between applications.

API keys will be stored securely, and sensitive values will not be exposed in notification logs.

## Example API Request

External applications can submit notification requests using the following endpoint:

**Endpoint**

`POST /api/v1/notifications`

**Headers**

```http
Content-Type: application/json
X-API-KEY: nx_live_your_api_key
```

**Request Body**

```json
{
  "recipient": "rahul@gmail.com",
  "subject": "Someone shared a snippet with you",
  "templateCode": "SNIPPET_SHARED",
  "data": {
    "senderName": "Ajeet",
    "snippetUrl": "https://sniply.com/p/abc123"
  }
}
```

**Example Response**

```json
{
  "notificationId": "ntf_123456",
  "status": "PENDING",
  "message": "Notification accepted successfully"
}
```

The notification is accepted and queued for asynchronous processing. The response does not mean that the email has already been delivered.

## Notification Status Lifecycle

A notification moves through different statuses during processing.

| Status | Description |
|---|---|
| PENDING | Request accepted and waiting for processing |
| PROCESSING | Notification is being processed |
| SENT | Email successfully sent |
| FAILED | Delivery failed |
| RETRYING | Failed delivery is being retried |

Failed notifications may be retried according to the configured retry policy. Messages that exceed the retry limit can be moved to a Dead Letter Queue for further inspection.

## Core Modules

The backend will be organized into the following logical modules:

| Module | Responsibility |
|---|---|
| Authentication | Developer registration, login, and JWT management |
| User Management | Developer account management |
| Application Management | Register applications and manage API keys |
| Notification | Accept and manage notification requests |
| Template Management | Create and manage reusable email templates |
| Kafka Processing | Publish and consume notification events |
| Email Service | Render templates and send emails |
| Retry Management | Handle failed deliveries and DLQ processing |
| Dashboard | Provide notification history and statistics |
| Admin | Basic platform monitoring |

## Database Overview

The initial database design will include the following entities:

- **User:** Stores developer account information.
- **Application:** Stores applications registered by developers.
- **ApiKey:** Stores application API key information and its status.
- **EmailTemplate:** Stores reusable email templates.
- **Notification:** Stores notification requests, status, and delivery information.

Each application belongs to a developer, and each notification is associated with the application that submitted it.

This relationship ensures that developers can only access notification records belonging to their own applications.

## Project Structure

The backend will follow a feature-based package structure to keep responsibilities separated.

```text
notifyx/
│
├── backend/
│   └── src/main/java/com/notifyx/
│       ├── auth/
│       ├── user/
│       ├── application/
│       ├── apikey/
│       ├── notification/
│       ├── template/
│       ├── kafka/
│       ├── email/
│       ├── retry/
│       ├── dashboard/
│       ├── admin/
│       └── config/
│
├── frontend/
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── services/
│       ├── hooks/
│       └── routes/
│
├── docker/
│
├── docker-compose.yml
├── .gitignore
└── README.md
```

The structure may evolve as the application grows.

## Development Roadmap

NotifyX will be developed incrementally, focusing on understanding and implementing each component properly.

- [ ] **Phase 1 — Project Setup:** Initialize Spring Boot, React, PostgreSQL, Docker, and database migrations.
- [ ] **Phase 2 — Authentication:** Implement developer registration, login, JWT, and Spring Security.
- [ ] **Phase 3 — Application Management:** Register applications and implement API key generation, validation, and revocation.
- [ ] **Phase 4 — Notification API:** Build notification request APIs, validation, and database persistence.
- [ ] **Phase 5 — Kafka Integration:** Implement Kafka producers, consumers, and asynchronous processing.
- [ ] **Phase 6 — Email Delivery:** Integrate Spring Mail, SMTP, and reusable email templates.
- [ ] **Phase 7 — Reliability:** Implement retries, failed notification handling, and Dead Letter Queue.
- [ ] **Phase 8 — Dashboard:** Build the React dashboard for applications, notifications, and basic analytics.
- [ ] **Phase 9 — Testing and Deployment:** Add automated tests, Docker Compose configuration, API documentation, and deployment.

## Running the Project

The project will use Docker Compose to manage infrastructure services such as PostgreSQL, Kafka, and Mailpit.

Once the backend and frontend are configured, the application will be runnable locally using the project setup instructions.

Detailed installation and execution commands will be added as development progresses.

## Future Enhancements

The initial version will focus on email notifications. Possible future improvements include:

- SMS and WhatsApp notifications.
- Webhook notifications.
- Multiple email provider integrations.
- Notification scheduling.
- Rate limiting and usage quotas.
- Advanced analytics and reporting.
- Multi-channel notification management.

These features are outside the initial MVP scope.

## Project Goals

The main goal of NotifyX is to build a practical backend-focused application while learning and applying real-world software engineering concepts.

Through this project, the focus will be on:

- Designing and developing REST APIs.
- Implementing authentication and API key security.
- Working with relational databases.
- Understanding asynchronous processing with Apache Kafka.
- Implementing reliable email delivery.
- Handling retries and failures.
- Building a frontend dashboard.
- Testing, containerization, and deployment.

---

**NotifyX — One API. Multiple Applications. Centralized Notifications.**