# Movie Ticket Booking

This is a university movie-ticket booking project built with Jakarta EE 11, Java 21, Maven, and WildFly. It includes movie/showtime browsing, seat booking, customer accounts, and reservation history.

## Prerequisites

- Eclipse Temurin JDK 21
- Maven (the Maven wrapper is included)
- WildFly 41.0.1.Final for manual deployment. WildFly 41 supports the Jakarta EE 11 platform on Java 21.

## Local demonstration accounts

These accounts are seeded for local development demonstrations only. New registrations always receive the CUSTOMER role.

| Role | Username | Password |
| --- | --- | --- |
| ADMIN | `admin` | `Admin123!` |
| ADMIN | `admin2` | `Admin456!` |
| CUSTOMER | `demo-customer` | `Customer123!` |

Do not use these demonstration credentials on a public or production server.

## Movie posters

Admins can upload JPG or PNG posters up to 2 MB from the movie form. The files are stored outside the WAR in the server user's `~/.cinema-movie-ticket-booking/posters` folder; set the Java system property `movie.poster.dir` to use a different folder. Keep this folder backed up with the database because movie records refer to the stored poster paths.

## Build

From the project root, run:

```powershell
.\mvnw.cmd clean package
```

If the wrapper fails and Maven is installed on your PATH, run:

```powershell
mvn clean package
```

The WAR is written to `target/MovieTicketBooking-1.0-SNAPSHOT.war`.

## Automated tests

Run `.\mvnw.cmd test` (or `mvn test` with Maven installed) using Java 21.
The tests run in the JVM with an in-memory H2 database and do not require WildFly.

- `BookingServiceTest` protects seat validation and reservation ownership rules.
- `AdminServiceTest` protects administrator access and check-in transitions.
- `ReservationRepositoryTest` protects the parameterized reservation lookup against a real database.
- `ConcurrentBookingTest` protects the one-seat-per-showtime rule under concurrent transactions.
- `ReservationResourceTest` protects booking responses, API access checks, and error status mapping.

## Manual deployment outside IntelliJ

The server is expected at `C:\servers\wildfly-41.0.1.Final`. Open a terminal and start it:

```powershell
Set-Location C:\servers\wildfly-41.0.1.Final\bin
.\standalone.bat
```

In a second terminal, from the project root, copy the WAR into WildFly's deployment directory:

```powershell
Copy-Item .\target\MovieTicketBooking-1.0-SNAPSHOT.war C:\servers\wildfly-41.0.1.Final\standalone\deployments\
```

After deployment completes, open:

```text
http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/
```

The Milestone 7 WAR builds with the Maven wrapper. WildFly deployment and browser authentication checks were not performed in this run.
