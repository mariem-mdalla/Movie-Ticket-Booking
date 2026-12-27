# AI Usage Log

AI generated application code and documentation throughout this project. The user says they did the design, configured Supabase, and ran the API checks listed below. This log records the reported work without claiming additional verification.

## Milestone 9 and API

AI generated the JAX-RS resources and DTOs, API security integration, JWT support, error mapping, endpoint documentation, and Windows request examples. The user reports testing the deployed API: public movie/showtime/seat checks; reservation `201`; repeat-seat conflict `409`; owner and admin lookup `200`; another-customer and unknown-code lookup `404`; no-token booking `401`; admin booking `403`; empty seat list `400`; wrong login `401`; logout `204`; and reuse of that token after logout `401`.

## Milestones 10 and 11

AI generated the automated tests, test configuration, Supabase production setup, schema documentation, backup/restore instructions, and milestone docs. The user reports running the test suite with 15 tests, 0 failures, 0 errors, and 0 skipped, including the concurrent seat-booking test. Its source comment explains why removing the unique constraint would make the one-winner assertions fail; the annotation was not removed as a separate experiment.

The user personally reports setting database and JWT environment variables, registering the PostgreSQL driver and Supabase datasource in WildFly, deploying the production WAR outside the IDE, provisioning an admin using a BCrypt hash in Supabase, confirming RLS and the unique seat constraint, and seeing `HttpOnly` in the session cookie. The user has not verified HTTPS Secure-cookie behavior, executed backup/restore, the browser walkthrough, or a clean-checkout build.

## Session-scoped programme preference

AI added `BrowsingPreferences`, a session-scoped serializable bean containing the visitor's last selected programme date, injected it into `ShowtimeListServlet`, and added a unit test for explicit date precedence, remembered-date reuse, and today's fallback. AI updated the README scope explanation and recorded the new test in the milestone documentation. The user has not yet reviewed or independently explained these changes.

## Final documentation and visual consistency pass

AI updated the README, production checklist, Supabase backup/restore instructions, roadmap, run guide, TODO, and Milestone 9/10/11 learning logs to reflect the user's confirmations and unverified items. AI aligned the legacy welcome and controlled error/access pages with the shared CINÉMA page spacing and heading style. AI inspected the current shared header and footer links; the remaining links target existing routes, and the footer has no page links. No browser walkthrough was performed during this pass.

## What I can explain

