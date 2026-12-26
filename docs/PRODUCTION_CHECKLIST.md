# Production Checklist

Checked items have code, documentation or recorded test evidence. Deployment checks remain open until run on the target server.

## Configuration and credentials

- [x] Production Maven profile selects the WildFly PostgreSQL datasource.
- [x] Production uses Hibernate schema validation.
- [x] Database password is supplied through a server environment expression in the setup instructions.
- [x] PostgreSQL creation SQL includes all mapped tables and the seat uniqueness constraint.
- [x] Demo accounts are disabled in production.
- [x] Sample data is controlled by a setting and defaults to off in production.
- [ ] Verify the Supabase database backup and restore procedure and back up the poster directory.
- [ ] Verify Supabase connectivity and schema validation from WildFly.
- [ ] Provision and verify the first production administrator.

## Session and application security

- [x] HttpOnly is configured for the session cookie.
- [x] The servlet cookie configuration allows Secure when the request is HTTPS.
- [ ] Configure HTTPS and verify Secure and HttpOnly on the deployed application.
- [x] Logout invalidates the session in code.
- [x] BCrypt uses cost 10 for password hashing.
- [x] Web and API authorization, CSRF and ownership checks are implemented.
- [x] REST API login issues short-lived signed JWTs and browser pages keep session authentication.
- [x] JWT signing secret is read from the server environment and is not stored in source.
- [ ] Configure a persistent production JWT secret and verify expiry and logout on WildFly.
- [ ] Replace in-memory JWT revocation with shared storage before running multiple application instances.
- [x] Controlled error pages and JSON error mapping are implemented.
- [ ] Exercise login, roles, CSRF and error responses on the production deployment.

## Build and verification

- [x] Production Maven profile built and packaged with 14 passing tests before the latest admin booking changes. The packaged persistence settings were inspected.
- [ ] Rebuild and rerun the automated suite after the latest admin booking changes.
- [ ] Build and deploy from a clean checkout on the target server.
- [ ] Exercise the complete customer and admin flows on a clean WildFly instance.
- [ ] Verify admin reservations for a registered customer and a walk-in, including retrieving the walk-in confirmation code at check-in.
- [x] Unit, H2 integration and REST tests passed in Milestone 10.
- [x] Concurrent booking test exercises the seat uniqueness constraint.
- [x] Entities and relationships are documented in docs/erd.md.
- [x] Repository queries use named parameters.
- [x] API routes and Windows request walkthrough are documented.
- [x] README describes development, production, tests, roles and limitations.
- [x] AI_USAGE.md records AI assistance.
- [ ] Verify no credentials, build output, IDE or database files are committed.
- [ ] Complete the final submission tag when ready.
