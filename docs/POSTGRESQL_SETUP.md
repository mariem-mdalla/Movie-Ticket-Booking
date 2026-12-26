# PostgreSQL and WildFly setup

These steps assume Windows PowerShell, PostgreSQL command line tools on PATH, and WildFly 41 at C:\servers\wildfly-41.0.1.Final. The database can be Supabase or local PostgreSQL.

## Use the Supabase database you already created

Your screenshot shows the seven tables and zero rows. That means the schema ran successfully. You do not need to run the schema script again. The next task is connecting WildFly to Supabase and starting the production WAR so it validates that schema.

In Supabase, open **Connect** and choose **Session pooler**. Copy the host, port, database and username. The shared session pooler is IPv4 compatible. Its username includes your project reference. Supabase's SQL Editor already ran your DDL in its selected database. If using psql instead, use that copied host, port, database and username and enter the password only at the prompt.

Set the datasource values in the PowerShell window that will start WildFly. Paste the host, port, database and username from Supabase. The URL uses SSL. Enter the database password at the secure prompt.

```powershell
$env:CINEMA_DB_HOST = Read-Host 'Supabase session pooler host'
$env:CINEMA_DB_PORT = Read-Host 'Supabase session pooler port'
$env:CINEMA_DB_NAME = Read-Host 'Supabase database name'
$env:CINEMA_DB_USER = Read-Host 'Supabase database username'
$cinemaSecret = Read-Host 'Supabase database password' -AsSecureString
$env:CINEMA_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $cinemaSecret).Password
$env:CINEMA_DB_URL = 'jdbc:postgresql://' + $env:CINEMA_DB_HOST + ':' + $env:CINEMA_DB_PORT + '/' + $env:CINEMA_DB_NAME + '?sslmode=require'
$jwtBytes = [byte[]]::new(32)
[Security.Cryptography.RandomNumberGenerator]::Fill($jwtBytes)
$env:CINEMA_JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
```

For production, keep one persistent randomly generated `CINEMA_JWT_SECRET` in the server's protected environment instead of generating a new value at each restart. The API signing secret must not be committed. A server restart with a different value invalidates existing tokens. Token logout revocation is currently held in application memory, so it does not survive a restart and is not shared across server instances.

Continue with the JDBC driver and datasource registration below. Keep the session pooler username exactly as Supabase provides it.

## Create the database

For local PostgreSQL, open psql as a PostgreSQL administrator and create a login. Set its password interactively.

```powershell
psql -h localhost -U postgres -d postgres -W
```

```sql
CREATE ROLE cinema_app LOGIN;
\password cinema_app
CREATE DATABASE movieticket OWNER cinema_app;
\q
```

For local PostgreSQL, run the schema once against the empty database. Enter the cinema_app password when prompted. For Supabase, the user has already run the schema in the SQL Editor.

```powershell
psql -h localhost -U cinema_app -d movieticket -W -v ON_ERROR_STOP=1 -f .\src\main\resources\db\schema-postgres.sql
```

Do not rerun the creation script against a populated database. Back up first and use reviewed migrations for later changes.

## Start WildFly with the datasource secret

Download the JDBC driver from https://jdbc.postgresql.org/download/ and save it as C:\drivers\postgresql.jar. The driver is deployed to WildFly as a JDBC 4 deployment.

For local PostgreSQL, enter CINEMA_DB_PASSWORD at the prompt and set CINEMA_DB_URL and CINEMA_DB_USER to your local database values. Also generate and set `CINEMA_JWT_SECRET` using the same PowerShell snippet above, then retain that value for future restarts. For Supabase, use the preceding environment setup. Start WildFly in that same PowerShell window so the server inherits the variables.

```powershell
$cinemaSecret = Read-Host 'PostgreSQL password for cinema_app' -AsSecureString
$env:CINEMA_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $cinemaSecret).Password
Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
.\standalone.bat
```

For a service, set the variable in the service's protected environment before starting it. Never store the password in the project or pass it as a literal CLI argument.

## Register the driver and datasource

In a second PowerShell window, start the CLI from WildFly's bin directory.

```powershell
Set-Location 'C:\servers\wildfly-41.0.1.Final\bin'
.\jboss-cli.bat --connect
```

At the CLI prompt, run these commands. The password expression is resolved by the server from its environment.

```text
deploy C:/drivers/postgresql.jar --name=postgresql.jar
/subsystem=datasources:installed-drivers-list
data-source add --name=CinemaPostgresDS --jndi-name=java:jboss/datasources/CinemaPostgresDS --driver-name=postgresql.jar --connection-url="${env.CINEMA_DB_URL}" --user-name="${env.CINEMA_DB_USER}" --password="${env.CINEMA_DB_PASSWORD}" --enabled=true
/subsystem=datasources/data-source=CinemaPostgresDS:test-connection-in-pool
```

Check the installed driver name in the list if WildFly reports a missing driver. The connection test should return true. If the server was already running before the environment variable was set, stop it and start it with the variable available.

## Deploy the production build

From the project root in a third window, build the WAR.

```powershell
.\mvnw.cmd -Pproduction clean package
```

At the connected CLI prompt, deploy the WAR using its absolute path.

```text
deploy C:/Users/MSI/IdeaProjects/MovieTicketBooking/target/MovieTicketBooking-1.0-SNAPSHOT.war --force
```

Check the server log for successful deployment and schema validation. Open http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT/ for a local smoke check. For real use, configure HTTPS before exposing the application. Inspect the session Set-Cookie header over HTTPS for HttpOnly and Secure.

Production starts empty. Set CINEMA_SEED_SAMPLES=true in the server environment before startup only if you want sample movies, rooms, seats and showtimes. Demo accounts remain disabled in the production build. Public registration creates CUSTOMER accounts only.

For a first administrator, generate a BCrypt hash locally with cost 10 or greater. For example, if Python is installed, install its bcrypt package in a local virtual environment and run this command. Enter a strong password at the prompt.

```powershell
py -m venv .admin-hash-env
.\.admin-hash-env\Scripts\python.exe -m pip install bcrypt
.\.admin-hash-env\Scripts\python.exe -c "import bcrypt,getpass; print(bcrypt.hashpw(getpass.getpass('Admin password: ').encode(), bcrypt.gensalt(rounds=10)).decode())"
```

Connect to movieticket as cinema_app with psql. Paste the hash at the prompt, then clear the clipboard. Keep the hash private.

```sql
\prompt 'BCrypt hash: ' bcrypt_hash
INSERT INTO users (username, password_hash, role)
VALUES ('cinema-admin', :'bcrypt_hash', 'ADMIN');
\unset bcrypt_hash
\q
```

Remove the local .admin-hash-env directory when finished. For a real deployment, use your organization's controlled account provisioning process.

## Backup and restore

Use PostgreSQL tools with an account authorized for the database. Passwords are prompted for with -W.

```powershell
pg_dump -h localhost -U cinema_app -W -Fc -d movieticket -f movieticket.dump
createdb -h localhost -U postgres -W -O cinema_app movieticket_restore
pg_restore -h localhost -U cinema_app -W --no-owner -d movieticket_restore movieticket.dump
```

Verify the restored data in the separate database before planning any recovery. Back up the external poster directory as well. Protect backups as they contain customer information.
