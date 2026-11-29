# FindIt Backend (Java Spring Boot)

Smart Lost and Found Management System. Plain Java matching (no LLM, no image comparison), in-app notifications only.

## Requirements
JDK 17+, Maven, MySQL 8 (running on localhost:3306).

## Run
1. Open `src/main/resources/application.properties` and set your MySQL username and password.
   The database `findit` and all tables are created automatically on first run.
2. `mvn spring-boot:run`  (or run `FinditApplication` from IntelliJ / VS Code)
3. API is at http://localhost:8080


## Main API
| Method | URL | Who | Purpose |
|---|---|---|---|
| POST | /api/auth/register, /login | public | returns JWT token |
| POST | /api/items | owner | register item (creates QR token) |
| GET | /api/items/{id}/qr?download=true | owner | QR PNG |
| GET / POST | /api/scan/{token} | public | finder scans QR, picks location, owner is notified |
| POST | /api/items/{id}/received | owner | "I Received My Item" (QR flow) |
| POST | /api/found | finder | report found item (2-6 private features) |
| POST | /api/found/{id}/photo | finder | photo (display only) |
| POST | /api/lost | owner | report lost item, returns top 2 candidates |
| POST | /api/verify/start | owner | start quiz for a candidate |
| POST | /api/verify/{sessionId}/answer | owner | answer current question |
| GET | /api/found/{id}/location | owner | only after quiz passed |
| POST | /api/found/{id}/received | owner | "I Received My Item" (matching flow) |
| GET | /api/notifications, /unread-count | any user | bell icon |

Send the token as `Authorization: Bearer <token>`.

## Rules implemented
- Top 2 candidates only, even if 15+ similar items exist
- Quiz attempts = floor(Q/2); a wrong answer ends the attempt at once; next attempt restarts from question 1
- Location hidden until every answer is correct; answers are checked on the server only
