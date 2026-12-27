# CINÉMA Movie Ticket Booking

CINÉMA is a Java 21 and Jakarta EE 11 cinema booking app that lists films and screening times. Customers can register, choose a screening and seats, and receive a reservation confirmation code. Administrators manage the movie catalogue and showtimes, check customers in, and book tickets for customers or walk-ins. The app uses H2 during development and a WildFly-managed Supabase PostgreSQL connection in production. Its browser pages use HTTP sessions, while the JSON REST API accepts short-lived JWT bearer tokens.

## Roles

- **CUSTOMER** accounts are created through public registration. Customers browse screenings, reserve seats, and read their own reservations.
- **ADMIN** accounts sign in through the same login page. Admins manage films and showtimes, check in reservations, view reservations by code, and book seats for registered customers or walk-ins.
- Public registration cannot create administrators. To provision an admin, register a customer account and promote that exact account in Supabase SQL Editor using the instructions in [Supabase setup](docs/SUPABASE_SETUP.md).

## Booking and scheduling implementation

- `BookingServlet` selects the registered-customer or walk-in booking path for an admin. `BookingService.reserveSeatsForCustomer()` associates the booking with the selected customer. `reserveSeatsForWalkInCustomer()` associates it with the admin account so staff can retrieve the confirmation code.
- `AdminShowtimeServlet` calls `AdminService.createShowtime()`. The service checks existing screenings in the selected room, including a 20-minute gap after each film. `Showtime.calculateEndTime()` calculates the end from the start and movie duration. `AuditoriumRepository.findByIdForUpdate()` locks the room during creation, and `ShowtimeRepository.findByAuditoriumId()` retrieves its screenings.
- `BookingService` checks seat availability for the selected showtime. The booking path does not check whether the customer's other reservations overlap in time.

## Development with H2

1. Start from a clean checkout. Install JDK 21 and WildFly 41.0.1.Final. The development build uses WildFly's H2 `ExampleDS` and creates its schema at startup.
2. From the project root, build the development WAR:

   ```powershell
   .\mvnw.cmd clean package
   ```

3. Set `CINEMA_JWT_SECRET` in the PowerShell window that will start WildFly. For local development, generate a value with:

   ```powershell
   $jwtBytes = New-Object byte[] 32
   $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $rng.GetBytes($jwtBytes)
   $env:CINEMA_JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
   ```

4. Start WildFly in that same window:

   ```powershell
   Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
   .\standalone.bat
   ```

5. In another PowerShell window, deploy the WAR:

   ```powershell
   Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
   .\jboss-cli.bat --connect --command="deploy C:\Users\MSI\IdeaProjects\MovieTicketBooking\target\MovieTicketBooking-1.0-SNAPSHOT.war --force"
   ```

6. Open `http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/`. Development sample movies, rooms, seats, showtimes, and demo accounts are enabled by default. H2 is in memory, so its data is not durable across server restarts.

## Production with Supabase

1. Use the existing Supabase project and its existing schema. Do not rerun `src/main/resources/db/schema-postgres.sql` against that database. Get the host, port, database, and username from Supabase **Connect → Session pooler**.
2. Set `CINEMA_DB_URL`, `CINEMA_DB_USER`, `CINEMA_DB_PASSWORD`, and a persistent random `CINEMA_JWT_SECRET` in the protected environment used to start WildFly. Keep all secret values out of source control.
3. Register the PostgreSQL driver and the `CinemaPostgresDS` datasource in WildFly if they are not already present. The exact CLI instructions are in [Supabase setup](docs/SUPABASE_SETUP.md).
4. Start WildFly from the environment that contains those settings. Build the production WAR from the project root:

   ```powershell
   .\mvnw.cmd -Pproduction clean package
   ```

5. Deploy `target\MovieTicketBooking-1.0-SNAPSHOT.war` to WildFly and check its deployment log. The production profile targets `CinemaPostgresDS` and configures Hibernate schema validation.
6. Public registration creates customers only. Provision administrators by promoting a registered account in Supabase SQL Editor, as shown in the setup guide.
7. Configure HTTPS before exposing the app publicly. The session cookie is HttpOnly; the Secure flag has not been verified because the app currently runs on local HTTP.

The database and JWT settings were set as environment variables, and the PostgreSQL driver and Supabase datasource were registered in WildFly. The production WAR was deployed to WildFly started outside the IDE on an existing installation. The admin account was created by inserting a BCrypt hash in Supabase. Demo accounts are not created in production. RLS was confirmed enabled on the tables, and the unique constraint on `reservation_seats(showtime_id, seat_id)` was confirmed present.

## Verified production walkthrough

The production walkthrough confirmed that a customer can browse movies and showtimes, book a reservation, and see it in My Reservations. An admin can add a movie, create a showtime, and check in a reservation code. A second check-in reports that the reservation was already checked in. A customer opening `/admin` receives the 403 access-denied page.

The curl checks confirmed movies 200, booking without a token 401, booking as admin 403, empty seat list 400, booking 201, repeat booking of the same seat 409, owner and admin lookup 200, unknown code 404, wrong login 401, logout 204, and the same token after logout 401. A fresh token for another customer returned 404 when reading the reservation.

The Programme was observed to remember the selected date within the same session and reset it after logging in again. A session-scoped bean implements the preference.

`HttpOnly` was observed in the `Set-Cookie` response header. The `Secure` flag is not verified because the cookie was inspected over local HTTP. Check the actual `Set-Cookie` response over deployed HTTPS to verify it. A clean-checkout production build and deployment remain not verified.

## Supabase backup and restore

The following are instructions only; a backup and restore have not been executed. For dashboard backups, pg_dump, and pg_restore through Supabase's session pooler, follow [Supabase backup and restore steps](docs/SUPABASE_SETUP.md#backup-and-restore-not-executed).

## Tests

Run the test suite with Java 21 from the project root:

```powershell
.\mvnw.cmd test
```

WildFly is not required. `mvn test` returned 16 tests, 0 failures. Temporarily removing the database unique constraint caused `ConcurrentBookingTest` to fail. After restoring the constraint, all 16 tests passed. This demonstrates the constraint's importance to the concurrency test.

- `BookingServiceTest` protects seat-count and room validation, unknown showtime handling, and reservation ownership rules.
- `AdminServiceTest` protects admin authorization and the confirmed, repeated, and cancelled check-in cases.
- `ReservationRepositoryTest` protects the real JPQL confirmation-code query against H2.
- `ConcurrentBookingTest` protects same-seat booking under two simultaneous transactions; its comment explains why removing the unique constraint would make the one-winner assertions fail.
- `ReservationResourceTest` protects REST booking status mapping, bearer access, reservation owner/admin access, and privacy for another customer.
- `ShowtimeListServletTest` protects programme-date priority, session remembering, and the today fallback.
- `JwtServiceTest` protects JWT claims, expiry, and revocation behavior.

## API

The JSON REST API is mounted under `/api`. It lists movies, showtimes, and seat availability; accepts reservations; supports reservation lookup by code; and provides login and logout endpoints. The API login returns a short-lived JWT. See [API reference](docs/api.md) for endpoint bodies, authentication, responses, and errors.

## Development demo accounts

These sample accounts are for the development H2 database only. They are not created in production.

| Role | Username | Password |
| --- | --- | --- |
| ADMIN | `admin` | `Admin123!` |
| ADMIN | `admin2` | `Admin456!` |
| CUSTOMER | `demo-customer` | `Customer123!` |

## Request path

```mermaid
flowchart LR
    B[Browser or API client] --> F[SecurityFilter]
    F --> S[Servlet] & R[JAX-RS resource]
    S --> JSP[JSP view]
    S --> V[Service]
    R --> V
    V --> Repo[Repository]
    Repo --> JPA[JPA EntityManager]
    JPA --> DB{H2 development or Supabase PostgreSQL production}
```

## Bean scopes

- Service classes use `@Stateless` because each call handles one operation and they keep no visitor-specific state; the container can manage their transactions and reuse instances.
- Startup seeders use `@Singleton` because each initializer should be a single application-wide startup component.
- `BrowsingPreferences` uses `@SessionScoped` because the last programme date belongs to one visitor's session. The date was observed to reset after logging in again.

## Known limitations

- There is no password reset or change-password flow, email delivery, seat holding, or reservation cancellation.
- The app does not detect overlapping bookings across a customer's separate reservations. Admin showtime creation does check same-room conflicts and the configured turnaround.
- Admin booking for a registered customer or walk-in is available on the web seat page only. The API does not support admin booking; `POST /api/reservations` returns `403` for an admin.
- JWT revocations are stored in memory and are not shared between server instances.
- There is no French translation or language switch.
- The Secure session-cookie flag is not verified because the app runs on local HTTP.
- Supabase backup and restore have not been executed.

