# Gathr

An event registration and ticketing app. Attendees find events, register or book seats, and get QR tickets. Organisers publish events and check people in.

## Features

- Browse, filter and sort events
- Natural-language event search using Gemini, with a plain name search as fallback
- Open registration with capacity limits and deadlines, or assigned-seat booking
- QR code tickets and check-in
- Organiser dashboard, event stats and attendee lists
- Organiser applications reviewed by an admin
- JWT authentication with `ATTENDEE`, `ORGANISER` and `ADMIN` roles

## Tech stack

- **Backend:** Java 21, Spring Boot, Spring Security, Spring Data JPA, ZXing
- **Database:** PostgreSQL
- **Frontend:** React, Vite, Tailwind CSS, React Router
- **Deployment:** Docker backend on Render, frontend configured for Vercel

## Getting started

You need JDK 21, PostgreSQL and Node.js (20.19+ or 22.12+).

```bash
git clone https://github.com/vasudha1612/gathr.git
cd gathr
createdb ticket_booking

export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export JWT_SECRET=replace_with_at_least_32_random_characters
export GEMINI_API_KEY=your_key   # optional

./mvnw spring-boot:run           # http://localhost:8080
```

In a second terminal:

```bash
cd frontend
npm install
npm run dev                      # http://localhost:5173
```

The dev server forwards `/api` requests to the backend.

## Configuration

| Variable | Required | Default |
|---|---|---|
| `DB_USERNAME` | Yes | |
| `DB_PASSWORD` | Yes | |
| `JWT_SECRET` | Yes (32+ characters) | |
| `DB_URL` | No | `jdbc:postgresql://localhost:5432/ticket_booking` |
| `GEMINI_API_KEY` | No | AI search falls back to name search |
| `PORT` | No | `8080` |
| `SHOW_SQL` | No | `false` |

## Roles

New accounts are attendees. Attendees can apply to become organisers, and an admin reviews the application. To create the first admin, register an account and run this against the database, then log in again:

```sql
UPDATE gathr_users SET role = 'ADMIN' WHERE email = 'you@example.com';
```

## API overview

Send the token as `Authorization: Bearer <token>`.

| Endpoint | Access |
|---|---|
| `POST /auth/register`, `POST /auth/login` | Public |
| `GET /events`, `GET /events/{id}`, `GET /events/{id}/seats` | Public |
| `GET /events/ai-search?query=` | Signed in |
| `GET, PUT /users/me` | Signed in |
| `POST /events/{id}/register`, `GET /registrations/me`, `DELETE /registrations/{id}` | Signed in |
| `POST /bookings`, `GET /bookings/me`, `DELETE /bookings/{id}` | Signed in |
| `GET /tickets/me`, `GET /tickets/{id}/qr` | Signed in |
| `POST /organiser-applications` | Attendee |
| `GET /organiser-applications/pending`, `PATCH /organiser-applications/{id}/review` | Admin |
| `POST /events`, `PUT /events/{id}`, `PATCH /events/{id}/publish`, `PATCH /events/{id}/cancel` | Organiser, Admin |
| `POST /events/{id}/seats`, `GET /events/{id}/stats`, `GET /events/{id}/attendees` | Organiser, Admin |
| `GET /organiser/dashboard`, `GET /organiser/events`, `POST /tickets/check-in` | Organiser, Admin |

## Tests

Tests use a separate database. Set the environment variables above, then run:

```bash
createdb ticket_booking_test
./mvnw test
```

## Deployment

```bash
docker build -t gathr .
docker run -p 8080:8080 -e DB_URL=... -e DB_USERNAME=... -e DB_PASSWORD=... -e JWT_SECRET=... gathr
```

The container runs in the `Asia/Tokyo` time zone. If you deploy your own backend, update its URL in `frontend/vercel.json`.
