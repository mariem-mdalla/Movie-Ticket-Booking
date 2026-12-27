# Production checklist

Statuses below reflect only the user's personal confirmations from 2026-12-27. Anything not explicitly confirmed is marked **not verified** with a reason. “Done” describes a reported action or observation; it does not imply an independent audit.

## Production database and deployment

- [x] Set the database connection values as environment variables.
- [x] Register the PostgreSQL driver and Supabase datasource in WildFly.
- [x] Deploy the production WAR to WildFly started outside the IDE.
- [x] Confirm Supabase Row Level Security is enabled.
- [x] Confirm the unique constraint on `reservation_seats(showtime_id, seat_id)` exists in Supabase.
- [x] Log in using an administrator account created by inserting its BCrypt hash in Supabase.
- [x] Confirm demo accounts are not created in production.
- [ ] **Not verified:** production startup used Hibernate `validate`; no startup log was provided for this check.
- [ ] **Not verified:** every table, foreign key, and column in the generated PostgreSQL schema matches the live database; only the unique seat constraint was confirmed.
- [ ] **Not verified:** production sample seeding is controlled by the documented setting, including whether rooms and seats can be seeded through that setting.
- [ ] **Not verified:** a clean-checkout production build and deployment; the user has not run this check.
- [ ] **Not verified:** Supabase backup and restore; the steps are documented but have not been executed.

## Session and API security

- [x] Confirm the deployed session cookie has `HttpOnly` in its `Set-Cookie` header.
- [x] Set database and JWT configuration values as environment variables.
- [ ] **Not verified:** the cookie's `Secure` flag; the deployed app is currently accessed over local HTTP.
- [ ] **Not verified:** the JWT secret remains the same across WildFly restarts; environment configuration was confirmed, persistence across restart was not.
- [ ] **Not verified:** token revocation across multiple application instances; the revocation list is in memory.
- [x] Confirm API checks against the deployed app: movies `200`; booking without token `401`; admin booking `403`; empty seat list `400`; successful booking `201`; duplicate seat `409`; owner and admin reservation lookup `200`; unknown code `404`; wrong login `401`; logout `204`; same token after logout `401`.
- [x] User says the public showtime, filtered/date-error, seat availability, and unknown-showtime checks from the walkthrough are checked; individual response codes for these checks were not included in the confirmation.
- [x] User confirmed another customer's reservation lookup returns `404` on the production deployment.
- [ ] **Not verified:** browser customer/admin walkthrough and the web-session CSRF checks; the browser walkthrough has not been run.

## Automated tests

- [x] `mvnw.cmd -Pproduction clean package` completed 16 tests with 0 failures, 0 errors, and 0 skipped on 2026-12-27, including `ConcurrentBookingTest` and `ShowtimeListServletTest`.
- [x] The concurrent test comment explains that removing the unique constraint would make the one-winner and one-row assertions fail.
- [ ] **Not verified:** temporarily removing `@UniqueConstraint` and running the concurrency test; that destructive source edit was not performed.

## Documentation and submission

- [x] README includes development and production steps, test descriptions, roles, demo accounts, request flow, bean scopes, API reference, and known limitations.
- [x] Supabase backup and restore steps are documented as instructions only.
- [x] AI usage is recorded with the user's design, Supabase setup, API checks, and reported test results.
- [ ] **Not verified:** repository contents were checked for secrets, generated output, or IDE/database files before submission.
- [ ] **Not verified:** final submission tag; the user has not requested one.
