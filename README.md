# Movie Ticket Booking

A Jakarta EE 11 cinema booking application using Java 21, Maven, WildFly, JPA and JAX-RS.

## Development with H2

1. Install JDK 21 and WildFly 41.0.1.Final. Open PowerShell in a clean checkout of the project.
2. Build the default development WAR.

```powershell
.\mvnw.cmd clean package
```

3. Generate an API signing key in the PowerShell window that will start WildFly. Keep the same value across restarts if existing tokens should remain valid. Do not save it in the repository.

```powershell
$jwtBytes = [byte[]]::new(32)
[Security.Cryptography.RandomNumberGenerator]::Fill($jwtBytes)
$env:CINEMA_JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
```

4. Start WildFly in that same terminal and wait for startup.

```powershell
Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
.\standalone.bat
```

5. From the project root in another terminal, copy the WAR to the deployment scanner.

```powershell
Copy-Item .\target\MovieTicketBooking-1.0-SNAPSHOT.war 'C:\servers\wildfly-41.0.1.Final\standalone\deployments\' -Force
```

6. Wait for deployment success in the server log. Open http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/.

The development build uses ExampleDS with H2 and recreates the schema on startup. Development data can be lost on redeployment. The sample data and accounts are seeded by default.

## Production with Supabase

1. Use the existing Supabase project. Choose **Connect → Session pooler** and copy the host, port, database and username. The schema is already present if you see all seven application tables in Supabase.
2. Download the PostgreSQL JDBC driver, set CINEMA_DB_URL, CINEMA_DB_USER and CINEMA_DB_PASSWORD, and set a persistent random CINEMA_JWT_SECRET in the protected environment that starts WildFly. Then register the driver and CinemaPostgresDS with the CLI.
3. Build the production WAR from the project root.

```powershell
.\mvnw.cmd -Pproduction clean package
```

4. Deploy the WAR using the WildFly CLI. Check the server log for successful schema validation and test the application.
5. Provision an administrator securely, configure HTTPS and verify the session cookie. Back up the database and poster directory.

Follow the exact commands in [Supabase setup](docs/SUPABASE_SETUP.md). The production profile uses Hibernate validate and leaves schema changes to reviewed SQL migrations. Always use clean when switching profiles.

Sample movies, rooms, seats and showtimes default to off in production. Set CINEMA_SEED_SAMPLES=true in the WildFly process environment before startup to enable them. Demo accounts are restricted to the development build and require sample seeding to be enabled.

## Tests

Run `.\mvnw.cmd test` or `mvn test` with Java 21. The tests use H2 in memory and do not require WildFly. The latest production-profile clean package completed 14 tests with zero failures.

- `BookingServiceTest` protects seat validation and reservation ownership.
- `AdminServiceTest` protects administrator access and check-in transitions.
- `ReservationRepositoryTest` protects the parameterized reservation lookup.
- `ConcurrentBookingTest` protects seat uniqueness under concurrent transactions.
- `ReservationResourceTest` protects booking responses, API access checks and error mapping.
- `JwtServiceTest` protects token claims, expiration and logout revocation.

## Roles and development accounts

CUSTOMER accounts can book seats and view their own reservations. After public registration, the customer is signed in and sent to My Reservations. ADMIN accounts manage movies and showtimes, check in reservations, view any reservation, and can book seats for a customer account or for a walk-in customer. A walk-in booking is stored under the admin account for staff lookup and check-in; its confirmation code is shown on the confirmation page and must be given to the customer. Public registration creates CUSTOMER accounts only. Admins sign in through the same Login page and are taken to the admin dashboard, where the shared header labels them as Admin. To add another admin, register a customer account and promote that account's role to `ADMIN` in Supabase SQL Editor, as described in the Supabase setup guide.

| Role | Development username | Development password |
| --- | --- | --- |
| ADMIN | admin | Admin123! |
| ADMIN | admin2 | Admin456! |
| CUSTOMER | demo-customer | Customer123! |

These accounts are never seeded by the production build.

## API and posters

The JSON endpoints are documented in [API reference](docs/api.md). The Windows API walkthrough is in `requests/milestone-9-api.ps1`. REST login returns a 15-minute signed Bearer token. API calls can use that token; browser pages continue to use HttpSession. Set `CINEMA_JWT_SECRET` before starting WildFly. Revoked tokens are tracked in application memory, so restart invalidates all tokens and multi-server deployments need shared revocation storage.

Admins can upload JPG or PNG posters up to 2 MB. Posters live in the server user's `~/.cinema-movie-ticket-booking/posters` directory. Set the Java system property `movie.poster.dir` to change the location. Back up this directory with the database.

## Known limitations

- No password reset or change-password flow.
- No email delivery, temporary seat holding or cancellation flow.
- Room conflicts are checked when creating showtimes, including a 20-minute turnaround. Editing a movie's duration does not recheck existing schedules. A customer's overlapping bookings are not checked.
- Supabase deployment, HTTPS cookie behavior and backup/restore still require verification in the target environment.
