# Project TODO

- [ ] Implement the remaining Rooms and Access information pages, plus the Admin Rooms and Users screens if they remain part of the desired scope.
- [ ] Add Contact and Terms & Privacy content/pages or remove those links if they are not needed.
- [ ] Translate the customer-facing site and API validation messages to French, with a way to switch between French and English.
- [x] Deploy the Milestone 9 WAR locally and run `requests/milestone-9-api.ps1`: booking, duplicate-seat conflict, and reservation privacy returned the expected statuses.
- [x] Add Milestone 10 service, H2 repository, concurrent booking, and REST access and response tests. The Maven test run passed.
- [x] Add the Supabase production profile, schema, and datasource setup. Live deployment and backup/restore verification remain open.
- [x] Add API-only JWT authentication while retaining HttpSession for browser pages. Configure `CINEMA_JWT_SECRET` before WildFly starts.
- [x] Add the admin seat-booking flow for a registered customer or a walk-in customer. The new flow still needs a build and browser check.
- [ ] Push the latest local admin booking, registration, header and Supabase documentation changes before deploying them elsewhere.
- [ ] Build and deploy the latest production WAR, connect WildFly to Supabase, and confirm Hibernate validates the existing schema.
- [ ] Complete the Milestone 9 live API walkthrough: login, public GETs, booking 201, duplicate seat 409, second customer privacy 404, and owner/admin reservation access. Use real Supabase accounts; the supplied script starts with a development-only demo account.
- [ ] Verify the new admin booking flow in the browser for both a registered customer and a walk-in. Confirm the walk-in confirmation code appears and can be used at Admin Check-in.
- [ ] Provision at least one admin in Supabase and add sample movies, rooms, seats and showtimes if the database is still empty.
- [ ] Finish Milestone 11 production checks: HTTPS cookie flags, Supabase backup/restore, and clean-server customer/admin walkthrough.
- [ ] Add French translations with a language switch and finish the visual design pass across all existing pages.
- [ ] Decide whether to build the remaining Rooms, Access, Admin Rooms, Admin Users, Contact, and Terms & Privacy pages.
