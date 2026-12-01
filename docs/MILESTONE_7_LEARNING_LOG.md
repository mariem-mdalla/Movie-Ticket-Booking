# Milestone 7: Accounts, security, and My Reservations

## What we built and why

This milestone replaces the temporary shared booking identity with signed-in customer accounts. Passwords are stored as BCrypt hashes, visitors can register and log in, and each booking is attached to the account that submitted it. A shared filter applies session, role, and CSRF checks before a request reaches its servlet.

## Important files

- `pom.xml`: adds `at.favre.lib:bcrypt:0.10.2` as a normal dependency. BCrypt is not included in Jakarta EE, so it must be packaged in the WAR. The Jakarta EE API remains `provided` because WildFly supplies it.
- `AuthService.java`: registers CUSTOMER accounts, hashes passwords, verifies login passwords, and creates the known demonstration accounts.
- `UserRepository.java`: performs user lookup and insert/flush operations. It remains the only account class using `EntityManager`.
- `DemoAccountsInitializer.java`: seeds two ADMIN and one CUSTOMER demonstration account at startup. The old placeholder-only demo customer initializer was removed. On startup, these named local demo accounts are reset to their documented roles and passwords.
- `AuthenticatedUser.java`: a small value object carrying only the authenticated user's ID, username, and role to the login servlet.
- `SecuritySupport.java`: centralizes session attribute names, CSRF token creation/rotation, and validation of in-app return paths.
- `SecurityFilter.java`: validates CSRF on every state-changing HTTP method, requires login for `/my/*`, `/admin/*`, `/book`, and `/reservation`, and checks CUSTOMER or ADMIN role where needed. Access-denied requests get HTTP 403 and a safe page.
- `RegisterServlet.java` and `register.jsp`: validate fields at the web boundary and display field-level errors. New registrations always become CUSTOMER.
- `LoginServlet.java` and `login.jsp`: authenticate with BCrypt, change the session ID after success, rotate the CSRF token, and redirect only to a validated path inside this application.
- `LogoutServlet.java`: handles the POST logout form and invalidates the session.
- `MyReservationsServlet.java` and `my-reservations.jsp`: display the current customer's reservations newest first, with a link to each confirmation.
- `BookingServlet.java`: takes the user ID from the authenticated session instead of looking up `demo-customer`.
- `BookingService.java`: now contains the single `assertCanView` ownership check. ADMIN can view any reservation; CUSTOMER can view only their own. The rule is used for both confirmation lookup and the reservation list.
- `ReservationRepository.java`: adds a named-parameter query for one user's reservations, newest first, and uses an entity graph to load display data before the transaction ends.
- `ReservationServlet.java`: requires the viewer ID when asking the service for a confirmation; another customer's code is treated as not found.
- `header.jspf`: shows Login/Register when logged out; otherwise it shows the username, My Reservations, an Admin link only for ADMIN, and a CSRF-protected Logout form.
- `seats.jsp`: adds a hidden CSRF token to the existing booking form without changing the seat-selection behavior.
- `forbidden.jsp` and `WEB-INF/web.xml`: provide a controlled 403 page and mark the session cookie HttpOnly.
- `site.css`: adds only the form, field-message, notice, list, and header-account classes needed by these pages. No inline styles or broad visual redesign were added.
- `README.md`: records the local demonstration accounts and their obvious test passwords.
- `docs/security.md`: maps where authentication, role, ownership, redirect, CSRF, session, and error checks occur.
- `AI_USAGE.md`: records that AI generated the milestone implementation and leaves the explanation field for the user.

## Where each check happens

1. **Registration validation:** `RegisterServlet` checks username syntax, password length, the BCrypt byte limit, and confirmation. The JSP displays a message beside the relevant field.
2. **Unique username:** `AuthService` checks the normalized name before insert; `UserRepository.saveAndFlush()` asks the database to enforce its unique key now. If two registrations race, `AuthService` converts the database unique-constraint conflict into the same field-level “already taken” result.
3. **Authentication:** `AuthService.authenticate()` verifies the submitted password against the BCrypt hash. The login page uses one generic credential error.
4. **Session fixation:** after successful authentication, `LoginServlet` changes the existing session ID before placing the authenticated user ID, username, and role in the session. It rotates the CSRF token at the same time.
5. **Login and role:** `SecurityFilter` protects `/my/*`, `/admin/*`, `/book`, and `/reservation`; it redirects visitors to login and applies the role checks before the servlet runs.
6. **Return URL:** `SecurityFilter` creates a path under this application's context path. `SecuritySupport.safeReturnPath()` rejects absolute/external URLs and paths outside the app before the login servlet can redirect there.
7. **CSRF:** `SecurityFilter` checks the session token on every non-read-only request. Login, registration, logout, and booking forms send a hidden `_csrf` value. Missing or wrong tokens receive HTTP 403.
8. **Reservation ownership:** `BookingService.assertCanView()` checks the viewer against the reservation owner. Both confirmation lookup and My Reservations use this same check. A different customer's code receives 404.
9. **HttpOnly:** `WEB-INF/web.xml` sets `http-only` on the session cookie.

## BCrypt choice

The selected artifact is `at.favre.lib:bcrypt:0.10.2`. Its project documentation says the library compiles to Java 7 bytecode and documents the hash and verify APIs, making its bytecode compatible with Java 21. The library is an ordinary compile/runtime dependency so Maven includes it in `WEB-INF/lib`; `jakarta.jakartaee-api` remains provided by WildFly. The work factor is 10 as required. BCrypt generates and stores its salt as part of the encoded hash.

## Demonstration accounts

These are local classroom accounts, not real credentials: `admin` / `Admin123!`, `admin2` / `Admin456!`, and `demo-customer` / `Customer123!`. Startup stores BCrypt hashes, not these plaintext passwords. See the README for the table.

## Build and manual deployment

Build from the project folder:

```powershell
Set-Location C:\Users\MSI\IdeaProjects\MovieTicketBooking
.\mvnw.cmd -DskipTests clean package
```

If the wrapper fails, the installed Maven fallback is:

```powershell
mvn clean package
```

If WildFly is not running, start it in another PowerShell window:

```powershell
Set-Location C:\servers\wildfly-41.0.1.Final
.\bin\standalone.bat
```

With the server running, copy the new WAR to the deployments directory:

```powershell
Copy-Item C:\Users\MSI\IdeaProjects\MovieTicketBooking\target\MovieTicketBooking-1.0-SNAPSHOT.war C:\servers\wildfly-41.0.1.Final\standalone\deployments\
```

Then open `http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/`. Test registration, login/logout, browsing while logged out, requiring login to book, booking under the signed-in customer, My Reservations, ownership denial, role denial, and CSRF rejection. No tests were requested or run and WildFly was not deployed from this build.

`Set-Location` changes the terminal's current folder. `mvnw.cmd` runs this project's Maven wrapper; `-DskipTests` skips tests; `clean` removes generated files from `target`; and `package` compiles the Java code and creates the WAR. `standalone.bat` starts WildFly. `Copy-Item` copies the WAR into WildFly's watched deployment folder so the server deploys it.

## Verification status

`mvnw.cmd -DskipTests clean package` completed with `BUILD SUCCESS`, compiling 44 Java source files with Java release 21 and producing `target/MovieTicketBooking-1.0-SNAPSHOT.war` (187,752 bytes). Inspecting the WAR confirmed the BCrypt 0.10.2 JAR and its `bytes` 1.5.0 dependency are packaged under `WEB-INF/lib`, along with the login, registration, My Reservations, and 403 JSPs. Tests were skipped. A successful WAR build confirms Java compilation and packaging; it does not prove JSP rendering, filter behavior, authentication, CSRF handling, or deployment. Those require a WildFly/browser walkthrough.

## What I can explain

*(User to fill in after reviewing and explaining this milestone.)*
