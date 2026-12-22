# LibraryPro — Backend

This branch contains the Spring Boot REST API in `librarymanagement/` and the Postman collection in `postman/`. The working full-stack project remains on [yuvan-backend](https://github.com/gladson041104-tech/Online-Book-Management/tree/yuvan-backend).

## Run locally

Use JDK 21. In Spring Tools for Eclipse import `librarymanagement` as an existing Maven project. In its Spring Boot run configuration, set `LIBRARY_ADMIN_EMAIL` and `LIBRARY_ADMIN_PASSWORD` privately for the first run. Use a valid email and a password of at least 12 characters and at most 72 UTF-8 bytes. Click Apply, then Run.

The default profile uses local H2 storage. Wait for the LibraryPro ready message. The API listens at http://127.0.0.1:8080. Use the [frontend branch](https://github.com/gladson041104-tech/Online-Book-Management/tree/frontend) in a separate checkout; its Angular development proxy connects to the API. Test the protected API through the frontend or import `postman/LibraryPro.postman_collection.json` and use a private Postman environment.

No default admin password is shipped. Do not commit credentials, local databases, or Postman environments. A response of 401 from the protected dashboard endpoint before signing in is expected.

This is a component-only checkout. Do not merge it directly into the full-stack branch, because files belonging to the other component are intentionally absent. Integrate source changes by path into the full-stack checkout.
