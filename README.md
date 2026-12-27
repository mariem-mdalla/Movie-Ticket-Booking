# CINÉMA Movie Ticket Booking

CINÉMA is a Java 21 and Jakarta EE 11 cinema booking app that lists films and screening times. Customers can register, choose a screening and seats, and receive a reservation confirmation code. Administrators manage the movie catalogue and showtimes, check customers in, and book tickets for customers or walk-ins. The app uses H2 during development and a WildFly-managed Supabase PostgreSQL connection in production. Its browser pages use HTTP sessions, while the JSON REST API accepts short-lived JWT bearer tokens.

## Roles

- **CUSTOMER** accounts are created through public registration. Customers browse screenings, reserve seats, and read their own reservations.
- **ADMIN** accounts sign in through the same login page. Admins manage films and showtimes, check in reservations, view reservations by code, and book seats for registered customers or walk-ins.
- Public registration cannot create administrators. To provision an admin, register a customer account and promote that exact account in Supabase SQL Editor using the instructions in [Supabase setup](docs/SUPABASE_SETUP.md).

## Development with H2

1. Start from a clean checkout. Install JDK 21 and WildFly 41.0.1.Final. The development build uses WildFly's H2 `ExampleDS` and creates its schema at startup.
2. From the project root, build the development WAR:

   ```powershell
   .\mvnw.cmd clean package
   ```

3. Set `CINEMA_JWT_SECRET` in the PowerShell window that will start WildFly. For local development, generate a value with:

   ```powershell
   $jwtBytes = [byte[]]::new(32)
   [Security.Cryptography.RandomNumberGenerator]::Fill($jwtBytes)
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

The user has confirmed the WildFly datasource setup, production deployment, admin provisioning, and that RLS is enabled and the reservation-seat unique constraint exists in Supabase. The clean-checkout production build and full browser walkthrough are not verified.

## Supabase backup and restore

The following are instructions only; the user has not executed a backup or restore. For dashboard backups, pg_dump, and pg_restore through Supabase's session pooler, follow [Supabase backup and restore steps](docs/SUPABASE_SETUP.md#backup-and-restore-not-executed).

## Tests

Run the test suite with Java 21 from the project root:

```powershell
.\mvnw.cmd test
```

WildFly is not required. The production-profile clean build completed 16 tests with 0 failures, 0 errors, and 0 skipped on 2026-12-27.

- `BookingServiceTest` protects seat-count and room validation, unknown showtime handling, and reservation ownership rules.
- `AdminServiceTest` protects admin authorization and the confirmed, repeated, and cancelled check-in cases.
- `ReservationRepositoryTest` protects the real JPQL confirmation-code query against H2.
- `ConcurrentBookingTest` protects same-seat booking under two simultaneous transactions; its comment explains why removing the unique constraint would make the one-winner assertions fail.
- `ReservationResourceTest` protects REST booking status mapping, bearer access, reservation owner/admin access, and privacy for another customer.
- `ShowtimeListServletTest` protects programme-date priority, session remembering, and the today fallback.
- `JwtServiceTest` protects JWT claims, expiry, and revocation behavior.

## API

The JSON REST API is mounted under `/api`. It lists movies, showtimes, and seat availability; accepts reservations; supports reservation lookup by code; and provides login and logout endpoints. The API login returns a short-lived JWT. See [API reference](docs/api.md) for endpoint bodies, authentication, responses, and errors. The user reports exercising the deployed endpoints with curl, including the other-customer `404` on production.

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
- `BrowsingPreferences` uses `@SessionScoped` because the last programme date belongs to one visitor's session. Logout invalidates that session, so its browsing preference is discarded too.

## Known limitations

- There is no password reset, email delivery, seat holding, or reservation cancellation.
- The app does not detect overlapping bookings across a customer's separate reservations. Admin showtime creation does check same-room conflicts and the configured turnaround.
- JWT revocations are stored in memory and are not shared between server instances.
- There is no French translation or language switch.
- The Secure session-cookie flag is not verified because the app runs on local HTTP.
- Supabase backup and restore have not been executed.
