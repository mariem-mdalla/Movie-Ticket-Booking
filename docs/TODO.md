# Project TODO

- [ ] Implement the remaining Rooms and Access information pages, plus the Admin Rooms and Users screens if they remain part of the desired scope.
- [ ] Add Contact and Terms & Privacy content/pages or remove those links if they are not needed.
- [ ] Translate the customer-facing site and API validation messages to French, with a way to switch between French and English.
- [x] Deploy the Milestone 9 WAR locally and run `requests/milestone-9-api.ps1`: booking, duplicate-seat conflict, and reservation privacy returned the expected statuses.
- [x] Add Milestone 10 service, H2 repository, concurrent booking, and REST access and response tests. The Maven test run passed.
- [x] Add the PostgreSQL production profile, schema, datasource setup and backup/restore instructions. Live deployment and restore verification remain open.
- [x] Add API-only JWT authentication while retaining HttpSession for browser pages. Configure `CINEMA_JWT_SECRET` before WildFly starts.
- [ ] Run the updated JWT API flow on WildFly and verify expiry, logout and the production secret setup.
- [ ] Populate Supabase with seed/sample data, provision the admin account, then verify the app connects and the schema validates. The current tables are empty.
- [ ] Add French translations with a language switch and finish the visual design pass after the route/page list is agreed.
- [ ] Complete a clean-server deployment and browser walkthrough for the full customer and admin booking flows.
- [ ] Finish the remaining production checklist and update README run/API instructions after those checks.
