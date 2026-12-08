# Hotel Booking System

A REST API for managing hotels, rooms and bookings, built with **Java 21** and **Spring Boot**. I built it to learn how a backend works end to end: how a request travels from the controller to the database and back, and how to keep business rules (like preventing double bookings) correct.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot (Spring Web, Spring Data JPA, Validation) |
| ORM | Hibernate / JPA |
| Database | H2 (in-memory, for development) |
| Build tool | Maven |
| Other | Lombok, IntelliJ IDEA, Git/GitHub |

## Features

- Create hotels and list them, with an optional filter by city (case-insensitive)
- Add rooms to a hotel with a type (`SINGLE`, `DOUBLE`, `SUITE`), price per night and capacity
- Book a room for a date range, with the total price calculated automatically
- **Double-booking prevention:** a room cannot be booked for dates that overlap an existing confirmed booking
- Back-to-back stays are allowed (a guest can check in on the day another checks out)
- Cancel a booking; cancelled bookings free the room for those dates
- Request validation and meaningful HTTP status codes (`201`, `400`, `404`, `409`)

## Architecture

The project uses a layered architecture. Each layer has one job:

```
Client  ->  Controller  ->  Service  ->  Repository  ->  Database
            (HTTP)          (business     (data access)
                             rules)
```

```
src/main/java/sam/example/Hotel_booking
├── controller   REST endpoints, request/response handling
├── service      business logic (availability check, price calculation)
├── repository   Spring Data JPA interfaces
├── entity       JPA entities: Hotel, Room, Booking (+ enums)
├── dto          request/response objects (Java records)
└── exception    custom exceptions mapped to HTTP status codes
```

### Data model

```
Hotel 1 ──── * Room 1 ──── * Booking
```

- A hotel has many rooms (`@ManyToOne` on `Room`)
- A room has many bookings (`@ManyToOne` on `Booking`)
- A booking has a status: `CONFIRMED` or `CANCELLED`

## API

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | `/api/hotels` | Create a hotel | 201 |
| GET | `/api/hotels?city=Goa` | List hotels, optionally by city | 200 |
| GET | `/api/hotels/{id}` | Get one hotel | 200 / 404 |
| POST | `/api/hotels/{hotelId}/rooms` | Add a room to a hotel | 201 |
| GET | `/api/hotels/{hotelId}/rooms` | List a hotel's rooms | 200 |
| POST | `/api/bookings` | Create a booking | 201 / 409 |
| GET | `/api/bookings/{id}` | Get a booking | 200 / 404 |
| GET | `/api/bookings?email=` | Bookings for a guest email | 200 |
| PATCH | `/api/bookings/{id}/cancel` | Cancel a booking | 200 |

### Example

Create a booking:

```
POST /api/bookings
{
  "roomId": 1,
  "guestName": "Sam",
  "guestEmail": "sam@test.com",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-23"
}
```

Response (`201 Created`):

```
{
  "id": 1,
  "roomId": 1,
  "roomNumber": "101",
  "guestName": "Sam",
  "guestEmail": "sam@test.com",
  "checkIn": "2026-12-20",
  "checkOut": "2026-12-23",
  "totalPrice": 13500.00,
  "status": "CONFIRMED"
}
```

Booking the same room for overlapping dates returns `409 Conflict`.

## Running locally

Requirements: JDK 21 and Maven (or use the included wrapper).

```
git clone https://github.com/SAMEX25/Hotel-booking.git
cd Hotel-booking
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`. The H2 database is in memory, so data resets each time the app restarts.

## Key design decisions

**Double-booking check.** Two date ranges overlap when each starts before the other ends. A booking conflicts with an existing one if:

```
existing.checkIn < requested.checkOut  AND  existing.checkOut > requested.checkIn
```

This is implemented as a JPQL query in `BookingRepository`, and only `CONFIRMED` bookings count. Treating the check-out day as exclusive is what allows back-to-back stays.

**DTOs instead of exposing entities.** Controllers accept and return records (`BookingRequest`, `BookingResponse`) instead of JPA entities. This keeps the API stable if the database model changes, avoids leaking internal fields, and avoids lazy-loading problems when serialising entities.

**Cancel instead of delete.** Cancelling sets `status = CANCELLED` instead of deleting the row, so booking history is kept and the availability query simply ignores cancelled rows.

**`BigDecimal` for money.** `double` gives rounding errors with currency, so prices and totals use `BigDecimal`.

**`@Enumerated(EnumType.STRING)`.** Enums are stored as text (`"DOUBLE"`), not numbers, so reordering an enum can never silently corrupt existing data.

**Lazy relationships.** `@ManyToOne(fetch = FetchType.LAZY)` loads related rows only when needed, which avoids unnecessary queries.

**`@Transactional` on booking creation.** The availability check and the save run in one transaction, so they succeed or fail together.

## What I learned

- How the layers of a Spring Boot app fit together, and why business logic belongs in the service layer, not the controller
- How dependency injection works with constructor injection (`@RequiredArgsConstructor`) and Spring stereotypes (`@RestController`, `@Service`)
- How JPA maps classes to tables, how `@ManyToOne` creates a foreign key, and how Hibernate generates the schema
- How Spring Data derives queries from method names (`findByCityIgnoreCase`) and how to write a custom `@Query` when that isn't enough
- Request validation with Jakarta Validation (`@NotBlank`, `@Email`, `@Positive`) and mapping exceptions to HTTP status codes with `@ResponseStatus`
- Choosing correct HTTP semantics: `201` for creation, `404` for missing resources, `409` for a state conflict
- Debugging real project problems: Java file and package names must match their folder structure, Lombok needs annotation processing enabled, and stray files outside `src` can cause duplicate-class build errors

## Known limitations

- **Concurrent bookings.** The availability check and the insert are not yet protected against two requests arriving at the same instant, so a race condition could allow a double booking. This needs optimistic locking or a database constraint (planned below).
- **No authentication.** Bookings currently store a guest name and email instead of a logged-in user.
- **In-memory database.** Data is lost on restart.
- Error responses use Spring's default format.

## Roadmap

- [ ] Global exception handler with a consistent JSON error format
- [ ] Availability search: find free rooms by city and date range
- [ ] Spring Security with JWT, user registration and login, admin and guest roles
- [ ] Concurrency protection for bookings (optimistic locking)
- [ ] Unit tests (JUnit, Mockito) and integration tests
- [ ] Pagination for list endpoints
- [ ] Swagger / OpenAPI documentation
- [ ] PostgreSQL and Docker setup
