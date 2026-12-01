# Milestone 8 — Admin operations (guided implementation)

## Goal

Add admin-only movie maintenance, showtime creation, a dashboard, and reservation check-in while reusing the existing session, role, CSRF, layout, and CSS work.

## What was added and why

- `AdminService` contains the administration operations. Every public method calls `requireAdmin()` first. That method loads the session user's ID from `UserRepository` and checks that the database role is `ADMIN`. `SecurityFilter` still protects `/admin/*` at the web boundary; the service check is an additional guard if another caller invokes the service.
- `AdminDashboardServlet` and `admin-dashboard.jsp` provide links to the four admin tasks.
- `AdminMovieListServlet` and `admin-movies.jsp` show the catalog. `AdminMovieFormServlet` and `admin-movie-form.jsp` add or edit movies. Title and duration validation is done in the servlet boundary and errors are attached to their fields. A missing movie ID produces the controlled not-found page.
- `AdminShowtimeServlet` and `admin-showtime-form.jsp` provide movie and room choices and a start/price form. The servlet parses the `datetime-local` value into `LocalDateTime`, parses price as `BigDecimal`, reports field errors, and calls the service only when inputs are valid. `AdminService.createShowtime()` creates the entity and never stores an end time; `Showtime.calculateEndTime()` derives it from the movie duration.
- `AdminCheckInServlet` and `admin-check-in.jsp` look up a reservation and show the customer, movie, room, time, seats, and status. `AdminReservationView` is simple display data created inside the service transaction; `ReservationRepository` fetches the user so the view does not trigger lazy loading in the JSP.
- `CheckInOutcome` names the safe results. `AdminService.checkInReservation()` handles missing, already checked-in, cancelled, and other non-confirmed reservations in one place. Only a confirmed reservation changes to `CHECKED_IN`; repeating the request returns `ALREADY_CHECKED_IN` and changes nothing.
- `MovieRepository` gained ID lookup and update support. `AuditoriumRepository` gained ID lookup. The reservation entity graph now includes the customer relationship needed by check-in.
- The Admin header link now opens `/admin`, the dashboard. The existing header already limits My Reservations to customers and shows Admin only to admins.
- The shared header now labels this link `Admin dashboard`, so admins can get to the visible admin action cards without typing a route.
- `AdminReservationView` uses JavaBean getters because JSP Expression Language reads bean properties. It also formats date/time values and exposes `isCheckInAllowed()` so the button appears only for confirmed reservations.
- The confirmation page tells customers to show their code to staff; the check-in page explains where the customer can find the code and what staff do with it.
- Showtime prices are validated from 0.01 to 100.00 per seat, with at most two decimal places. The assignment required a positive price; the upper limit was added after the user found that 12333.00 was accepted. The limit is a practical rule based on the project's sample ticket prices and can be revisited if the price scale or currency changes.
- `docs/security.md` now records the web-filter and service-level admin checks.

## Guided exercises and review

The user attempted both exercises. During review, the showtime form had compile/logic problems: its errors map was declared after use, the placeholder errors still overwrote validation results, a missing price could be compared while null, and the validated values were not sent to `AdminService`. AI corrected those issues while preserving the user's parsing approach. The final handler validates IDs, date/time, and positive price; displays field errors after redirect; and calls the service on valid input.

The check-in attempt correctly identified the CONFIRMED state, but returned text strings from a method declared to return `CheckInOutcome`, and included a repeated/unreachable status branch. AI reduced that section to the single valid transition: set `CHECKED_IN` and return `CheckInOutcome.CHECKED_IN`. Existing checks keep checked-in, cancelled, missing, and other non-confirmed reservations unchanged. A repeated check-in returns `ALREADY_CHECKED_IN`.

These two exercises are now implemented. The Maven build has passed. Full milestone verification still needs a successful WildFly deployment and browser check.

## Showtime overlap scope

No overlap detection was added. The design note puts this outside the current scope. A comment is included in `AdminService.createShowtime()` to make that boundary visible.

## Security and request flow

1. The browser requests an `/admin/*` page.
2. `SecurityFilter` requires a logged-in ADMIN. For every POST, it also checks the session CSRF token before the servlet runs.
3. The servlet reads the session user ID using `SecuritySupport`, validates request fields, calls `AdminService`, and forwards only GET requests to JSPs. Writes end with a redirect.
4. `AdminService` repeats the ADMIN check before each public operation. Repositories alone use `EntityManager` and use named parameters for parameterized JPQL.

## Build and deployment

After the user reported the first admin test results and the display fixes were made, `mvnw.cmd clean package` compiled 52 Java files and generated `target/MovieTicketBooking-1.0-SNAPSHOT.war` with `BUILD SUCCESS`. Maven found no test sources or test cases. WildFly is not currently listening on ports 9990 or 8080, so this updated WAR has not been redeployed or browser-checked. A previous Codex-side WildFly startup attempt failed before application deployment with `XNIO001001: No XNIO provider found` in the server management worker. Retry deployment when WildFly starts successfully, then check the dashboard buttons, price ceiling, reservation detail display, and check-in transition.

## What I should learn

- Why authorization is checked both in `SecurityFilter` and in `AdminService`.
- How form validation becomes field-level messages and why POST redirects after handling a request.
- Why `Showtime` stores only its start time and derives the end from the movie duration.
- How an entity graph loads the reservation's customer, showtime, movie, room, and seats before a display DTO is built.
- How a service transaction persists a status change to a managed JPA entity.

## Follow-up after the first admin test

The user found that reservation details were blank after a valid code lookup. The cause was a record-based `AdminReservationView` whose components were not exposed as JavaBean getter properties for the JSP's EL expressions. It is now a bean with getters, readable date/time values, and a `checkInAllowed` property; the button uses that boolean. The admin navigation and customer-to-staff confirmation-code handoff are now explained in the pages and run/test guide.
