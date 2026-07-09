# reasoning-game

닉네임 랭킹형 추리 게임 MVP입니다.

## Structure

```text
frontend/          Next.js + TypeScript + Tailwind CSS
backend/           Spring Boot + Spring Data JPA
docker-compose.yml MySQL + backend + frontend
```

## Run With Docker

```bash
cp .env.example .env
docker compose up -d --build
```

- Frontend: `http://localhost:3000`
- Backend API: `http://localhost:8080`
- MySQL: `localhost:3306`

Deployment details are in [docs/deploy.md](docs/deploy.md).
