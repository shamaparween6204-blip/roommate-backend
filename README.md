# RoomMate — Shared Accommodation Finder (Backend API)

A secure REST API for a shared-accommodation / roommate-finder platform, built with **Java, Spring Boot, Spring Security, and MySQL**. Users can sign up, log in, and create, browse, search, update, and delete room listings — with full JWT-based authentication and strict ownership enforcement on every write operation.

This project was built from the ground up as a hands-on learning project — every feature was implemented, tested, and debugged personally, including designing the authentication flow, modeling entity relationships, and handling real-world edge cases (invalid tokens, missing owners, validation failures).

---

## Features

- **JWT Authentication** — signup and login with BCrypt-hashed passwords; stateless token-based auth (no server-side sessions)
- **Secured REST endpoints** — every route except `/auth/**` requires a valid JWT, enforced via a custom `OncePerRequestFilter`
- **Room Listings (full CRUD)** — create, read, update, and delete listings
- **Ownership enforcement** — only the user who created a listing can update or delete it; ownership is derived from the authenticated token, never trusted from client input
- **Search & filter** — search listings by location (case-insensitive, partial match) or by maximum rent
- **Input validation** — `@NotBlank` / `@Positive` constraints reject empty fields and invalid rent values before they ever reach the database
- **Relational data modeling** — a `@ManyToOne` relationship links each listing to its owning `User`

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.x |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Data | Spring Data JPA (Hibernate), MySQL |
| Build Tool | Maven |
| Testing | Postman |
| Version Control | Git & GitHub |

---

## Architecture

The project follows a standard layered Spring Boot architecture:

```
Controller  →  Repository  →  Database
    ↑
JWT Filter (validates token, sets authenticated identity)
```

- **`model/`** — JPA entities (`User`, `RoomListing`) defining the database schema
- **`repository/`** — Spring Data JPA interfaces; most queries (e.g. `findByEmail`, `findByLocationContainingIgnoreCase`) are derived automatically from method names, no manual SQL required
- **`controller/`** — REST endpoints; handles request/response logic and enforces ownership rules
- **`config/`** — `SecurityConfig` (route protection rules) and `JwtFilter` (intercepts every request to validate the JWT and set the authenticated user)
- **`util/`** — `JwtUtil`, responsible for generating and validating tokens

**Authentication flow:**
1. User signs up → password is hashed with BCrypt before storage
2. User logs in with correct credentials → server issues a signed JWT (10-hour expiry)
3. Every subsequent request includes the token in the `Authorization: Bearer <token>` header
4. `JwtFilter` validates the token on each request and identifies the user — this identity is used server-side to enforce ownership, never taken from client-supplied data

---

## Getting Started

### Prerequisites
- Java 21 (JDK)
- MySQL Server (running locally or accessible remotely)
- Maven (or use the included wrapper `./mvnw`)

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/shamaparween6204-blip/roommate-backend.git
   cd roommate-backend
   ```

2. **Create a MySQL database**
   ```sql
   CREATE DATABASE roommate_db;
   ```

3. **Configure your local settings**

   Copy the example config and fill in your own MySQL credentials:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```
   Then edit `application.properties` with your actual database password.

   > `application.properties` is git-ignored on purpose — never commit real credentials.

4. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```
   The API will start on `http://localhost:8080`.

---

## API Endpoints

### Auth (public — no token required)

| Method | Endpoint | Description | Body |
|---|---|---|---|
| POST | `/auth/signup` | Register a new user | `{ "name", "email", "password" }` |
| POST | `/auth/login` | Log in, returns a JWT | `{ "email", "password" }` |

### Room Listings (protected — requires `Authorization: Bearer <token>`)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/roomListings` | Create a new listing (owner auto-assigned from token) |
| GET | `/roomListings` | Get all listings |
| GET | `/roomListings/search/location?location=` | Search listings by location (partial, case-insensitive) |
| GET | `/roomListings/search/rent?maxRent=` | Search listings with rent ≤ given value |
| PUT | `/roomListings/{id}` | Update a listing (owner only) |
| DELETE | `/roomListings/{id}` | Delete a listing (owner only) |

**Example — create a listing:**
```json
POST /roomListings
Authorization: Bearer <your_token>
Content-Type: application/json

{
    "title": "Spacious 2BHK near Metro",
    "location": "Koramangala",
    "rent": 8000,
    "description": "Looking for a female flatmate, non-smoker preferred"
}
```

---

## Security Notes

- Passwords are never stored in plain text — hashed with **BCrypt** before saving
- JWTs are signed (HS256) and expire after 10 hours
- Ownership checks happen server-side, using the identity embedded in the verified token — not from any value the client sends, which prevents a user from editing or deleting someone else's listing by tampering with request data
- Secrets (database credentials) are excluded from version control via `.gitignore`; an `application.properties.example` template is provided instead

---

## Roadmap

- [ ] Compatibility-matching score between users based on shared preferences
- [ ] Request/approve flow for connecting with a listing's owner
- [ ] Deployment to a live environment
- [ ] Frontend client (React or plain HTML/JS)

---

## Author

Built by **Shama Parween** as a hands-on backend development project.
[GitHub](https://github.com/shamaparween6204-blip) · [Email](shama.parween6204@gmail.com)
