# 实验室设备预约管理系统

## 1. System Overview

The system is a full-stack laboratory equipment reservation platform.

- Frontend: Vue 3, Vite, Vant, Vue Router, Axios
- Backend: Spring Boot 2.7, Spring Security, JWT, MyBatis-Plus
- Database: H2 for development, compatible with MySQL-style schema
- Main roles: normal user and administrator

## 2. System Architecture

```mermaid
flowchart LR
    Browser[Vue 3 Frontend] -->|HTTP JSON| Proxy[Vite API Proxy]
    Proxy --> API[Spring Boot REST API]
    API --> Auth[JWT Authentication]
    API --> Service[Business Services]
    Service --> MyBatis[MyBatis-Plus]
    MyBatis --> DB[(H2 or MySQL)]
    Service --> Notify[Notifications and Chat]
```

## 3. Functional Modules

```mermaid
flowchart TB
    System[Lab Reservation System]
    System --> Auth[Authentication and Registration]
    System --> Equipment[Equipment Management]
    System --> Reservation[Reservation Workflow]
    System --> Community[Comments, Votes, and Chat]
    System --> Admin[Admin Dashboard]
    Admin --> Users[User Management]
    Admin --> Logs[Operation Logs]
    Admin --> Export[Reservation Export]
    Reservation --> Notify[Status Notifications]
```

## 4. Reservation Workflow

```mermaid
stateDiagram-v2
    [*] --> PENDING: User submits reservation
    PENDING --> APPROVED: Admin approves
    PENDING --> REJECTED: Admin rejects
    PENDING --> CANCELLED: User cancels
    APPROVED --> COMPLETED: User marks complete
    REJECTED --> [*]
    CANCELLED --> [*]
    COMPLETED --> [*]
```

## 5. Database Relationship Overview

```mermaid
erDiagram
    USERS ||--o{ RESERVATIONS : creates
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ CHAT_MESSAGES : sends
    USERS ||--o{ CHAT_MESSAGES : receives
    USERS ||--o{ EQUIPMENT_COMMENTS : writes
    EQUIPMENT ||--o{ RESERVATIONS : requested_for
    EQUIPMENT ||--o{ EQUIPMENT_COMMENTS : has
    EQUIPMENT_COMMENTS ||--o{ EQUIPMENT_COMMENTS : replies
    EQUIPMENT_COMMENTS ||--o{ COMMENT_VOTES : receives
    USERS ||--o{ COMMENT_VOTES : casts
    USERS ||--o{ OPERATION_LOGS : performs
```

## 6. Key Business Rules

- A reservation quantity must be greater than zero.
- The end time must be later than the start time.
- A reservation cannot start in the past.
- Overlapping pending and approved reservations consume equipment quantity.
- Only pending reservations can be cancelled.
- Only approved reservations can be completed.
- Only administrators can manage equipment, approve reservations, view logs, and access the dashboard.
- A user can only view their own reservations.
- A user can cast one vote per comment and switch between like and dislike.
- Chat sender identity is derived from the JWT instead of trusting the request body.

## 7. Demonstration Script

1. Login as `user` and open the equipment list.
2. Search for an equipment item and open its details.
3. Add a comment, reply to a comment, like, and dislike.
4. Submit a reservation with a future time range.
5. Open notifications and online chat.
6. Login as `admin` in a separate browser session.
7. Open the dashboard and inspect filtered statistics.
8. Approve or reject a pending reservation.
9. Open user management and operation logs.
10. Export reservation data and verify the reservation status.

## 8. Defense Highlights

- Role-based authorization is enforced by Spring Security, not only by frontend route guards.
- JWT authentication prevents the client from choosing another sender or reservation owner.
- Reservation conflict validation protects time-slot quantity.
- Passwords created through registration are stored with BCrypt hashing.
- Database initialization scripts make the development environment reproducible.
- Unit tests cover chat message validation and persistence preparation.
