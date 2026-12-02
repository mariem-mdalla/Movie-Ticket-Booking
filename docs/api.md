# JSON REST API

The JAX-RS application is mounted at `/api`. Responses and request bodies use JSON. Date and time values are ISO local values (`YYYY-MM-DD` and `YYYY-MM-DDTHH:mm:ss`); no timezone conversion is performed. Reservation and authentication endpoints use the same HttpSession cookie as the web pages.

Error responses use this shape:

```json
{"error":"A short message","fields":{"date":"Enter a valid date in YYYY-MM-DD format."}}
```

`fields` is `{}` when an error is not attached to a particular input. Unexpected errors return a generic message and do not expose stack traces.

## Endpoints

### `GET /api/movies`

- **Authentication:** none.
- **Request body:** none.
- **200:** array of movie DTOs: `id`, `title`, `description`, `durationMinutes`, `ageClassification`, `posterUrl`.
- **Errors:** `500` for an unexpected server error.

### `GET /api/showtimes?movie={id}&date=YYYY-MM-DD`

- **Authentication:** none.
- **Query parameters:** optional `movie` (positive movie ID) and optional `date` (ISO date). If omitted, the existing `ShowtimeService` default date is used. Both may be supplied together or independently.
- **Request body:** none.
- **200:** array of showtime DTOs: `id`, `movieTitle`, `auditoriumName`, ISO `startTime` and `endTime`, `durationMinutes`, `ageClassification`, `price`. An unknown but well-formed movie ID returns an empty list.
- **Errors:** `400` if `date` is invalid or `movie` is not a positive integer; `500` for an unexpected server error.

### `GET /api/showtimes/{id}/seats`

- **Authentication:** none.
- **Request body:** none.
- **200:** seat-map DTO with a `showtime` DTO and `rows`; each row has a `label` and `seats`, and each seat has `id`, `number`, and `taken`.
- **Errors:** `404` if the showtime does not exist; `400` if the ID cannot be parsed; `500` for an unexpected server error.

### `POST /api/reservations`

- **Authentication:** signed-in CUSTOMER.
- **CSRF:** required in `X-CSRF-Token`, using the token returned by API login.
- **Request body:** `{"showtimeId":123,"seatIds":[45,46]}`. BookingService validates that one to six distinct valid seats belong to the selected showtime's room.
- **201:** reservation DTO (`confirmationCode`, `movieTitle`, `posterUrl`, `auditoriumName`, ISO `startTime` and `endTime`, `seats`, `seatCount`, `pricePerSeat`, `totalPrice`, `status`) and a `Location` header pointing to `/api/reservations/{confirmationCode}`.
- **Errors:** `400` invalid/missing input or seats outside the room; `401` no signed-in session; `403` wrong role or missing/invalid CSRF token; `404` unknown showtime; `409` a requested seat was already taken. `SeatAlreadyTakenException` is the same rollback-marked exception used by the web booking flow. `500` for an unexpected server error.

### `GET /api/reservations/{code}`

- **Authentication:** signed-in user.
- **Request body:** none.
- **200:** reservation DTO as described above when the caller owns it or has ADMIN role.
- **Errors:** `401` no signed-in session; `404` unknown code or a reservation belonging to another customer (same privacy behavior as the web page); `500` for an unexpected server error.

### `POST /api/auth/login`

- **Authentication:** none.
- **CSRF:** this is the only exempt state-changing API endpoint.
- **Request body:** `{"username":"demo-customer","password":"Customer123!"}`.
- **200:** `{"username":"demo-customer","role":"CUSTOMER","csrfToken":"..."}`. The endpoint invalidates an existing session, creates a fresh one, changes its ID, and rotates the CSRF token.
- **Errors:** `400` malformed JSON; `401` wrong credentials, with the generic message “Username or password is incorrect.”; `500` for an unexpected server error.

### `POST /api/auth/logout`

- **Authentication:** none required; calling logout without an active session is safe when the request has a valid session CSRF token.
- **CSRF:** required in `X-CSRF-Token`.
- **Request body:** none.
- **204:** session invalidated.
- **Errors:** `403` missing/invalid CSRF token; `500` for an unexpected server error.

## Windows request walkthrough

Run `requests/milestone-9-api.ps1` in PowerShell after deploying the WAR. Supply a showtime ID, an available seat ID, and credentials for a second CUSTOMER account. The script uses `curl.exe`, separate cookie jars, and each login's CSRF token. It prints the real confirmation code after a `201` booking, then expects the same-seat retry to return `409` and the second customer reading the reservation to return `404`.

The following commands show the basic login and CSRF pattern. Replace IDs and URL for your server:

```powershell
curl.exe -i -c customer.cookies -H "Content-Type: application/json" -d '{"username":"demo-customer","password":"Customer123!"}' http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/api/auth/login
curl.exe -i -b customer.cookies -H "X-CSRF-Token: TOKEN_FROM_LOGIN" -H "Content-Type: application/json" -d '{"showtimeId":123,"seatIds":[45]}' http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/api/reservations
```
