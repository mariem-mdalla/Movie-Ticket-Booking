# Production checklist

Statuses below reflect only the user's personal confirmations from 2026-12-27. Anything not explicitly confirmed is marked **not verified** with a reason. “Done” describes a reported action or observation; it does not imply an independent audit.

## Production database and deployment

- [x] Set the database connection values as environment variables.
- [x] Register the PostgreSQL driver and Supabase datasource in WildFly.
- [x] Deploy the production WAR to WildFly started outside the IDE. The server was not a fresh installation.
- [x] Confirm Supabase Row Level Security is enabled.
- [x] Confirm the unique constraint on `reservation_seats(showtime_id, seat_id)` exists in Supabase.
- [x] Log in using an administrator account created by inserting its BCrypt hash in Supabase.
- [x] Confirm demo accounts are not created in production.
- [x] Production configuration resolves Hibernate schema action to `validate`: the Maven production profile sets `cinema.schema.action` to `validate`, and the resources plugin filters `@cinema.schema.action@` in `META-INF/persistence.xml`. This confirms the build configuration.
- [ ] **Not verified:** every table, foreign key, and column in the generated PostgreSQL schema matches the live database; only the unique seat constraint was confirmed.
- [ ] **Not verified:** production sample seeding is controlled by the documented setting, including whether rooms and seats can be seeded through that setting.
- [ ] **Not verified:** a clean-checkout production build and deployment; the user has not run this check.
- [ ] **Not verified — backup and restore procedures are documented, but no restore was executed or tested.**

## Session and API security

- [x] Confirm the deployed session cookie has `HttpOnly` in its `Set-Cookie` header.
- [x] Set database and JWT configuration values as environment variables.
- [x] BCrypt cost 10 was observed in Supabase password hashes with prefixes `$2a$10$` and `$2b$10$`.
- [x] The controlled error page and JSON error responses were observed without exposed stack traces. The observations do not cover every error path.
- [x] API logout returned 204 and the same token was rejected afterwards.
- [ ] **Not verified:** web logout. The API logout result does not confirm the browser logout flow.
- [ ] **Not verified:** the cookie's `Secure` flag. The cookie was inspected over local HTTP. Check the actual `Set-Cookie` response over deployed HTTPS.
- [ ] **Not verified:** the JWT secret remains the same across WildFly restarts; environment configuration was confirmed, persistence across restart was not.
- [ ] **Not verified:** token revocation across multiple application instances; the revocation list is in memory.
- [x] Confirm API checks against the deployed app: movies `200`; booking without token `401`; admin booking `403`; empty seat list `400`; successful booking `201`; duplicate seat `409`; owner and admin reservation lookup `200`; unknown code `404`; wrong login `401`; logout `204`; same token after logout `401`.
- [x] User confirmed another customer's reservation lookup returns `404` on the production deployment.
- [x] Browser walkthrough confirmed customer browsing, booking and viewing My Reservations, admin movie and showtime creation, check-in and repeated check-in reporting already checked in, and customer access to `/admin` returning 403.
- [x] Programme remembers the selected date in the same session and resets it after logging in again, as observed by the user.
- [ ] **Not verified:** separate web-session CSRF checks were not reported.

## Automated tests

- [x] User temporarily removed the database unique constraint and observed `ConcurrentBookingTest` fail. After restoring it, `mvn test` passed all 16 tests with 0 failures. This demonstrates the constraint's importance to the test.

## Documentation and submission

- [x] README includes development and production steps, test descriptions, roles, demo accounts, request flow, bean scopes, API reference, and known limitations.
- [x] Supabase backup and restore steps are documented as instructions only.
- [x] AI usage is recorded with the user's design, Supabase setup, API checks, and reported test results.
- [ ] **Not verified:** repository contents were checked for secrets, generated output, or IDE/database files before submission.
- [ ] **Not verified:** final submission tag; the user has not requested one.
