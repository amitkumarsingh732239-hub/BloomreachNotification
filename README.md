# Notification Center

## Problem Statement
Build a notification center used by internal services to send system notifications to platform users through web and email channels.

## Requirements Covered
- Multiple services can send notifications
- Audience can be resolved by user, group, label, or all users
- Notifications support WEB and EMAIL channels
- Channels are extensible
- Web notifications can be marked as read
- Notifications support actions such as Retry / View Details
- Near real-time delivery using scheduler
- Delivery state is persisted for reliability

## Architecture
Internal Service
-> Notification API
-> Notification Service
-> Audience Resolver
-> Notification DB
-> Dispatch Scheduler
-> Channel Dispatcher
-> Web / Email Channel

## Tech Stack
- Java 17
- Spring Boot
- Spring Data JPA
- H2 Database
- JUnit 5
- Mockito / Spring Boot Test

## Design Patterns Used
- Strategy Pattern for Audience Resolution
- Strategy Pattern for Notification Channels
- Repository Pattern for persistence
- DTO Pattern for API layer

## Exactly Once Delivery Approach
Notifications are first persisted in the database as recipient-specific delivery records with PENDING status.
The dispatcher picks only PENDING records, sends them through the configured channel, and updates the status to SENT.
This avoids losing notifications and prevents repeated dispatching of already sent notifications.

## API Endpoints
POST /api/v1/notifications
POST /api/v1/notifications/dispatch
GET /api/v1/notifications/me
GET /api/v1/notifications/me/unread-count
PATCH /api/v1/notifications/{notificationId}/read

## How to Run
mvn spring-boot:run

## How to Test
mvn test

## H2 Console
http://localhost:8080/h2-console

JDBC URL:
jdbc:h2:mem:notificationdb

Username:
sa

Password:
empty

HighLevelDiagram/Project Flow:
<img height="800" src="HLD.png" width="800"/>

