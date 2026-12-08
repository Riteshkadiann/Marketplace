# Market Desk – COMP303 Group Project

Online marketplace: a seller adds products, a customer places an order, stock goes down.
Krisha Patel, Ritesh Kumar, Nisha Kumari, Niome Dominic.

| Part | Folder | Address |
|---|---|---|
| React website | `shop` | http://localhost |
| Thymeleaf staff website (Microservice 1) | `market` | http://localhost:8081 |
| API gateway (Microservice 2) | `gateway` | used by React (`/api/...`) |
| Eureka (shows what is running) | `directory` | http://localhost:8761 |
| MongoDB | `database` | `mongodb://localhost:27018/?directConnection=true` |

Logins: **manager** / `MarketLab21!` (can change data) and **viewer** / `BrowseLab21!` (read only).

## Install once
Docker Desktop (running), VS Code, Postman, Git. You do **not** need Eclipse, Java or Node for this way – Docker does the building.

## Run it (everything with Docker)
Open the `Marketplace` folder in VS Code, open a terminal (Ctrl + `) and run:

```
docker compose -f docker-compose.aws.yml up -d --build
docker compose -f docker-compose.aws.yml ps
```

1. The first build takes 5–10 minutes. Wait until every service says `Up`.
2. Open http://localhost:8761 – wait until **MARKET** and **GATEWAY** show **UP** (can take 1 minute).
3. Open http://localhost/api/session, log in as `manager`, you should see a token.
4. Open http://localhost (React) and http://localhost:8081 (Thymeleaf).

Stop: `docker compose -f docker-compose.aws.yml stop`
Start again: `docker compose -f docker-compose.aws.yml start`
Wipe the database and start fresh: `docker compose -f docker-compose.aws.yml down -v`

> Do not run this together with the old `compose.yaml` (it uses the same MongoDB port). Run `docker compose stop` next to `compose.yaml` first if you used it.

## First sale (React)
1. Products: Grid notebook has 3 units, Canvas tote has 10.
2. Orders → pick Alex Roy, add an address, add 2 notebooks and 1 tote → total **$29.00** → Save.
3. Products again: notebook 1 left, tote 9.

## Unit tests (no Java install needed)
In PowerShell, from the `Marketplace` folder:

```
docker run --rm -v "${PWD}/gateway:/app" -w /app maven:3.9-eclipse-temurin-21 mvn test
docker run --rm -v "${PWD}/market:/app" -w /app maven:3.9-eclipse-temurin-21 mvn test
```
Look for `BUILD SUCCESS`. The first run downloads libraries and is slow.

## API tests (Postman)
Import `testing/Marketplace.postman_collection.json`, set the collection variable `base` to `http://localhost`, right-click the collection → **Run collection**. All requests should be green.

## If something goes wrong
- Port already in use (80, 8081, 8761): close the other program using it, or stop the old copy of this project.
- MARKET not UP: wait one minute, refresh. Then `docker compose -f docker-compose.aws.yml logs --tail 40 market`.
- 401 / 403: open http://localhost/api/session first and log in as `manager`.
- Deploying to AWS: see `DEPLOY-AWS.md`.
