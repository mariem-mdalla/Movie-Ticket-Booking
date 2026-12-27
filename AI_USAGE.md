# AI Usage Log

AI (ChatGPT/Codex) generated the application code, tests, and documentation. The user made the design decisions, configured Supabase, and personally ran the checks recorded below.

## Milestones

The corresponding milestone learning logs record the following contributions and checks. Where a personal decision or check was not recorded, it is identified as such.

| Milestone | What AI generated | What I decided | What I checked myself |
| --- | --- | --- | --- |
| 1 | Maven/Jakarta setup, welcome servlet and JSP, and learning log. | I chose Jakarta EE, WildFly, Java 21 and WAR packaging. | I built and deployed the WAR and saw the welcome page. |
| 2 | Seven JPA entities, two enums and learning log. | I designed the entities, relationships and seat uniqueness rule. AI selected the initial status enum members. | I reviewed the reservation-seat mapping and ran the build. The milestone's build did not complete successfully. |
| 3 | Development persistence descriptor and learning log. | I did not record a separate configuration decision in this log. | The build succeeded and the supplied WildFly log showed the H2 persistence unit and schema creation. The HTTP page was not independently checked in this milestone. |
| 4 | Movie repository, service, list servlet, JSP and sample initializer. | I requested the movie-list flow. | The log records a successful package build with tests skipped. The new page had not yet been verified at that point. |
| 5 | Showtime and seat repositories, service views, servlets, JSPs and seed extension. | I requested date-based showtimes and a read-only seat map. | The log records a successful package build with tests skipped. Browser rendering and startup data remained to be checked. |
| 6 | Booking service, repositories, servlets, JSPs, seat-map JavaScript and learning log. | I specified the booking behavior. | The seat page and JavaScript were checked over HTTP after redeployment. Completing a booking in the browser remained unverified in that log. |
| 7 | Account pages, authentication and session handling, role checks, and learning log. | I requested customer accounts and reservation ownership. | The log records a successful package build with tests skipped. Browser checks remained open at that point. |
| 8 | Admin dashboard, movie and showtime forms, check-in flow and learning log. AI corrected the guided exercises after my attempt. | I attempted the showtime-validation and check-in exercises. | I reported that reservation details were blank after a valid lookup. The log records a successful build after the display fixes. |
| 9 | JAX-RS resources and DTOs, API integration, error mapping, endpoint documentation, and Windows request examples. | No separate decision recorded here. | I tested the deployed API, including booking, conflicts, reservation access, login and logout. |
| 10 | Automated tests and test configuration. | No separate decision recorded here. | I ran `mvn test`: 16 tests, 0 failures. I removed the unique constraint, observed `ConcurrentBookingTest` fail, restored it, and all 16 tests passed. |
| 11 | Supabase setup instructions, schema and backup/restore documentation, and milestone docs. | I chose and configured Supabase for production. | I configured the environment variables, registered the driver and datasource, deployed the WAR, created the admin, and checked RLS, the unique constraint and the HttpOnly cookie flag. Secure and backup/restore remain unverified. |
| 12 | JWT support for the REST API, integration with existing login, and unit tests. | I chose JWT for the API and sessions for browser pages. | I checked API login and logout, including rejection of the token after logout. |
| R3 | `BrowsingPreferences`, session-scoped date storage, servlet integration, a unit test and README updates. | No separate decision recorded here. | I observed that Programme remembers the date within a session and resets it after logging in again. |

Sources are the corresponding `docs/MILESTONE_1_LEARNING_LOG.md` through `docs/MILESTONE_8_LEARNING_LOG.md` files. The shared-layout work in `MILESTONE_6B_LEARNING_LOG.md` is part of the milestone 6 record.

The API checks included public movie/showtime/seat checks, booking `201`, repeat-seat conflict `409`, owner and admin lookup `200`, another-customer and unknown-code lookup `404`, no-token booking `401`, admin booking `403`, empty seat list `400`, wrong login `401`, logout `204`, and reuse of that token after logout `401`.

For production I set database and JWT environment variables, registered the PostgreSQL driver and Supabase datasource in WildFly, and deployed the production WAR to an existing WildFly installation started outside the IDE. I created the admin by inserting a BCrypt hash in Supabase and confirmed demo accounts are not created in production, RLS is enabled, and the reservation-seat unique constraint exists. I observed `HttpOnly` in `Set-Cookie` over local HTTP. The `Secure` flag remains not verified. Backup and restore steps are documented and have not been executed or tested. A clean-checkout build remains not verified.

In the browser I verified customer browsing, booking and viewing My Reservations, admin movie and showtime creation, check-in and the repeated check-in message, and customer access to `/admin` returning 403.

I also checked web logout in the browser and observed a redirect to login. A POST to /login with valid credentials and no _csrf token returned 403 and the Access restricted page when I checked with curl.

## What I can explain





