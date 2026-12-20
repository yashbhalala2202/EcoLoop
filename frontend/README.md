# EcoLoop frontend

React, Vite, Tailwind CSS, and JavaScript frontend for EcoLoop.

## Requirements

- Node.js 20.19+ or 22.12+
- npm

## Local setup

```powershell
npm install
Copy-Item .env.example .env
npm run dev
```

Set `VITE_API_BASE_URL` in `.env` to the backend API base URL. The example uses
`http://localhost:8080/api/v1`. Never commit `.env`; it is git-ignored.

Available scripts:

- `npm run dev` — start the Vite development server.
- `npm run build` — create a production build.
- `npm run lint` — run Oxlint.
- `npm run preview` — preview the production build locally.

The app shell currently includes public, citizen, collector, and admin
placeholders. API calls should use the shared Axios client in `src/api/client.js`.
