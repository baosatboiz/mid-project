# Frontend

## Overview

This module contains the shoe e-commerce storefront UI. It uses a React single-page app and communicates with backend services via the API Gateway.

## Tech Stack

| Component        | Choice               |
|------------------|----------------------|
| Framework        | React 18 |
| Styling          | Custom CSS |
| Package Manager  | npm |
| Build Tool       | Vite |

## Getting Started

```bash
# From project root
docker compose up frontend --build

# Or run locally
cd frontend
npm install
npm run dev
```

## Project Structure

```
frontend/
├── Dockerfile
├── package.json
├── nginx.conf
├── readme.md
├── index.html
└── src/
	├── main.jsx
	├── App.jsx
	└── styles.css
```

## Environment Variables

| Variable       | Description                | Default                  |
|----------------|----------------------------|--------------------------|
| `GATEWAY_URL` | API Gateway URL for Nginx proxy target | `http://gateway:8000` |

## Build for Production

```bash
npm run build
```

## Notes

- All browser API calls use `/api/*` and are reverse-proxied by Nginx to the Gateway service.
- The current UI is wired to product endpoints via the gateway: `/api/v1/products` and `/api/v1/products/{id}`.