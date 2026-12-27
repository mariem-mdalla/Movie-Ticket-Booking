# Milestone 10: Automated tests

AI wrote the tests and test configuration. Review the files and use the space at the end to record what you can explain.

## Running

Run `mvn test` with Java 21, or `.\mvnw.cmd test` on Windows. WildFly is not needed. The user reported 15 passing tests before the R3 preference test was added. After that addition, AI ran `.\mvnw.cmd -Pproduction clean package` on 2026-12-27: 16 tests, 0 failures, 0 errors, and 0 skipped. The run included `ConcurrentBookingTest` and `ShowtimeListServletTest`.

## How the tests work

- `BookingServiceTest` uses Mockito repositories to check seat counts, duplicate IDs, wrong rooms, unknown showtimes and reservation ownership.
- `AdminServiceTest` checks the administrator requirement and the confirmed, repeated and cancelled check-in outcomes.
- `ReservationRepositoryTest` saves data in H2 and calls the real repository to check the named confirmation-code query.
- `ConcurrentBookingTest` starts two transactions with separate entity managers. A latch holds both after their availability reads, so the database must resolve the competing inserts. One succeeds, one receives `SeatAlreadyTakenException`, and only one seat and reservation remain. The comment explains why removing the unique constraint would break the test.
- `ReservationResourceTest` calls the resource with mocked services, checks the 201 response and Location, exercises bearer authentication, checks owner/admin/other-customer reservation access outcomes, exercises the filter for 401 and 403, and checks the exception mapper for 404 and 409.
- `ShowtimeListServletTest` protects the explicit-date priority, remembered-date reuse, and default-to-today behavior.

## Building services outside the container

WildFly normally injects repositories and manages EJB transactions. `TestWiring` supplies private dependencies by reflection. Unit tests supply Mockito repositories. Integration tests inject a real entity manager into each repository and explicitly begin, commit or roll back each transaction. This does not exercise the EJB container or its transaction interceptor.

The test persistence unit uses resource-local transactions and a separate in-memory H2 database per fixture. Hibernate creates and drops its schema. Test-only Jersey supplies the JAX-RS response builder, and Yasson and Parsson supply JSON providers visible to Hibernate. Surefire starts Mockito as a Java agent to avoid dynamic attachment on Java 21.

## Version checks

The project uses JUnit 5.13.4, Mockito 5.20.0, H2 2.3.232, Hibernate 7.1.8.Final and Surefire 3.5.4. Hibernate's 7.1 compatibility guide lists Java 21 and Jakarta Persistence 3.2. The latest reported run passed all 15 tests.

## What I can explain

## What I can explain

