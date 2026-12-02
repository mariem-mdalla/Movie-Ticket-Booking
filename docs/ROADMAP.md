# Movie Ticket Booking: Roadmap

This roadmap records current implementation status and remaining work. Milestones 7 and 8 below are completed feature records; see `docs/TODO.md` for current next steps.

## Current state

Milestones 1–9 have implementation in place, including the customer/admin pages and JAX-RS JSON API. The API has a successful package build record in `docs/MILESTONE_9_LEARNING_LOG.md`; live behavior still needs WildFly deployment and the documented request walkthrough.

The rendered pages include:

1. Welcome page (legacy view; the root uses the showtime flow)
2. Public movie list
3. Showtime list
4. Seat map and booking form
5. Reservation confirmation
6. Login, registration, and My Reservations
7. Admin dashboard, movie management, showtime creation, and reservation check-in
8. Shared error and 403 pages

The seat-status URL returns JSON for the seat map's refresh and is not an HTML page. `index.jsp` forwards to the welcome page; it is not a separate screen.

## Completed page milestones

| Page | Milestone | Purpose |
| --- | ---: | --- |
| Login | 7 | Authenticate an existing customer or admin. |
| Register | 7 | Create a customer account; public registration must not allow the ADMIN role. |
| My Reservations | 7 | Show the signed-in customer's reservations in one list, newest first, and let them reopen details. |
| 403 Not Allowed | 7 | Explain that the user is signed in but does not have permission for a page or action. |
| Admin movie list | 8 | Let an admin review the movie catalog and choose a movie to edit. |
| Add/edit movie form | 8 | Let an admin create a movie or change an existing movie. |
| Create showtime | 8 | Let an admin choose a movie and room, enter a start time, and set a price. |
| Check-in by code | 8 | Let an admin look up a reservation code and mark that reservation checked in. |

The root page uses today's showtimes instead of the legacy welcome view. The JSON endpoints are not rendered pages.

## Milestone 7: Customer accounts and reservation history

Completed: Login, Register, My Reservations, 403, customer-only registration, session identity, password hashing, role checks, and reservation ownership. Guest booking returns to its seat map after login.

## Milestone 8: Admin operations

Completed: Admin movie list and edit/create form, showtime creation, and check-in-by-code page with role enforcement. Same-room showtime conflicts and the 20-minute turnaround are checked by the service.

## Later layout pass

Completed: The root uses the showtime flow, `/movies` remains a separate catalog, and the shared CINÉMA layout is applied. The old `welcome.jsp` is retained but is not the root page.

## Decisions already made

- Keep `/movies` as the plain catalog; the root home page shows today's showtimes.
- After login, return visitors to the same show's seat map. Do not save or restore the checked seat selection.
- Accept only an in-application return path, never a full URL, to prevent an external redirect.
- My Reservations is one list, newest first.
- ADMIN can open any reservation by code; CUSTOMER can open only their own reservation.
- Use the previously selected dark cinema theme for the layout/design pass.

Keep the learning log and `AI_USAGE.md` updated after each milestone.
