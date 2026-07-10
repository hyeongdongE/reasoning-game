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

If port `3306` is already used on the host, set `MYSQL_HOST_PORT` in `.env`.

Deployment details are in [docs/deploy.md](docs/deploy.md).

## Add A Case

사건 추가 기준은 [docs/investigation-case-generation.md](docs/investigation-case-generation.md)를 따른다.

요약 절차:

1. 사건 본체를 생성한다.
2. Investigation DB를 80~120개 규모로 생성한다.
3. 중복 실행이 가능한 seed를 작성한다.
4. Spring Boot 서버를 실행한다.
5. 자료 요청, 비교 요청, 판단 차단, 정답 요청 차단 질문을 테스트한다.
6. 정답 제출과 랭킹 반영을 테스트한다.

## Deploy To aiworker

GitHub Actions workflow is defined in
[.github/workflows/deploy-aiworker.yml](.github/workflows/deploy-aiworker.yml).
It runs backend/frontend checks, joins the Tailscale network, SSHes into
`aiworker`, pulls `main`, and restarts Docker Compose.

Detailed setup is in [docs/deploy-aiworker.md](docs/deploy-aiworker.md).

Required GitHub Actions secrets:

- `TS_AUTHKEY`: Tailscale auth key for GitHub Actions.
- `MINI_PC_USER`: SSH username on `aiworker`.
- `MINI_PC_PASSWORD`: SSH password for `aiworker`.
- `MINI_PC_PORT`: SSH port, usually `22`.
- `DEPLOY_PATH`: repository path on `aiworker`, for example `/opt/reasoning-game`.
- `NEXT_PUBLIC_API_BASE_URL`: browser-facing backend URL, for example `http://aiworker:8080`.

Initial setup on `aiworker`:

```bash
git clone https://github.com/<owner>/<repo>.git /opt/reasoning-game
cd /opt/reasoning-game
cp .env.example .env
docker compose up -d --build
```

For production, set these values in `aiworker`'s `.env`:

```env
SPRING_PROFILES_ACTIVE=prod
JPA_DDL_AUTO=update
FRONTEND_ORIGIN=http://aiworker:3000
NEXT_PUBLIC_API_BASE_URL=http://aiworker:8080
```

## Dev Seed

The Spring Boot `dev` profile recreates `case-001` seed data, including the
Investigation DB items and question examples for "21시 16분의 아메리카노".

```bash
cd backend
gradle bootRun --args='--spring.profiles.active=dev'
```

The seeder deletes and recreates CASE 001 related investigation rows before
inserting them, so running it repeatedly will not append duplicate
`InvestigationItem` or `InvestigationQuestionExample` records.
