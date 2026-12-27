# Supabase setup for WildFly

This guide is for the existing remote Supabase project. It does not require a local PostgreSQL server. Your Supabase screenshot already showed the seven application tables, so do not run the schema SQL again.

## 1. Copy the Supabase connection details

In the Supabase project, open **Connect** and choose **Session pooler**. Copy its host, port, database, and username. Keep the session-pooler username exactly as Supabase displays it. If you forgot the database password, reset it from **Connect → Reset database password** or **Database → Settings → Database access**. Supabase does not show the old password again.

## 2. Set the values before WildFly starts

Open PowerShell. Enter the connection values and the database password. The password prompt is hidden.

```powershell
$env:CINEMA_DB_HOST = Read-Host 'Supabase session pooler host'
$env:CINEMA_DB_PORT = Read-Host 'Supabase session pooler port'
$env:CINEMA_DB_NAME = Read-Host 'Supabase database name'
$env:CINEMA_DB_USER = Read-Host 'Supabase database username'
$dbSecret = Read-Host 'Supabase database password' -AsSecureString
$env:CINEMA_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $dbSecret).Password
$env:CINEMA_DB_URL = 'jdbc:postgresql://' + $env:CINEMA_DB_HOST + ':' + $env:CINEMA_DB_PORT + '/' + $env:CINEMA_DB_NAME + '?sslmode=require'
```

Set the JWT signing secret in this same window. Keep it private and keep the same value across WildFly restarts.

```powershell
$jwtBytes = [byte[]]::new(32)
[Security.Cryptography.RandomNumberGenerator]::Fill($jwtBytes)
$env:CINEMA_JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
```

The first time you deploy to an empty Supabase database, enable sample movies, rooms, seats, and showtimes before startup:

```powershell
$env:CINEMA_SEED_SAMPLES = 'true'
```

Check that the URL exists without printing your password:

```powershell
$env:CINEMA_DB_URL
```

Start WildFly from that same PowerShell window so it inherits these values:

```powershell
Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
.\standalone.bat
```

If WildFly was already running before the variables were set, stop it with Ctrl+C and start it again from this window. An unresolved `${env.CINEMA_DB_URL}` means the running WildFly process did not inherit the variable.

## 3. Register the PostgreSQL JDBC driver once

Download the PostgreSQL JDBC driver to `C:\drivers\postgresql.jar`. In another PowerShell window, connect to WildFly:

```powershell
Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
.\jboss-cli.bat --connect
```

At the CLI prompt, check whether the driver is already installed:

```text
/subsystem=datasources:installed-drivers-list
```

If `postgresql.jar` is listed, skip deployment. If it is not listed, deploy it:

```text
deploy C:/drivers/postgresql.jar --name=postgresql.jar
```

If WildFly says the name already exists, do not repeat the command. Check the installed-driver list again.

## 4. Add and test the datasource

Check whether the datasource already exists:

```text
/subsystem=datasources/data-source=CinemaPostgresDS:read-resource
```

If it exists, skip the add command and test the connection. If it does not exist, add it:

```text
data-source add --name=CinemaPostgresDS --jndi-name=java:jboss/datasources/CinemaPostgresDS --driver-name=postgresql.jar --connection-url="${env.CINEMA_DB_URL}" --user-name="${env.CINEMA_DB_USER}" --password="${env.CINEMA_DB_PASSWORD}" --enabled=true
```

Then test the connection:

```text
/subsystem=datasources/data-source=CinemaPostgresDS:test-connection-in-pool
```

Continue only when the result is `true`. If the URL expression cannot be resolved, stop WildFly and repeat step 2 and step 3. The database variables must be present in the PowerShell window that starts WildFly, not only in the CLI window.

## 5. Build and deploy

From the project root:

```powershell
Set-Location 'C:\Users\MSI\IdeaProjects\MovieTicketBooking'
.\mvnw.cmd -Pproduction clean package
```

At the WildFly CLI prompt, deploy the generated WAR:

```text
deploy C:/Users/MSI/IdeaProjects/MovieTicketBooking/target/MovieTicketBooking-1.0-SNAPSHOT.war --force
```

The production profile uses Hibernate `validate`: the app checks the existing Supabase schema and does not create or update tables. Look in the WildFly log for successful deployment and schema validation. Then open `http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/`.

## 6. Create an admin account

Public registration creates CUSTOMER accounts only. Register the account through the site, then in the Supabase **SQL Editor** promote only that account:

```sql
UPDATE users
SET role = 'ADMIN'
WHERE username = 'your_registered_username'
  AND role = 'CUSTOMER'
RETURNING username, role;
```

Confirm the result shows your username and `ADMIN`. Sign in through the regular Login page. Admin login opens the admin dashboard.

### Add another administrator later

Repeat the same process for each new staff member: have them register a separate account through the site, then promote that exact username in Supabase SQL Editor with the `UPDATE` statement above. Public registration never assigns ADMIN. After the role change, that staff member must sign out and sign in again so the new role is loaded into the session.

## 7. Admin bookings and walk-in confirmation codes

On the seat page, an admin can choose a registered customer or **Walk-in customer · no account**. For a registered customer, the reservation is saved to that customer's account. For a walk-in, the reservation is saved under the admin account because there is no customer account to own it. In both cases, the confirmation code is stored on the reservation in Supabase and shown on the reservation confirmation page. Give the walk-in customer that code; staff can use it on the Admin Check-in page. Walk-in bookings do not appear in a customer's My Reservations page.

## Notes

- The tables already created in your Supabase project should not be recreated. The schema file is `src/main/resources/db/schema-postgres.sql`; use it only for a genuinely new empty database.
- Sample data is off by default in production. Set `CINEMA_SEED_SAMPLES=true` before WildFly starts only when you want the app to seed movies, rooms, seats, and showtimes.
- Supabase database credentials and `CINEMA_JWT_SECRET` must not be committed or pasted into chat.
- Configure HTTPS before exposing the app publicly, then verify the session cookie has `HttpOnly` and `Secure`.

## Backup and restore (not executed)

These are planned instructions. No dashboard backup, `pg_dump`, or `pg_restore` has been run by the user.

### Review dashboard backups

1. Open the Supabase project dashboard and its database backup page.
2. Check whether the current plan provides automated backups, record the latest available backup time and retention period, and download a backup if the dashboard offers that option.
3. Keep the backup file outside the project repository and store it in an access-controlled location.

### Create a logical backup with `pg_dump`

1. Install PostgreSQL command-line tools compatible with the database version.
2. In Supabase **Connect**, select **Session pooler**. Copy the session-pooler host and username, and confirm the port and database shown by the dashboard. Use the pooler port shown there.
3. In PowerShell, set the values from the dashboard (the commands below use placeholders), choose a protected destination, then run `pg_dump`. It prompts for the database password.

   ```powershell
   $poolerHost = 'HOST_FROM_SUPABASE'
   $poolerPort = 'PORT_FROM_SUPABASE'
   $poolerUser = 'USER_FROM_SUPABASE'
   $backupFile = 'C:\secure-backups\cinema.dump'
   pg_dump --host=$poolerHost --port=$poolerPort --username=$poolerUser --dbname=postgres --format=custom --no-owner --no-acl --file=$backupFile --password
   ```

4. Confirm the command exits successfully and the dump file exists. Do not put the database password in the command line or save the dump inside this repository.

### Restore with `pg_restore` through the session pooler

1. Choose a separate disposable Supabase project/database for the restore rehearsal. Do not restore over the live project as a test.
2. In the target project's **Connect → Session pooler**, copy its host, port, and username. Use that target's database password.
3. Run `pg_restore` against the target database. It prompts for the password.

   ```powershell
   $restoreHost = 'TARGET_HOST_FROM_SUPABASE'
   $restorePort = 'TARGET_PORT_FROM_SUPABASE'
   $restoreUser = 'TARGET_USER_FROM_SUPABASE'
   $backupFile = 'C:\secure-backups\cinema.dump'
   pg_restore --host=$restoreHost --port=$restorePort --username=$restoreUser --dbname=postgres --no-owner --no-acl --exit-on-error --single-transaction --password $backupFile
   ```

4. Review the command output and compare restored table names and row counts with the source project's expected contents. Record the result and date only after completing the restore rehearsal.
