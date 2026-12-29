# GateKeeper – API Management & Analytics Platform

GateKeeper is a backend-focused API Management and Gateway platform built using Java and Spring Boot. It provides centralized API route management, request forwarding, traffic control, idempotency, header transformation, and API usage analytics through a microservices-based architecture.

The platform separates API management, request processing, and analytics into independent services.

## Architecture

```text
                 API Consumer
                      |
                      v
               Smart Gateway
                  :8080
                      |
          +-----------+-----------+
          |           |           |
          v           v           v
      Routing     Rate Limit   Idempotency
          |        (Redis)       (Redis)
          |           |           |
          +-----------+-----------+
                      |
                      v
                Header Rules
                      |
                      v
                Target Backend
                      |
                      v
                  Response
                      |
             +--------+--------+
             |                 |
             v                 v
         API Client         Kafka
                               |
                               v
                       Analytics Service
                            :8082
                               |
                               v
                         MongoDB Atlas


        API Management Service
                :8081
                   |
             Route Management
                   |
                  Kafka
                   |
                   v
             Smart Gateway
```

## Microservices

### 1. API Management Service

Responsible for centralized API and route configuration.

Responsibilities:
- Manage API routes.
- Maintain route configurations.
- Configure organization-specific routes.
- Manage request and response header rules.
- Publish configuration change events through Kafka.

### 2. Smart Gateway Service

Acts as the entry point for incoming API requests.

Responsibilities:
- Dynamic route matching.
- Forward requests to target backend services.
- Redis-based rate limiting.
- Request idempotency.
- Request and response header transformation.
- Response handling.
- Publish analytics events to Kafka.

### 3. Analytics Service

Responsible for consuming gateway analytics events and persisting them in MongoDB.

Responsibilities:
- Consume analytics events from Kafka.
- Store request information in MongoDB.
- Record response status and response time.
- Maintain organization-wise and route-wise analytics data.

## Key Features

### Dynamic API Routing
- Routes are managed centrally instead of being hardcoded.
- Supports configurable path patterns.
- Routes can be updated dynamically.
- Kafka-based configuration synchronization.

### Redis Rate Limiting
- Enforces configurable request limits.
- Uses Redis for distributed request counters.
- Helps protect backend services from excessive traffic.

### Request Idempotency
- Supports idempotency for POST requests.
- Uses Redis to maintain request processing states.
- Prevents duplicate processing.
- Uses SHA-256 request body hashing.
- Replays previously stored responses for matching requests.
- Returns HTTP 409 for conflicting or in-progress requests.

### Header Rules
- Supports request and response header transformations.
- Supports ADD, REMOVE, and REPLACE actions.
- Allows route-specific header configuration.

### Event-Driven Architecture
- Uses Apache Kafka for asynchronous communication.
- Synchronizes gateway route configurations.
- Publishes analytics events without blocking the main request flow.

### API Analytics
- Captures organization ID and route ID.
- Records HTTP method and request path.
- Stores response status.
- Measures response time.
- Persists analytics events in MongoDB.

## Technology Stack

| Category | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2 |
| Database | PostgreSQL |
| Analytics Database | MongoDB Atlas |
| Caching | Redis |
| Messaging | Apache Kafka |
| Build Tool | Maven |
| Containerization | Docker & Docker Compose |
| IDE | IntelliJ IDEA |

## Project Structure

```text
Gatekeeper/
│
├── api-management-service/
│   └── src/
│
├── smart-gateway-service/
│   └── src/
│
├── analytics-service/
│   └── src/
│
├── compose.yaml
├── .gitignore
└── README.md
```

## Service Ports

| Service | Port |
|---|---:|
| Smart Gateway Service | 8080 |
| API Management Service | 8081 |
| Analytics Service | 8082 |
| Kafka | 9092 |
| Redis | 6379 |

## Getting Started

### Prerequisites

- Java 25+
- Maven
- Docker Desktop
- PostgreSQL
- MongoDB Atlas account

### 1. Clone the Repository

```bash
git clone https://github.com/abhishek7840/Gatekeeper.git

cd Gatekeeper
```

### 2. Start Kafka and Redis

```bash
docker compose up -d
```

### 3. Configure Environment Variables

Configure the required database connection details and credentials in your IDE run configurations or environment.

For Analytics Service:

```text
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>/<database>
```

Configure PostgreSQL connection details for API Management Service as well.

Do not commit actual credentials or connection strings containing passwords.

### 4. Start the Services

Run each Spring Boot application separately using IntelliJ IDEA or Maven.

```bash
mvn spring-boot:run
```

Start the services in this order:

1. API Management Service
2. Smart Gateway Service
3. Analytics Service

Ensure PostgreSQL and MongoDB Atlas are accessible before starting the respective services.

## Analytics Event Example

Example event published by Smart Gateway:

```json
{
  "organizationId": 11,
  "routeId": 5,
  "method": "POST",
  "requestPath": "/zom/payment",
  "responseStatus": 200,
  "responseTime": 176,
  "timestamp": "2026-12-27T02:45:57"
}
```

The Analytics Service consumes this event from Kafka and saves it in MongoDB.

## Request Processing Flow

1. Client sends an API request to Smart Gateway.
2. Gateway identifies the matching route.
3. Rate limiting checks the configured request limit.
4. Idempotency checks whether the request has already been processed.
5. Request header rules are applied.
6. Gateway forwards the request to the target backend.
7. Response header rules are applied.
8. Gateway publishes an analytics event to Kafka.
9. Analytics Service consumes the event and stores it in MongoDB.

## Future Enhancements

- React-based analytics dashboard.
- Real-time API monitoring.
- Advanced usage reports.
- Additional observability and monitoring.
- Improved gateway fault tolerance.

---

**GateKeeper** – Building a centralized, event-driven API Management and Analytics Platform using Java and Spring Boot.
