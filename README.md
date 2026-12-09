# Evently — Full Application Setup & Run Guide

This guide explains how to run the Evently Event Management & Registration Platform on Windows using **MySQL Command Line, Spring Boot, and React/Vite**. It covers the complete local workflow for Modules 1–11.

> **Important:** The application has been run locally by the project owner, including the organizer dashboard, event creation, publishing, and the public registration page. A registration attempt previously returned `409 Registration has not started`; set a valid registration start/end window before testing. This guide is a local runbook, not a claim that every production-readiness test has passed.

## 1. Application modules

1. Organization registration and authentication
2. Organization dashboard
3. Event creation and event details
4. Landing page builder
5. Dynamic registration form builder
6. Ticket categories and capacity
7. Event publishing and public URL
8. Public participant registration
9. Event management and participant export
10. Platform admin (bonus)
11. Responsive UI/UX across the application

## 2. Required software

Install and verify:

- JDK 17 (Spring Boot 3.5 requires Java 17 or later)
- Apache Maven 3.9+
- Node.js 20+ and npm
- MySQL Server 5.7+ (MySQL 8 is also supported by the project dependencies)
- Eclipse/STS or IntelliJ (optional)
- Docker Desktop only if you want to run Mailpit or the full Docker Compose stack

Check versions in Windows CMD:

```cmd
java -version
mvn -version
node -v
npm -v
mysql --version
```

## 3. Extract the project

1. Extract the project ZIP to a simple path, for example `C:\Projects\event-platform-module-1`.
2. Open that extracted folder in VS Code/Eclipse.
3. The folder should contain `backend`, `frontend`, `docs`, `docker-compose.yml`, and this `README.md`.

Do not run Maven from the project root. Run Maven inside `backend`, and npm inside `frontend`.

## 4. Create and configure the MySQL database

Open **MySQL 5.7 Command Line Client** and log in. At the `mysql>` prompt, execute:

```sql
CREATE DATABASE IF NOT EXISTS event_platform
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE event_platform;
```

If the database/tables already exist from an earlier run, convert the existing schema so emoji and other Unicode characters in landing-page JSON can be stored:

```sql
ALTER DATABASE event_platform
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

ALTER TABLE events
  CONVERT TO CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

Verify the `landing_config` column:

```sql
SHOW FULL COLUMNS FROM events LIKE 'landing_config';
SHOW CREATE TABLE events;
```

Expected: `landing_config` should show `utf8mb4_unicode_ci`, and the `events` table should end with `DEFAULT CHARSET=utf8mb4`.

If `events` does not exist yet, just create the database; Hibernate creates/updates local development tables when the backend starts.

### MySQL username/password

The default settings in `backend/src/main/resources/application.yml` are:

- Username: `root`
- Password: `root`
- Database: `event_platform`
- Port: `3306`

If your MySQL root password is different, set environment variables before starting the backend, or update the local values in `application.yml` (do not commit real credentials):

```cmd
set DB_USERNAME=root
set DB_PASSWORD=YOUR_MYSQL_PASSWORD
set DB_URL=jdbc:mysql://localhost:3306/event_platform?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
```

The `set` commands apply only to the current CMD window. Keep this window open and start the backend from it.

## 5. Start email testing service (Mailpit)

Email verification, password reset, and notification flows need an SMTP server. For local development, Mailpit is used.

If Docker Desktop is installed and running, open a separate CMD in the project root:

```cmd
docker compose -f docker-compose.mail.yml up -d
```

Mailpit web inbox:

- `http://localhost:8025`
- SMTP host: `localhost`
- SMTP port: `1025`

Keep Mailpit running while testing email features. If you do not start Mailpit, backend email operations may fail because the default SMTP host/port are `localhost:1025`.

## 6. Start the Spring Boot backend

Open a new Windows CMD window:

```cmd
cd /d C:\Projects\event-platform-module-1\backend
```

If your MySQL credentials differ from the defaults, set them in this same CMD window:

```cmd
set DB_USERNAME=root
set DB_PASSWORD=YOUR_MYSQL_PASSWORD
set DB_URL=jdbc:mysql://localhost:3306/event_platform?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
set MAIL_HOST=localhost
set MAIL_PORT=1025
set FRONTEND_URL=http://localhost:5173
set CORS_ALLOWED_ORIGIN=http://localhost:5173
```

Start the backend:

```cmd
mvn clean spring-boot:run
```

Wait until the console shows a line similar to:

```text
Tomcat started on port 8080
Started EventPlatformApplication
```

Backend base URL: `http://localhost:8080`

Keep this CMD window open.

### Backend tests

Before considering a build successful, run:

```cmd
cd /d C:\Projects\event-platform-module-1\backend
mvn clean test
```

Do not ignore compilation or test failures. Copy the first `BUILD FAILURE` error and the relevant `Caused by` section when asking for help.

## 7. Start the React frontend

Open another Windows CMD window:

```cmd
cd /d C:\Projects\event-platform-module-1\frontend
npm ci
npm run dev
```

Vite should show a local URL, normally:

```text
http://localhost:5173
```

Open that URL in Chrome or Edge. Keep the frontend CMD window open.

### Frontend production build check

In the frontend CMD window (stop Vite with `Ctrl+C` first if needed):

```cmd
npm run build
```

A successful build creates the `dist` folder. Fix any build errors before submission.

## 8. First-time organization account setup

1. Open `http://localhost:5173`.
2. Choose **Create an account**.
3. Enter organization details and register.
4. Open Mailpit at `http://localhost:8025`.
5. Open the verification email and follow its verification link/token flow.
6. Return to the application and sign in.
7. Open Account Settings and verify/update the organization profile if needed.

If the verification email does not arrive, confirm Mailpit is running and check the backend console for SMTP errors.

## 9. End-to-end organizer workflow (Modules 2–7 and 9)

1. Sign in to the organization account.
2. Confirm the organization dashboard loads at `/dashboard`.
3. Select **Create new event**.
4. Complete Event Details: name, category, description, start/end date and time, venue/mode, organizer/contact information, and optional images.
5. Configure the Landing Page: title, subtitle, sections, visibility/order, and presentation settings.
6. Configure the Registration Form: fields, field types, required flags, and choices as needed.
7. Configure Tickets & Capacity: create at least one ticket category and set capacity. This project uses free tickets; no payment gateway is configured.
8. On Review & Publish, click **Save event & configuration**.
9. Verify the generated public URL.
10. Click **Publish event**. Saving a draft and publishing are separate actions.
11. Open the public URL in an Incognito window to test as an unauthenticated visitor.
12. Open Event Management from the organizer dashboard to view metrics and participants.

### Important: Registration window

If a public registration attempt returns:

```text
409 CONFLICT - Registration has not started
```

then the event's `registration_start` is in the future or is not configured as expected. Edit the event and set:

- Registration Start: a date/time at or before the current local time
- Registration End: a future date/time
- Event Start: after registration start

Save the event configuration again. Ensure the event is published, then retry the public registration.

## 10. Test public participant registration (Module 8)

1. Copy the event's public URL from the Review & Publish screen.
2. Open it in an Incognito/private browser window (do not use the organizer session).
3. Fill in the attendee name, email, phone, any configured custom fields, and ticket category.
4. Click **Complete free registration**.
5. Confirm that the UI shows a successful registration/confirmation response and registration code.
6. Return to the organizer session and open that event's **Manage** page.
7. Confirm the participant appears in the Participants list with the expected details.
8. Confirm registration count and remaining capacity update.
9. Test participant search and CSV export.

A published event does not automatically create registrations. A visitor must submit the public registration form.

## 11. Platform admin setup (Module 10 bonus)

There is no public admin signup. First create and verify a normal organization account. Then, from MySQL Command Line, promote only the intended local test account:

```sql
USE event_platform;

UPDATE organizations
SET role = 'PLATFORM_ADMIN'
WHERE email = 'YOUR_VERIFIED_ADMIN_EMAIL';
```

Sign out and sign in again so the new role is reflected in the authentication token/session. Open:

```text
http://localhost:5173/admin
```

Do not publish admin setup SQL, credentials, or a privileged account in a public repository. In a real production deployment, provision admins through a controlled operational process with audit logging.

## 12. Useful API routes

Base URL: `http://localhost:8080/api/v1`

### Authentication/profile

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`
- `POST /auth/logout`
- `POST /auth/verify-email`
- `POST /auth/resend-verification`
- `POST /auth/forgot-password`
- `POST /auth/reset-password`
- `GET /organizations/me`
- `PUT /organizations/me`
- `POST /organizations/me/logo`

### Organizer/event routes (JWT required)

- `GET /dashboard/summary`
- `GET /events`
- `POST /events`
- `PUT /events/{id}`
- `DELETE /events/{id}`
- `POST /events/{id}/media?kind=banner|logo`
- `PUT /events/{id}/landing-page`
- `PUT /events/{id}/registration-form`
- `PUT /events/{id}/tickets`
- `POST /events/{id}/publish`
- `POST /events/{id}/unpublish`
- `POST /events/{id}/close`
- `POST /events/{id}/cancel`
- `GET /events/{id}/management`
- `GET /events/{id}/participants`
- `GET /events/{id}/participants.csv`

### Public routes (no login)

- `GET /public/events/{slug}`
- `POST /public/events/{slug}/registrations`

### Admin routes (PLATFORM_ADMIN required)

- `GET /admin/summary`
- `GET /admin/organizations`
- `PATCH /admin/organizations/{id}/active`
- `GET /admin/events`
- `POST /admin/events/{id}/take-down`

## 13. Troubleshooting

### A. `Incorrect string value` for `landing_config`

Cause: existing MySQL database/table/column is using `latin1` rather than `utf8mb4`.

Run in MySQL Command Line:

```sql
USE event_platform;
ALTER DATABASE event_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE events CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
SHOW FULL COLUMNS FROM events LIKE 'landing_config';
```

Expected column collation: `utf8mb4_unicode_ci`.

### B. `Registration has not started` (HTTP 409)

Set registration start to now/past and registration end to a future date/time. Save configuration and ensure the event is published.

### C. `No static resource ...jpg`

Check that the referenced image exists under the configured upload directory and that the backend static-resource mapping is serving that directory. If an old image URL is stale, upload the image again through the event editor. Do not assume the database row alone means the file exists.

### D. Login/register API returns 404

Confirm backend is running on port 8080, frontend API base URL points to `http://localhost:8080/api/v1`, and `AuthController` exists under `com.eventplatform.auth` with the expected mappings. Restart backend after code changes.

### E. SMTP connection refused on port 1025

Start Mailpit using:

```cmd
docker compose -f docker-compose.mail.yml up -d
```

Then check `http://localhost:8025`.

### F. Port already in use

Stop the process using the port or change `SERVER_PORT` for backend / Vite port configuration. Make sure the frontend API URL matches the backend port.

## 14. Stop the application

- In backend CMD: press `Ctrl+C`.
- In frontend CMD: press `Ctrl+C`.
- Stop Mailpit if desired:

```cmd
docker compose -f docker-compose.mail.yml down
```

If using the full Compose stack:

```cmd
docker compose down
```

Do not add `-v` unless you intentionally want to delete Docker database and upload volumes.

## 15. Verification checklist before submission

- [ ] `mvn clean test` passes.
- [ ] `npm ci` completes successfully.
- [ ] `npm run build` passes.
- [ ] Organization signup, email verification, login, logout, refresh and password reset tested.
- [ ] Organization A cannot access Organization B's events or registrations.
- [ ] Dashboard metrics match database records.
- [ ] Event create/edit/save/publish/unpublish/close/cancel tested.
- [ ] Landing page and custom registration fields render correctly on public event page.
- [ ] Ticket categories and capacity are enforced.
- [ ] Registration before start and after end is rejected; valid-window registration succeeds.
- [ ] Successful registration appears in organizer Participants and CSV export.
- [ ] Admin-only APIs reject normal organization users.
- [ ] Mobile/tablet/desktop UI checked.
- [ ] HTTPS, production secrets, backups, monitoring, migrations, upload storage and email provider configured for deployment.

## 16. Implementation and production notes

- Local development uses Hibernate `ddl-auto: update`; this is not a substitute for reviewed, versioned database migrations in production.
- Local uploads use filesystem storage. Use managed object storage, access controls, backups and file scanning for production.
- Configure a real SMTP provider for production email delivery.
- Use a strong secret manager-managed JWT secret; never use the development default in production.
- Deploy behind HTTPS and configure production CORS origins, rate limiting, monitoring, logging, backups, retention and recovery procedures.
- Run automated integration and browser tests in the target environment before declaring the system production-ready.

## 17. Architecture summary (interview explanation)

Evently is structured as a modular monolith. React/Vite provides the organizer portal, event studio, public event pages and admin UI. Spring Boot exposes REST APIs secured with Spring Security and JWT. MySQL stores organizations, events, registrations and authentication tokens. An organization is the ownership boundary: organizer APIs derive the organization from the authenticated principal rather than trusting an organization ID supplied by the browser. Public APIs expose published events and accept attendee registrations without requiring an organizer login. Event configuration (landing page, form and tickets) is stored as JSON text associated with the event; registrations are stored separately for reporting, capacity checks and CSV export.
