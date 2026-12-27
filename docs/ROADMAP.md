# CINÉMA project roadmap

This file separates implemented project areas from checks that still need the user's own confirmation.

## Milestone status

| Milestone | Current status |
| --- | --- |
| 1–8: application, booking, security, and admin operations | Implemented in the project. The user confirmed admin login and admin seat booking. The full browser walkthrough is not verified. |
| 9: JSON REST API and JWT login | Implemented. The user reports testing the deployed API cases listed in `docs/PRODUCTION_CHECKLIST.md`, including the other-customer `404` on production. |
| 10: automated tests | The user reports 15 tests passed with no failures, errors, or skips. `ConcurrentBookingTest` includes a comment explaining why removing the unique constraint would make its assertions fail. |
| 11: Supabase production setup | The user confirmed environment settings, the PostgreSQL driver and datasource, production WAR deployment, admin provisioning, RLS, the reservation-seat unique constraint, and production cross-customer privacy. Backup/restore, HTTPS Secure cookie behavior, clean-checkout deployment, and browser walkthrough remain not verified. |

## Existing rendered pages

The app has a public programme/home page, movie catalogue, showtime list, seat selection, reservation confirmation, login, registration, customer reservations, admin dashboard, movie list and edit form, showtime creation, check-in, and controlled error/access pages. These pages share the CINÉMA header, footer, stylesheet, and dark-and-gold visual system; their content layouts differ to fit each task. The legacy welcome route is retained and is not the root programme page.

The current header and footer do not link to Rooms, Access, Contact, or Terms & Privacy routes. Those information pages and Admin Rooms/Users screens do not exist. The header/footer links that remain target existing routes.

## Next project work

1. Finish the Milestone 11 checks marked **not verified** in `docs/PRODUCTION_CHECKLIST.md` when the user can perform them.
2. Review the visual pages in a browser; the latest styling changes have not had a browser walkthrough.
3. French translation is deferred. No other feature work is currently planned.
