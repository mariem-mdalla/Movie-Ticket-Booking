# Production Checklist

Use this checklist before the final submission or any production deployment. Keep items unchecked until there is evidence that they are complete.

## Production configuration and credentials

- [ ] Database credentials are supplied through environment variables or server configuration, not committed in source.
- [ ] The production persistence configuration connects to PostgreSQL, not the development H2 datasource.
- [ ] The production schema action uses `validate` or a migration tool; it does not use `hbm2ddl.auto=update`.
- [ ] Demo accounts are disabled or their passwords are changed in production. The seeded demo accounts and passwords are for local development only.
- [ ] Database backup and restore steps are documented.

## Session and application security

- [x] The session cookie is configured as HttpOnly now in `src/main/webapp/WEB-INF/web.xml` (the running server still needs verification).
- [ ] Secure must be enabled and verified for the session cookie when the application is served over HTTPS in the production profile. It is not enabled in the current local HTTP setup.
- [ ] Logout invalidates the server-side session.
- [ ] BCrypt password hashing uses a cost of at least 10.
- [ ] Error pages and JSON errors do not expose stack traces.
- [ ] Login, both roles, server-side authorization, and CSRF protection have been exercised.
- [x] Authorization is enforced on web and REST paths in code. The REST path reuses the service ownership check; runtime verification remains pending.
- [ ] Invalid input produces field-level or controlled API messages, never a stack trace.

## Build, deployment, and final evidence

- [ ] `mvn clean package` succeeds from a clean checkout.
- [ ] The WAR deploys to a clean server instance outside the IDE, and the main flow is exercised.
- [ ] The production profile is exercised against PostgreSQL.
- [ ] Unit, H2 integration, and REST tests pass with `mvn test`.
- [ ] The seat uniqueness rule has a test that would fail if the implementation were removed.
- [ ] The entities and relationships are mapped, and the ER diagram matches them.
- [ ] JPQL uses named parameters; no query is assembled by concatenating user input.
- [x] `docs/api.md` documents the implemented API responses; the runnable Windows request script is in `requests/milestone-9-api.ps1`.
- [ ] The README explains development and production setup, tests, roles, API, class scopes, and known limitations.
- [ ] `AI_USAGE.md` is present and accurately describes AI assistance.
- [ ] No credentials, `target/` output, IDE files, or database files are committed; the final commit is tagged `final-submission`.
