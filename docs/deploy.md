# Docker Compose Deployment

This project runs three services with Docker Compose:

- `mysql`: MySQL 8 database
- `backend`: Spring Boot REST API
- `frontend`: Next.js web app

## Environment Files

Copy the example file and set real passwords:

```bash
cp .env.example .env
```

Required values:

```bash
MYSQL_ROOT_PASSWORD=change-me
MYSQL_DATABASE=mystery_game
MYSQL_USER=mystery_user
MYSQL_PASSWORD=change-me
FRONTEND_ORIGIN=http://localhost:3000
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
SPRING_PROFILES_ACTIVE=dev
```

Do not commit `.env`.

## Internal vs Browser URLs

Docker internal service-to-service traffic uses Compose service names.

- Backend connects to MySQL with `DB_HOST=mysql`.
- The browser does not know Docker service names.
- The browser-facing API URL must be reachable from the user's browser.

For local development on the same machine:

```bash
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
FRONTEND_ORIGIN=http://localhost:3000
```

For a mini PC on your network:

```bash
NEXT_PUBLIC_API_BASE_URL=http://MINI_PC_IP:8080
FRONTEND_ORIGIN=http://MINI_PC_IP:3000
```

For production with a domain:

```bash
NEXT_PUBLIC_API_BASE_URL=https://api.example.com
FRONTEND_ORIGIN=https://example.com
SPRING_PROFILES_ACTIVE=prod
```

`NEXT_PUBLIC_API_BASE_URL` is embedded into the client bundle during the frontend build. Rebuild the frontend after changing it.

## Run

Build and start all services:

```bash
docker compose up -d --build
```

Open:

```text
http://localhost:3000
```

## Logs

Backend logs:

```bash
docker compose logs -f backend
```

Frontend logs:

```bash
docker compose logs -f frontend
```

MySQL logs:

```bash
docker compose logs -f mysql
```

## Stop

Stop containers:

```bash
docker compose down
```

Stop containers and delete database data:

```bash
docker compose down -v
```

Warning: `docker compose down -v` deletes the `mysql_data` volume. Existing DB data will be permanently removed.
