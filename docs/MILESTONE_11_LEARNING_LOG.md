# Milestone 11: PostgreSQL production profile

AI wrote the production configuration and documentation. The booking and scheduling rules remain in the existing services.

## How it works

The default Maven build uses WildFly's H2 ExampleDS and creates the development schema. The production Maven profile filters the same persistence unit to use CinemaPostgresDS and Hibernate schema validation. Always build with clean when switching profiles so old filtered resources cannot remain in target.

The PostgreSQL script creates the seven mapped tables, foreign keys, identity keys and the unique constraint on the showtime and seat pair. Run it once on an empty database. Schema changes after the first release need a reviewed migration and a backup.

SeedSettings reads the build environment and the optional CINEMA_SEED_SAMPLES environment variable. Sample movies, rooms, seats and showtimes default to on in development and off in production. Demo accounts require both development mode and enabled seeding, so enabling sample data in production cannot create the demo accounts.

The session cookie is HttpOnly. With secure set to false, the servlet container marks it Secure when the initiating request is secure. Configure HTTPS and ensure WildFly recognizes the original secure request behind any trusted proxy. The API JWT signing key is a separate persistent environment secret. It is not stored in the database or source.

## What to run

Follow README.md and docs/POSTGRESQL_SETUP.md to create the database and datasource, build the production WAR and deploy it. Check the WildFly log for successful schema validation and exercise a booking. Run the backup and restore exercise before treating production as ready.

## Verification

`mvnw.cmd -Pproduction clean package` succeeded in the current run with 14 tests and no failures, errors or skips. The packaged persistence XML contains CinemaPostgresDS and validate. The schema was compared with Hibernate's PostgreSQL dialect export. The schema was run in the user's Supabase SQL editor and the screenshot showed all seven tables with zero rows. A live WildFly connection to Supabase, schema validation against that database, HTTPS and backup restore remain unverified.

## What I can explain

*(User to fill in.)*
