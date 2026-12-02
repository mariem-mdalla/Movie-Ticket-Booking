# Design Pass 2 — Registration and Login

## Goal

Adapt the supplied CINÉMA registration and login references to the existing customer account pages while keeping the app's current authentication behavior and using only true product claims.

## What changed and why

- Both pages now use the reference's split layout: a cinema story and still image beside the existing account form.
- The supplied registration reference image was cropped to create `src/main/webapp/images/cinema-still.jpg`. It is decorative and is not identified as a movie in the application.
- Login still posts the username, password, CSRF token, and safe `returnTo` value to the existing `/login` route. It continues to show the app's existing notice and field-level error messages.
- Registration still posts username, password, password confirmation, CSRF token, and safe `returnTo` value to `/register`. The displayed username and password requirements match the existing server validation.
- The shared header keeps the current Movies and Programme links and existing Login/Register links. The active account-link presentation is styled on the account pages without changing servlet behavior.
- The page copy describes only existing actions: making an account, signing in, reserving seats, viewing reservations, and using a confirmation code.
- The pages declare UTF-8 and use the shared header, footer, stylesheet, and existing CSS class structure.

## Explicitly not added

No email delivery claim, password-visibility control, membership, newsletter, trailer, rating, payment, session-duration claim, fabricated screening date/room, or static interface-state examples were added. No authentication Java logic, database behavior, route, or servlet was changed.

## Files changed

- `src/main/webapp/WEB-INF/views/login.jsp` — login page presentation around the existing form.
- `src/main/webapp/WEB-INF/views/register.jsp` — registration page presentation around the existing form and validation hints.
- `src/main/webapp/WEB-INF/views/fragments/header.jspf` — active account navigation classes for the account pages.
- `src/main/webapp/css/site.css` — responsive split layout, form styling, and account-page navigation states.
- `src/main/webapp/images/cinema-still.jpg` — cropped decorative image from the user-supplied registration reference.
- `AI_USAGE.md` — record of this AI-assisted design pass.

## What I can explain

*(User to fill in after reviewing the changed files.)*

## Build and verification

Command run: `mvnw.cmd -DskipTests clean package` from the project directory.

Result: `BUILD SUCCESS`; Maven compiled 52 Java source files and generated `target/MovieTicketBooking-1.0-SNAPSHOT.war`. Tests were skipped. Maven WAR packaging copies JSPs and static assets but does not compile JSPs. The WAR was not deployed to WildFly and the pages were not browser-checked, so runtime rendering and visual fidelity still need confirmation in the running app.
