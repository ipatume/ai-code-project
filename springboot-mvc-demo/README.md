# Spring Boot MVC Demo

Minimal MVC CRUD with Thymeleaf + JPA (H2).

## Requirements
- Java 21+
- Maven 3.9+

## Run
```bash
mvn spring-boot:run
```

Open:
- http://localhost:8080/tasks

H2 console:
- http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:demo`
  - User: `sa`, password blank

## Structure
- `Task` entity (title/description/dueDate/status/important)
- Controller at `/tasks`
- Templates under `templates/tasks`

Enjoy!


## Security & Auth (JWT + Lockout)
- POST `/auth/login` (form or JSON) — ออก JWT + ตั้งคุกกี้ `ACCESS_TOKEN` (HttpOnly)
- ล้มเหลว 5 ครั้ง → lock account (HTTP 423 เมื่อพยายามล็อกอิน)
- POST `/auth/logout` — ลบคุกกี้แล้ว redirect ไป `/login`
- Permissions:
  - `DASHBOARD_VIEW`, `TASK_READ`, `TASK_WRITE`, `USER_MANAGE` (มาจาก `Role`)
- Menu แสดง/ซ่อนด้วย `thymeleaf-extras-springsecurity6`

## Users Admin
- `/admin/users` (ต้องมี `USER_MANAGE`) CRUD ผู้ใช้งาน + ปลดล็อก

## Seed Accounts
- admin / admin123 (Role=ADMIN)
- user / user123 (Role=USER)

## หลัง Login
- redirect ไป `/dashboard`


## Run with Docker & MySQL
Make sure Docker is running, then:

```bash
docker compose up --build
# App: http://localhost:8080
# DB:  localhost:3306  (db: mvcdemo / user: mvcdemo / pass: mvcdemo)
```

### Profiles
- Default dev: **H2** (when running `mvn spring-boot:run`)
- Docker: **MySQL** via profile `mysql` (see `application-mysql.yml`)

### Override DB or Secrets
You can override via environment variables:
```
DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASS, SPRING_PROFILES_ACTIVE, security.jwt.secret
```

