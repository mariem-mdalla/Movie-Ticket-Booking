# Run and Test the Movie Ticket Booking App

This is a local development guide for the existing project. It does not install a server or change application code.

## What you need

- Eclipse Temurin JDK 21
- The project Maven wrapper (`mvnw.cmd`)
- WildFly 41.0.1.Final at `C:\servers\wildfly-41.0.1.Final`

The development persistence unit uses WildFly's H2 datasource `java:jboss/datasources/ExampleDS`. Its schema is configured to be created when the app starts. This is a development database, not the PostgreSQL production setup planned for later.

## 1. Build the WAR

Open PowerShell in the project folder:

```powershell
Set-Location 'C:\Users\MSI\IdeaProjects\MovieTicketBooking'
```

Build from clean source:

```powershell
.\mvnw.cmd clean package
```

If the wrapper fails and installed Maven is available, use:

```powershell
mvn clean package
```

Wait for `BUILD SUCCESS`. Maven creates:

```text
target\MovieTicketBooking-1.0-SNAPSHOT.war
```

The build packages the app. It does not prove WildFly can deploy it or that the JSPs render correctly.

## 2. Start WildFly

Open a second PowerShell window and run:

```powershell
Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
.\standalone.bat
```

Leave this window open. Wait for WildFly to report that it started and that its management interface is listening on port `9990`. If startup ends with an error, stop here and read the first server error; the WAR has not been tested yet.

During the last Codex-side startup attempt, WildFly stopped before deployment with `XNIO001001: No XNIO provider found`. That is a server startup issue, not a successful deployment result. If it happens on your machine, save the complete first error block from the server window.

## 3. Deploy the WAR

In another PowerShell window, run the CLI from WildFly's `bin` folder. Its working folder matters because it needs to find `jboss-modules.jar`.

```powershell
Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
.\jboss-cli.bat --connect --command="deploy C:\Users\MSI\IdeaProjects\MovieTicketBooking\target\MovieTicketBooking-1.0-SNAPSHOT.war --force"
```

Wait for the CLI to report success. You can also look in the server window for a message that the `MovieTicketBooking-1.0-SNAPSHOT.war` deployment completed. A `POST_MODULE` failure means deployment did not succeed.

## 4. Open the app

Visit:

```text
http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/
```

Useful routes:

- `/` — today's programme/home page
- `/movies` — movie catalog
- `/showtimes` — showtimes
- `/register` and `/login` — customer account pages
- `/my/reservations` — signed-in customer's reservations
- `/admin` — admin dashboard
- `/admin/movies` — admin movie list
- `/admin/movies/form` — add a movie; add `?id=1` to edit movie 1
- `/admin/showtimes/new` — create a showtime
- `/admin/check-in` — find a reservation by confirmation code

The demo usernames and passwords are in the project README. They are for local testing only.

After an ADMIN signs in, the URL remains on the page they were already viewing. Click the visible **Admin dashboard** link in the header; the dashboard provides buttons for movie management, adding a movie, creating a showtime, and check-in. You do not need to type an `/admin/...` path by hand.

## 5. Manual Milestone 8 check

Use an ADMIN account from the README.

1. Open `/admin`. Confirm the dashboard appears. Open `/admin/movies`, add a movie, and edit it.
2. Submit a blank title and a duration outside 1–400. Confirm the form shows field messages and no movie is saved. Then save a valid movie.
3. Open `/admin/movies/form?id=999999`. Confirm the app shows its controlled not-found page, with no stack trace.
4. From the dashboard, click **New showtime**. Try a price above 100.00; it should be rejected. Save a valid movie, room, future start time, and price from 0.01 to 100.00. Confirm the app redirects and shows a success message. The server also validates missing or malformed fields even if browser controls prevent some invalid inputs from being submitted.
5. Open `/showtimes?date=YYYY-MM-DD` using the date you selected. Confirm the new showtime displays with the room and calculated end time. The admin now rejects same-room overlaps and screenings with less than 20 minutes between films.
6. Sign in as a CUSTOMER from the README, book a seat, and note the confirmation code on the confirmation page or My Reservations page. The customer presents this code to cinema staff; staff do not need a personal connection to the customer. Sign back in as ADMIN, click **Admin dashboard**, then **Check in by code**. Find the code and check the reservation in. Confirm the customer, room, date/time, seats, and status are displayed, and the **Check in** button appears for a confirmed reservation. Confirm the status changes to `CHECKED_IN`. A repeated check-in must report that it was already checked in without changing it again.
7. Try an unknown confirmation code. Confirm the page says it was not found and does not show a stack trace.

Also check role behavior: a logged-out visitor opening `/admin` should be sent to login, a CUSTOMER opening `/admin` should get the 403 page, and an ADMIN opening `/my/reservations` should get the 403 page.

## Current test status

The latest `mvnw.cmd clean package` run succeeded, compiled 52 Java files, and generated the WAR after the check-in display and navigation fixes. The project currently has no test cases for Maven to run. WildFly is not listening on ports 9990 or 8080 in this environment, so these latest fixes have not been redeployed or browser-checked. A previous WildFly start failed with the XNIO provider error above. Do not call the updated Milestone 8 build runtime-tested until the manual checks above pass against this WAR.

## What remains in the assignment

The assignment confirms these remaining work areas:

1. REST API: implement the listed movie, showtime, seat-availability, reservation-create, and reservation-by-code endpoints; document the actual routes and responses in `docs/api.md`.
2. Tests: add unit and integration coverage, especially the required concurrent same-seat case. Two concurrent requests for the same showtime and seat must produce one successful reservation and one handled conflict. Add coverage for authorization/ownership and the API as appropriate.
3. Production and submission preparation: configure PostgreSQL separately from development H2; complete the README with development and production run steps, test instructions, API summary, demo accounts, and limitations; finish the production checklist; deploy to a clean server and exercise the main flow.

Your proposed Milestones 9, 10, and 11 are a sensible way to split those assignment requirements. The assignment's suggested working order groups the API and tests together, followed by PostgreSQL, packaging, and documentation. First finish the Milestone 8 deployment and browser checks above. The screen designs can be prepared in parallel; apply them one screen at a time after the related behavior works.
