# Milestone 9: JSON REST API with JAX-RS

AI wrote this milestone. Read the classes and run the API walkthrough before relying on it. Automated tests were not written or run, as requested.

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

API login invalidates any previous session, creates a new session, changes its ID, stores the standard user ID/username/role attributes, and rotates the CSRF token. Public GETs can use the same application session cookie; protected calls must include that cookie and the token returned by login.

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

`mvnw.cmd -DskipTests package` completed with `BUILD SUCCESS`, compiling 74 Java source files and generating `target/MovieTicketBooking-1.0-SNAPSHOT.war`. Tests were skipped as requested. The Windows curl walkthrough was run against the local WildFly server: customer login 200, public movies/showtimes/seats 200, booking 201, duplicate seat 409, second customer login 200, and second customer reading the booking 404. An ADMIN then read the real confirmation code with 200. The server log also contains an unrelated Java 25 bytecode failure for the separate `jakartaee-course` deployment; it did not prevent these CINÉMA API requests from succeeding.

## What I can explain

*(User to fill in after reviewing and explaining this milestone.)*
