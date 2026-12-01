# Security map — first draft

This file points to the places where the main security checks happen. The checks are in the application boundary, shared filter, and service layer so a page cannot bypass a rule by changing its URL or form data.

## Authentication and password storage

- `AuthService.registerCustomer()` creates accounts with `Role.CUSTOMER` only. It hashes the password with BCrypt using work factor 10 before saving it. It checks the username first and translates a database uniqueness race into the same “already taken” result.
- `AuthService.authenticate()` looks up the normalized username and verifies the submitted password against the stored BCrypt hash. It returns no account details to the servlet when the username or password is wrong.
- `RegisterServlet` checks the username format, the minimum eight-character password, the BCrypt 72-byte input limit, and password confirmation. It returns field-specific messages to `register.jsp`.
- `DemoAccountsInitializer` creates two ADMIN demonstration accounts and one CUSTOMER demonstration account. Their passwords are listed in the README and are for local demonstrations only.

## Session, login, and logout

- `LoginServlet` creates the authenticated session state only after `AuthService` verifies the credentials. It calls `changeSessionId()` before storing the user ID, username, and role, which replaces the pre-login session identifier. It also rotates the CSRF token.
- `LogoutServlet` accepts POST only and invalidates the session.
- `WEB-INF/web.xml` marks the session cookie `HttpOnly`, so browser scripts cannot read it.
- `SecurityFilter` publishes the current session identity to request attributes for the shared header. `header.jspf` shows Login/Register when logged out; when logged in, it shows the username, My Reservations, and a POST Logout form. The Admin link is shown only for ADMIN.

## Authentication and role checks

- `SecurityFilter` protects `/my/*`, `/admin/*`, `/book` and `/reservation`.
- A visitor without a session is redirected to `/login` with a return path built from the in-app request URI and query string. `SecuritySupport.safeReturnPath()` accepts only a path under the current context path; absolute URLs, authorities, backslashes, and paths outside the application are rejected. After login, the visitor returns to the seat map, and the previous checkbox selection is not stored.
- `/admin/*` requires the ADMIN role. `/book` and `/my/*` require CUSTOMER. A wrong role receives the 403 page. The server enforces these rules even if a visitor manually types a URL.

## CSRF protection

- `SecurityFilter` checks every state-changing HTTP method (anything other than GET, HEAD, or OPTIONS) against the random token stored in that session. The submitted token must match using a constant-time comparison.
- Hidden `_csrf` values are included in the login, registration, logout, and booking forms. Future admin write forms are covered automatically because the filter checks all state-changing requests.
- A missing or incorrect token gets HTTP 403 and the controlled `forbidden.jsp` page. The filter does not display exception details.

## Booking and reservation ownership

- `BookingServlet` uses the authenticated session's user ID; it no longer selects a temporary demo user.
- `BookingService.assertCanView(Reservation, User)` is the single ownership rule. It allows an ADMIN to view any reservation and a CUSTOMER to view only a reservation whose user ID matches their own.
- `BookingService.findByConfirmationCode()` calls that rule before building a confirmation DTO. A different customer gets a not-found response, which does not disclose whether the code belongs to another person.
- `BookingService.findMyReservations()` queries only the logged-in customer's reservations, applies the same ownership check to each result, and returns newest first. `MyReservationsServlet` only permits CUSTOMER accounts.
- `ReservationRepository` is the only class that uses `EntityManager`; its JPQL uses named parameters and an entity graph to load the values needed for display while the transaction is open.

## Administration

- `SecurityFilter` protects `/admin` and `/admin/*` and requires the session role `ADMIN` before a request reaches an admin page.
- `AdminService.requireAdmin()` independently reloads the acting user by ID and checks `Role.ADMIN` at the start of every public service operation. This is the service-side check, so another caller cannot rely only on the web filter.
- Admin POST forms include `_csrf`; the existing `SecurityFilter` validates every state-changing request before dispatching it. Movie updates and showtime creation use POST/Redirect/GET.
- `AdminService.checkInReservation()` is the single place for the reservation status rule. Only `CONFIRMED` is eligible; already checked-in and cancelled reservations return safe outcomes without changing state. The CONFIRMED-to-CHECKED_IN assignment is currently a student TODO and therefore check-in is not complete yet.
- The admin reservation view is built inside `AdminService` while the transaction is open. `ReservationRepository` fetches the customer with an entity graph so the JSP does not traverse lazy data after the service returns.

## Error handling and dependency scope

- `SecurityFilter` and `MyReservationsServlet` route access denials to `forbidden.jsp`; `web.xml` also maps HTTP 403 to that page. Existing 404/500/unexpected-error mappings continue to use the safe generic error page.
- `at.favre.lib:bcrypt` is the single normal-scope dependency. Jakarta EE APIs stay `provided` because WildFly supplies them. BCrypt must be packaged in the WAR because it is an application library, not part of Jakarta EE or WildFly's platform API.

## REST API path (planned, Milestone 9)

**Not implemented yet.** REST resources must reuse the application's existing service methods for the requested operations and apply the same checks as the web paths: require login for protected operations, enforce the ADMIN role on admin endpoints, and call `BookingService.assertCanView()` for reservation reads. Do not copy these rules into separate REST-only checks; if a check needs to be shared across HTTP layers, put it in a shared security/service method and have both layers call it.

## Scope note

This is a classroom development security layer. The demonstration passwords are public by design, and the app uses local HTTP in the supplied WildFly setup. Do not deploy the sample accounts as real credentials.
