# Design Pass 1 — Programme, Seat Selection, and Confirmation

## Goal

Adapt the supplied CINÉMA references to the existing Movie Ticket Booking pages while preserving the current servlet, form, reservation, and seat-availability behavior.

## What changed and why

- The programme page now uses an editorial spotlight followed by the dated showtime list. It displays existing movie title, description, duration, room, start/end time, and price data. A poster is displayed only when a movie already has a poster URL; the sample movies currently do not.
- The seat page now places the selected screening details above the map and a booking summary beside it on wide screens. The map continues to render the rows and seats returned from the database. The current seed has rows A–F with 8 seats per row, so the screen uses that 8-seat layout.
- The confirmation page presents the saved confirmation code, movie, room, date/time, seat labels, reservation total, and status as a ticket-style card.
- Prices on these screens and the existing showtime form are labeled in TND.
- The shared header uses the CINÉMA wordmark and links only to existing Movies and Programme pages. Existing account, admin, and customer links remain role-aware.
- The shared footer declares UTF-8 and uses the HTML entity `&#183;` for the middle dot to avoid mojibake such as `Â·`.
- Responsive styles were added to the existing `site.css`; the booking form, CSRF token, maximum of six selected seats, and taken-seat refresh remain in place.
- After reviewing the rendered confirmation screenshot on 2026-12-01, the long confirmation code was constrained to a smaller centered box with smaller type and safe wrapping. The page width and card spacing were reduced to give the existing movie, screening, seat, and total details a more compact hierarchy.

## Explicitly not added

These screens do not claim email delivery, seat holds or timers, cancellation or refunds, barcode/QR scanning, payment, membership, newsletters, trailers, ratings, or extra room/date features. The reference's sample 12-seat row was not copied because the seeded auditorium has 8 seats per row. No static “state A/B/C” labels were added.

## Files changed

- `src/main/java/com/movieticket/service/view/ShowtimeView.java` — adds display accessors for movie description, duration, and optional poster URL, plus a readable duration string.
- `src/main/java/com/movieticket/service/ShowtimeService.java` — fills those display fields from the already-loaded movie.
- `src/main/webapp/WEB-INF/views/showtimes.jsp` — programme layout and existing date/showtime navigation.
- `src/main/webapp/WEB-INF/views/seats.jsp` — screening summary, database-driven seat map, and booking summary layout.
- `src/main/webapp/WEB-INF/views/reservation.jsp` — ticket-style presentation of actual reservation fields.
- `src/main/webapp/WEB-INF/views/fragments/header.jspf` — CINÉMA branding and existing navigation labels.
- `src/main/webapp/WEB-INF/views/fragments/footer.jspf` — UTF-8 declaration and safe middle-dot entity.
- `src/main/webapp/css/site.css` — responsive styles for the three screens and shared header/footer.
- `src/main/webapp/WEB-INF/views/admin-showtime-form.jsp` — labels the current price input as TND.

## What I should learn

- How `ShowtimeView` carries display-ready values from the service to a JSP.
- How JSTL loops render each showtime and database-backed seat without putting Java code in the JSP.
- How the seat form keeps its existing POST action and CSRF field while CSS changes only its layout.
- How the `seat-map.js` updates the selected-seat summary and total.
- How a JSP fragment's encoding and HTML entities prevent incorrectly rendered punctuation.

## What I can explain

*(User to fill in after reviewing the changed files.)*

## Build and verification

Command run: `.\mvnw.cmd -DskipTests clean package` from the project directory.

The original design pass packaged successfully with `BUILD SUCCESS`; Maven compiled 52 Java source files and generated `target/MovieTicketBooking-1.0-SNAPSHOT.war`. Tests were skipped. Maven WAR packaging does not compile JSPs.

After the 2026-12-01 confirmation layout refinement, `clean package` could not delete the locked `target/test-classes` directory. A package attempt without `clean` then failed while copying `site.css` into the locked exploded WAR directory under `target`. An alternate-output attempt still targeted that same directory. Tests were skipped, and no updated WAR was produced. The updated JSP/CSS was not deployed or browser-checked, so its rendered appearance remains unverified.
