# aiworker GitHub Actions 배포

이 프로젝트는 GitHub Actions에서 CI를 통과한 뒤 Tailscale로 tailnet에 접속하고,
미니PC `aiworker`에 SSH로 들어가 Docker Compose를 재배포한다.

## 배포 흐름

```text
push to main
  -> backend test
  -> frontend lint/build
  -> GitHub runner joins Tailscale
  -> SSH to aiworker
  -> git pull --ff-only origin main
  -> docker compose up -d --build
```

## GitHub Secrets

GitHub repository의 `Settings > Secrets and variables > Actions`에 아래 값을 등록한다.

| Secret | 값 |
| --- | --- |
| `TS_AUTHKEY` | GitHub Actions runner가 tailnet에 붙기 위한 Tailscale auth key |
| `MINI_PC_USER` | `aiworker` SSH 사용자명 |
| `MINI_PC_PASSWORD` | `aiworker` SSH 비밀번호 |
| `MINI_PC_PORT` | SSH 포트. 기본값은 `22` |
| `DEPLOY_PATH` | `aiworker` 안의 repo 경로. 예: `/opt/reasoning-game` |
| `NEXT_PUBLIC_API_BASE_URL` | 브라우저에서 접근할 backend URL. 예: `http://aiworker:8080` |

비밀번호는 workflow 파일이나 `.env`에 커밋하지 않는다.

## Tailscale 준비

1. `aiworker`가 Tailscale에 로그인되어 있어야 한다.
2. Tailnet에서 MagicDNS가 켜져 있으면 workflow의 SSH host `aiworker`가 동작한다.
3. MagicDNS를 쓰지 않으면 `.github/workflows/deploy-aiworker.yml`의 `host`를
   `aiworker.<tailnet>.ts.net` 또는 Tailscale IP로 바꾼다.
4. Tailscale admin console에서 auth key를 만들고 `TS_AUTHKEY` secret에 넣는다.

권장 auth key:

- Ephemeral
- Reusable
- 태그 기반 ACL을 쓰는 경우 GitHub Actions용 tag 부여

## aiworker 최초 준비

```bash
sudo apt update
sudo apt install -y git docker.io docker-compose-plugin
sudo usermod -aG docker $USER
```

다시 로그인한 뒤 repo를 배치한다.

```bash
sudo mkdir -p /opt
sudo chown -R $USER:$USER /opt
git clone https://github.com/<owner>/<repo>.git /opt/reasoning-game
cd /opt/reasoning-game
cp .env.example .env
```

private repo라면 `aiworker`에서 `git pull`이 가능하도록 deploy key 또는 GitHub PAT를 설정해야 한다.

## aiworker .env 예시

```env
MYSQL_ROOT_PASSWORD=change-this-root-password
MYSQL_DATABASE=mystery_game
MYSQL_USER=mystery_user
MYSQL_PASSWORD=change-this-mysql-password
MYSQL_HOST_PORT=3307

FRONTEND_ORIGIN=http://aiworker:3000
NEXT_PUBLIC_API_BASE_URL=http://aiworker:8080
SPRING_PROFILES_ACTIVE=prod
JPA_DDL_AUTO=update
```

초기 구동:

```bash
cd /opt/reasoning-game
docker compose up -d --build
docker compose ps
```

## 배포 실행

`main` 브랜치에 push하면 자동 배포된다. 수동 실행은 GitHub Actions의
`CI/CD Deploy To aiworker` workflow에서 `Run workflow`를 누른다.

## 운영 주의

- `SPRING_PROFILES_ACTIVE=dev`는 seed 재생성용이다. 운영에서는 `prod`를 사용한다.
- 현재 프로젝트는 Flyway/Liquibase migration이 없으므로 운영 DB 스키마 변경 시
  `JPA_DDL_AUTO=update`가 필요할 수 있다.
- 안정 운영 단계에서는 `JPA_DDL_AUTO=validate`로 바꾸고 명시적 migration을 도입한다.
