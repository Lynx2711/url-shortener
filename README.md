# URL Shortener with Analytics

A production-ready URL Shortener built with Java Spring Boot, PostgreSQL, and Redis. Features include URL shortening with Base62 encoding, click analytics, user authentication (JWT), and rate limiting.

## Tech Stack
- **Backend**: Java 17, Spring Boot 3.x
- **Database**: PostgreSQL
- **Cache**: Redis
- **Frontend**: Thymeleaf, Bootstrap 5, Chart.js
- **DevOps**: Docker, Docker Compose

## Prerequisites
- Docker Desktop installed (Instructions below)

## Docker Installation Guide (Windows)
Since you are using Windows, follow these steps to install Docker:

1.  **Download Docker Desktop**:
    - Go to [Docker Desktop for Windows](https://www.docker.com/products/docker-desktop/).
    - Click "Download for Windows".

2.  **Install**:
    - Run the installer (`Docker Desktop Installer.exe`).
    - Ensure "Use WSL 2 instead of Hyper-V" is checked (recommended).
    - Follow the on-screen instructions.

3.  **Start Docker**:
    - Open "Docker Desktop" from your Start menu.
    - Wait until the whale icon in the bottom left corner turns green (or status says "Engine running").

4.  **Verify Installation**:
    - Open Command Prompt or PowerShell.
    - Run: `docker --version` (Should show Docker version).
    - Run: `docker-compose --version` (Should show Docker Compose version).

## How to Run
The entire application is containerized. You can start it with a single command.

1.  **Open Terminal** in the project root directory (where `docker-compose.yml` is).
2.  **Start Services**:
    ```bash
    docker-compose up --build
    ```
    - The `--build` flag ensures the Spring Boot app is rebuilt from source.
    - PostgreSQL will start on port `5432`.
    - Redis will start on port `6379`.
    - The App will start on port `8080`.
3.  **Access the App**:
    - Open your browser to `http://localhost:8080`.

## Architecture
- **Controllers**: Handle HTTP requests.
- **Services**: Business logic (URL shortening, caching).
- **Repositories**: Database interactions.
- **Redis**: Used for caching short code lookups and rate limiting.
- **Async**: Click analytics are processed asynchronously to avoid blocking redirects.

## Troubleshooting
- **Port Conflicts**: If port 5432 or 6379 is already in use, stop your local Postgres/Redis instances.
- **Docker Memory**: If the build is slow, increase Docker memory limit in Docker Desktop settings -> Resources.
