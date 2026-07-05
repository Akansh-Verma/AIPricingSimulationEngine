# AI Pricing Platform Frontend

A polished, interview-ready React frontend for the AI Pricing Simulation Engine.

## Features

- JWT-based login with persisted auth state
- Dashboard with KPI cards, recent uploads, and health status
- Upload workflow and file library experience
- Scenario comparison views with summary and segment detail cards
- Audit timeline and operational health views
- Responsive layout with dark mode support

## Stack

- React 19
- Vite
- TypeScript
- Tailwind CSS
- React Router
- TanStack Query
- Axios
- Sonner
- Lucide React

## Run locally

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Set the backend URL in `.env` if your API runs elsewhere:

```env
VITE_API_BASE_URL=http://localhost:8080
```

## Demo credentials

- Analyst: analyst / analyst123
- Admin: admin / admin123

## Notes

The UI is intentionally lightweight and designed to look like an internal pricing platform used by analysts and operators. It integrates with the existing Spring Boot API endpoints for auth, files, comparison, and health checks.
