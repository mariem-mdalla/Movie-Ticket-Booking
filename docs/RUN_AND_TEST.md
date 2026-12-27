# Run and test CINÉMA

This guide reflects the current project. The complete clean-checkout development and production steps are in the [README](../README.md). Supabase driver, datasource, admin provisioning, and backup/restore instructions are in [Supabase setup](SUPABASE_SETUP.md).

## Development

1. Use JDK 21 and WildFly 41.0.1.Final.
2. From a clean checkout, run `.\mvnw.cmd clean package` in PowerShell.
3. Start WildFly from a PowerShell window with `CINEMA_JWT_SECRET` set.
4. Deploy `target\MovieTicketBooking-1.0-SNAPSHOT.war` and wait for WildFly deployment success.
5. Open `http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/`. The default development build uses in-memory H2 `ExampleDS`.

## Production

1. Set the Supabase database environment variables and a persistent `CINEMA_JWT_SECRET` in the environment that starts WildFly.
2. Use the existing WildFly PostgreSQL driver and `CinemaPostgresDS` datasource.
3. Run `.\mvnw.cmd -Pproduction clean package`, deploy the generated WAR, and inspect the WildFly log.
4. Follow the unexecuted verification items in `PRODUCTION_CHECKLIST.md`. The user's confirmed actions and observations are listed separately from checks that remain not verified.

## Tests

Run `.\mvnw.cmd test` with Java 21. WildFly is not needed; repository integration tests use test-scope H2. The user reports 15 tests with 0 failures, 0 errors, and 0 skipped. Per-class descriptions are in the README.

## Live API walkthrough

The endpoint reference and request examples are in [API docs](api.md) and `../requests/milestone-9-api.ps1`. The user reports testing the production endpoints listed in the production checklist, including the other-customer reservation `404`.
