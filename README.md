# LibraryPro

LibraryPro brings together the Spring Boot project in `librarymanagement`, the Angular workspace in `frontend` (project name `LibMng`), and a Postman collection. One application runs the browser interface and REST API on the same computer.

## Start on Windows

If you have the packaged Windows download, extract it first. It includes **LibraryPro.jar** and the two launchers. You need Java 21. If you downloaded the source from GitHub, install a JDK 21, Node.js 24 with npm, and run **Build-Library.cmd** first. The first build needs internet access to download dependencies.

1. Double-click **Start-Library.cmd** to use a new local library, or **Start-MySQL.cmd** for your own MySQL database. Choose one. Stop an older Spring Boot instance on port 8080 first.
2. On the first run for that database, create an administrator with a new email address. Choose a password of at least 12 characters and at most 72 UTF-8 bytes. The password stays hidden while you type. No default login is shipped.
3. Wait for the ready message and open [LibraryPro](http://127.0.0.1:8080). Leave the terminal open. Use Ctrl+C to stop.
4. In **Settings**, choose a library name, loan period, and daily fine in rupees. Add a book, add a member, and use **Loans → Issue book**. Sign out and use the new member account to check its borrowing history.

### Storage

| Launcher | Storage | First run |
| --- | --- | --- |
| Start-Library.cmd | Embedded H2 under `%USERPROFILE%\.librarypro` | Creates a persistent local database. No MySQL setup is required. |
| Start-MySQL.cmd | MySQL at `localhost:3306/BookManagement` | Prompts for database credentials. Start MySQL and create the database first. |

These databases are independent. Switching launchers does not transfer records. Stop the application before copying its H2 data. Back up an existing MySQL database before connecting the new version. Hibernate's `update` setting can create tables and add columns. For a new database run the following in a MySQL client.

```sql
CREATE DATABASE IF NOT EXISTS BookManagement CHARACTER SET utf8mb4;
```

Use a database account scoped to this database. Change any real password that was stored in an earlier Git commit. Keep passwords, database dumps, local configuration, and Postman environments out of Git. If an administrator already exists, startup preserves that account. To create the first admin alongside existing member records, use a different email address from those records.

## Run from Spring Tools for Eclipse and VS Code

Use a separate Eclipse workspace if another project named `librarymanagement` is already imported. Your original checkout can stay in place.

1. **Spring Tools for Eclipse** — use File → Import → Maven → Existing Maven Projects. Select the `librarymanagement` directory containing `pom.xml`. Use JDK 21, then Run As → Spring Boot App. The backend port is 8080.
2. **First admin in an IDE** — if this database has no administrator and the IDE has no interactive console, supply `LIBRARY_ADMIN_EMAIL` and `LIBRARY_ADMIN_PASSWORD` under Run Configurations → Environment for the first start. Remove the two values after the account exists. An alternative is to run the matching Windows launcher once and stop it before running Spring Tools.
3. **MySQL profile** — to use your existing database, set `SPRING_PROFILES_ACTIVE=mysql`, `LIBRARY_DB_USER` and `LIBRARY_DB_PASSWORD` in the backend run configuration. Optionally set `LIBRARY_DB_URL` to the JDBC URL of another schema. Keep this run configuration private.
4. **VS Code** — open the `frontend` folder, then run the following in its terminal.

```powershell
npm ci
npm start
```

Open [the Angular development server](http://localhost:4200). Its proxy forwards `/api/**` to Spring Boot at `127.0.0.1:8080`. After a frontend change, rebuild the JAR if you want the copy served on port 8080 to include it.

## Accounts and circulation

- Administrators manage titles, copies, members, categories, reports and settings. Changing a category name updates its books. Reassign all titles before deleting a category. Books and members linked to loan history are preserved.
- Members can search the catalogue and read their own history. Only an administrator can create or edit a borrower account. Leaving the new password blank in the edit form preserves the existing password.
- The web app holds its access token in memory. Refreshing the page, restarting the backend, or reaching the two-hour token expiry requires a new sign-in.
- Book totals count titles. Availability counts individual copies. One issue reduces available stock by one. One return restores it. A duplicate return is rejected.
- New loans initially last 14 days with no fine. A loan keeps the due date and daily rate used at issue. A late return stops the fine growing. **Mark paid** records an offline payment. Existing loans without a daily rate have no retroactive fine.
- **Reports** filters loans by issue date and status. The CSV export includes the complete filtered selection. It contains borrower information, so store it privately.

## Postman

Import [LibraryPro.postman_collection.json](postman/LibraryPro.postman_collection.json). Set `adminEmail` and `adminPassword` privately in a local Postman environment. The default `baseUrl` is `http://127.0.0.1:8080`. The first request saves a Bearer token for later requests. Clear the token before sharing or exporting your collection.

Run folder 01 for login and read-only checks. Run folder 02 only against a test database. It creates a sample category, book, member and loan, verifies stock and returns the copy. The sample records remain for history.

| Action | Request |
| --- | --- |
| Login | `POST /api/auth/login` |
| Dashboard | `GET /api/dashboard` |
| Manage books, categories and members | `GET` and `POST` on `/api/books`, `/api/categories`, `/api/members`. Append `/{id}` for individual reads, updates and deletion. |
| Search titles, authors, categories and ISBNs | `GET /api/books/search/all?keyword=Java&page=0&size=10` |
| Available titles | `GET /api/books/available?page=0&size=10` |
| Loan history | `GET /api/loans`, `GET /api/loans/member/{id}`, `GET /api/me/loans` |
| Issue or return | `POST /api/loans/issue`, `PUT /api/loans/return/{id}` |
| Record an offline payment | `PUT /api/loans/{id}/fine-paid` |
| Library policy | `GET /api/settings`, `PUT /api/settings` |

## Build and test manually

From the repository root in PowerShell, run the following commands.

```powershell
Set-Location frontend
npm ci
npm test -- --watch=false
npm run build
Set-Location ..\librarymanagement
.\mvnw.cmd clean package
java -jar target\LibraryPro.jar
```

On macOS or Linux use `./mvnw clean package` and `java -jar target/LibraryPro.jar`. The backend integration tests use a disposable in-memory H2 database and generated test credentials. The packaged app binds to the loopback interface and is intended for local use.
