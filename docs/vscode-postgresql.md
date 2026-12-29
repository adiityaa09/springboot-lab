# Run in VS Code with PostgreSQL

Prerequisites: Java 21, VS Code with Extension Pack for Java and Spring Boot Extension Pack, and a running PostgreSQL server. The Maven wrapper downloads Maven/dependencies automatically.

1. Open this repository folder in VS Code (File > Open Folder).
2. In pgAdmin, connect to your local server using the password chosen when PostgreSQL was installed. Right-click Databases > Create > Database, enter `volunteer_shift_hub`, and save. Alternatively, run `CREATE DATABASE volunteer_shift_hub;` in a query window connected to the existing `postgres` database with auto-commit enabled.
3. Open a PowerShell terminal in VS Code and run:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'postgres'
$env:DB_USERNAME = 'postgres'
$credential = Get-Credential -UserName $env:DB_USERNAME -Message 'Enter your local PostgreSQL password'
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

Use your actual PostgreSQL login if it differs from `postgres`. For a different host, port or database, also set `$env:DB_URL = 'jdbc:postgresql://localhost:5432/volunteer_shift_hub'` with the correct values before starting. Keep the environment variables in the same terminal where you run Maven. Credentials are not committed to the repository.

4. Wait for `Started VolunteerShiftHubApplication`. Open http://localhost:8080/api/profiles; a new database returns a page object with `content: []`. Use the README sample requests or docs/request-checklist.md to create data. Hibernate creates the tables automatically in the database you created.
5. Stop with Ctrl+C. Restart using the same settings to verify records persist. In pgAdmin, refresh the database's public schema to inspect the generated tables.

The default profile still uses file-backed H2. Existing H2 records are not automatically migrated to PostgreSQL; recreate your sample records using the API. To return to H2 in this terminal:

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE, Env:DB_USERNAME, Env:DB_PASSWORD, Env:DB_URL -ErrorAction SilentlyContinue
.\mvnw.cmd spring-boot:run
```

Run the isolated H2 integration tests from a fresh terminal with `./mvnw.cmd clean verify`. PostgreSQL runtime connectivity must be verified with your own local database credentials; passing H2 tests alone does not verify it.

Troubleshooting: connection refused means the server/port needs checking; password authentication failed means the login/password needs correcting; database does not exist means step 2 is incomplete. If port 8080 is busy, stop the other app or set `$env:SERVER_PORT = '8081'` before starting.
