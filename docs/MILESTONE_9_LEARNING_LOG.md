# Milestone 9: JSON REST API with JAX-RS

AI wrote this milestone. Read the classes and run the API walkthrough before relying on it. The REST resource test was added in Milestone 10. JWT unit coverage was added with the API JWT update.

## What each new class does

- `ApiApplication` mounts JAX-RS under `/api`, so resource paths such as `/movies` become `/api/movies`.
- `MovieResource` handles the public movie-list request. It calls `MovieService` and turns the service results into movie records.
- `ShowtimeResource` handles the public showtime list and seat-map requests. It parses the optional date at the HTTP boundary and calls `ShowtimeService` for schedule and seat availability.
- `ReservationResource` handles reservation creation and lookup. It gets the identity from the shared web session and delegates booking and reservation access to `BookingService`.
- `AuthResource` handles JSON login and logout. Login delegates password checking to `AuthService`, replaces the old session ID, stores the same identity fields as web login, and returns the new CSRF token. Logout invalidates the session.
- `ApiDtoMapper` copies the fields needed by the API from service results into response records. It does not query the database or decide booking rules.
- `ApiExceptionMapper` is the one JAX-RS error translator. It maps validation, missing-resource, seat-conflict, and unexpected errors to JSON without exposing server details.
- `ApiValidationException` carries HTTP-boundary validation messages and field errors, such as a malformed date.
- `ApiError` is the shared JSON error shape: an error message and a map of field errors.
- `MovieDto`, `ShowtimeDto`, `SeatDto`, `SeatRowDto`, `SeatMapDto`, and `ReservationDto` are immutable response records. They expose only API data, never JPA entities.
- `ReservationRequest` is the JSON body record for showtime ID and requested seat IDs. `LoginRequest` and `LoginResponse` are the JSON login input and output records.
- `BookingValidationException` is a rollback-marked service validation error. It remains an `IllegalArgumentException` so the existing web booking handler keeps its current validation flow.
- `ShowtimeNotFoundException` lets the service distinguish an unknown screening from invalid booking data, so the API returns 404 while the web handler still sees an `IllegalArgumentException`.
- `SecurityFilter` now recognizes `/api/*`. It returns JSON 401/403 for protected API requests, checks CUSTOMER role for booking creation, and validates `X-CSRF-Token` except on API login. The existing web form path still validates `_csrf` and keeps its redirects/pages.

## Security and transaction flow

API booking still goes through `BookingService.reserveSeats()`. Its rollback-marked `SeatAlreadyTakenException` is the same conflict used by the web booking endpoint and becomes HTTP 409. Reservation reads go through `BookingService.findByConfirmationCode()`, which calls `assertCanView`; a reservation belonging to another customer is presented as 404. JAX-RS resources do not add duplicate ownership checks or use `EntityManager`.

API login invalidates any previous session, creates a new session, changes its ID, stores the standard user ID/username/role attributes, rotates the CSRF token, and returns a signed 15-minute JWT. API requests may authenticate with a Bearer token. Browser pages still authenticate with the HttpSession cookie. Session-authenticated state-changing API calls need the CSRF header. Bearer-authenticated calls do not use cookies and do not need CSRF.

`JwtService` signs and verifies tokens with an HMAC key from `CINEMA_JWT_SECRET`. The secret must contain at least 32 random bytes and must be set before WildFly starts. A token is signed, not encrypted, so clients can read its claims but cannot change them without invalidating the signature. Revocation is currently held in this application's memory. Restarting the app clears revocations and a multi-server deployment would need shared storage.

## Build and redeploy

From the project root in PowerShell:

```powershell
Set-Location 'C:\Users\MSI\IdeaProjects\MovieTicketBooking'
.\mvnw.cmd -DskipTests clean package
```

This creates `target\MovieTicketBooking-1.0-SNAPSHOT.war`. `-DskipTests` is included because tests are intentionally deferred for this milestone. Start WildFly 41, then from another PowerShell window copy the new WAR to its deployment folder:

```powershell
Copy-Item '.\target\MovieTicketBooking-1.0-SNAPSHOT.war' 'C:\servers\wildfly-41.0.1.Final\standalone\deployments\MovieTicketBooking-1.0-SNAPSHOT.war' -Force
```

Wait for WildFly to report deployment success. Then run the HTTP walkthrough in `requests\milestone-9-api.ps1`; it exercises login, cookie and CSRF use, booking, duplicate-seat conflict, and reservation privacy. The Maven package build alone does not verify JAX-RS registration, JSON-B serialization, or live session behavior.

## Verification status

The Windows curl walkthrough was previously run against local WildFly: customer login 200, public movies/showtimes/seats 200, booking 201, duplicate seat 409, second customer login 200, and second customer reading the booking 404. An ADMIN then read the real confirmation code with 200. JWT support was added afterward. The current Maven test suite passes, but the updated JWT flow still needs a live WildFly walkthrough with `CINEMA_JWT_SECRET` set. The server log had an unrelated Java 25 bytecode failure for a separate deployment, which did not prevent the earlier CINÉMA requests from succeeding.

## What I can explain

*(User to fill in after reviewing and explaining this milestone.)*
