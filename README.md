# LibraryPro — Frontend

This branch contains only the Angular frontend in `frontend/`. The working full-stack project remains on [yuvan-backend](https://github.com/gladson041104-tech/Online-Book-Management/tree/yuvan-backend).

## Run locally

Install Node.js 24 and npm, then in VS Code open the `frontend` folder and run:

```powershell
npm ci
npm start
```

Open http://localhost:4200. The existing development proxy forwards `/api/**` to Spring Boot at http://127.0.0.1:8080. Start the matching [backend branch](https://github.com/gladson041104-tech/Online-Book-Management/tree/backend) in a separate checkout before logging in.

Use your locally configured admin credentials. Do not commit credentials or node_modules.

This is a component-only checkout. Do not merge it directly into the full-stack branch, because files belonging to the other component are intentionally absent. Integrate source changes by path into the full-stack checkout.
