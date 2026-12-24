# Bag Store Frontend — Phase 1 (Auth + Skeleton)

## What's in this phase
- Vite + React + React Router + Tailwind CSS
- Axios client that automatically attaches the JWT to every request
- `AuthContext` (login / register / logout / current user)
- Login & Register pages wired to the real backend endpoints
  (`POST /api/auth/login`, `POST /api/auth/register`, `GET /api/auth/me`)
- `ProtectedRoute` for pages that require login (and an `adminOnly`
  variant for admin-only pages)
- Navbar + route skeleton for every future page (Products, Cart,
  Wishlist, Orders, Admin) — those pages currently render "Coming in
  a later phase" placeholders and will be filled in phase by phase.

## Setup
```bash
cd bag-store-frontend
npm install
cp .env.example .env
npm run dev
```
The app runs at http://localhost:3000 (fixed on purpose — see the
comment in `vite.config.js`, it must match the backend's CORS
allowed origin).

## Before running: start the backend first
1. Make sure PostgreSQL is running and `bag_store` database exists.
2. Set the `JWT_SECRET` env var the backend expects
   (`app.jwt.secret=${JWT_SECRET}` in application.properties).
3. Run the Spring Boot app — it should be listening on
   `http://localhost:8080`.

## Where this folder goes
Put this frontend folder **next to** your backend project, not
inside it, e.g.:
```
projects/
  bag_store/              <- your existing Spring Boot backend
  bag-store-frontend/      <- this folder
```
They are two independent projects (different build tools, different
deploy targets) that only talk to each other over HTTP.
