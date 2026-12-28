# pefima-backend

The backend of **PeFiMa**, a personal-finance manager. It is a read-only REST API over the SQLite database that the sibling repository `pefima-data` builds from Notion exports. The web app in `pefima-frontend` uses it.

It is built for one person on one machine: it listens only on `127.0.0.1` and never writes to the finance data.

## Features

- **Finance data by snapshot:** budgets, wallets, transactions, monthly balances and review issues. Each Notion export is a snapshot, and you always choose which one to read.
- **Market prices (optional):** today's gold price from PNJ and exchange rates from Vietcombank.
- **Investment profile advisor (optional):** compares a profile with four fixed risk scenarios. A local LLM in [LM Studio](https://lmstudio.ai) can add a written review. This is not investment advice.
- **API documentation:** Swagger UI and an OpenAPI description.

## Requirements

- **JDK 27** to compile, test and run the app. The build looks for it in `JAVA*_HOME` variables (such as `JAVA27_HOME`), `~/.jdks`, `C:\Program Files\Eclipse Adoptium` and `C:\Program Files\Java`.
- `JAVA_HOME` can point to an older JDK, such as 21, because only Maven itself runs on it.
- Maven doesn't need to be installed. The wrapper (`mvnw`) downloads it.
- For real data: a database built by `pefima-data`, with schema version 1.3.

The app uses Spring Boot 4.2.

## Quick start

Run these in PowerShell from the repository root.

```powershell
# Build and run all tests
.\mvnw.cmd clean verify

# Start without data (the data endpoints answer 503)
.\mvnw.cmd spring-boot:run

# Start with the SQLite database
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--pefima.source.sqlite.path=../pefima-data/exports/clean/notion-clean.sqlite3"
```

Then open <http://localhost:8080/swagger-ui.html>.

To run the packaged jar, use the `java` of a JDK 27:

```powershell
& "<path to JDK 27>\bin\java.exe" -jar target\backend-0.0.1-SNAPSHOT.jar --pefima.source.sqlite.path=../pefima-data/exports/clean/notion-clean.sqlite3
```

In IntelliJ, the shared run configurations `Pefima Backend`, `Pefima Frontend` and `Pefima All` do the same.

## Configuration

Every feature is off until you configure it. Put personal settings in `pefima-local.properties` in the repository root. Git ignores that file, and the app loads it when started from there.

| Setting | Default | Purpose |
|---|---|---|
| `pefima.source.sqlite.path` | not set | Path to the SQLite database. Turns on the data endpoints. |
| `pefima.source.sqlite.warm-up` | `true` | Load all snapshots into memory in the background at startup |
| `pefima.gold.enabled` | `false` | Turn on the gold price |
| `pefima.gold.product-code` | `N24K` | Product to read from PNJ's price list |
| `pefima.gold.quantity-chi` | not set | Gold held, in chỉ. Only adds a market value to the answer. |
| `pefima.gold.cache-ttl` | `15m` | How long a price is reused |
| `pefima.fx.currencies` | not set | Currency codes, such as `USD,EUR`. Turns on exchange rates. |
| `pefima.fx.cache-ttl` | `15m` | How long rates are reused (at least 5 minutes) |
| `pefima.advisor.enabled` | `false` | Turn on the advisor |
| `pefima.advisor.base-url` | `http://127.0.0.1:1234` | LM Studio address. It must be on this machine. |
| `pefima.advisor.model` | `google/gemma-4-e4b` | Model to ask |
| `pefima.advisor.timeout` | `285s` | Time limit for one review |

## API

| Method and path | Returns |
|---|---|
| `GET /api/source/contract` | Schema version of the connected database |
| `GET /api/snapshots` | All snapshots |
| `GET /api/snapshots/{snapshotId}` | One snapshot |
| `GET /api/snapshots/{snapshotId}/budgets` | Budgets |
| `GET /api/snapshots/{snapshotId}/wallets` | Wallets |
| `GET /api/snapshots/{snapshotId}/transactions` | Transactions |
| `GET /api/snapshots/{snapshotId}/monthly-balances` | Monthly income, expenses and net |
| `GET /api/snapshots/{snapshotId}/review-issues` | Data problems to check by hand, without the amounts |
| `GET /api/market/gold` | Gold price per chỉ |
| `GET /api/market/fx-rates` | Exchange rates for the configured currencies |
| `POST /api/advisor/analysis?ai=true\|false` | Comparison with the risk scenarios. `ai=true` adds the LLM review. |

The OpenAPI JSON is at `/v3/api-docs`. Errors are returned as problem details (`application/problem+json`):

| Status | Meaning |
|---|---|
| 400 | The advisor profile is invalid |
| 403, 413, 421 | The request came from another website, was too large, or used a host name other than this machine |
| 404 | Unknown snapshot |
| 500 | The database could not be read |
| 502 | PNJ or Vietcombank could not be reached |
| 503 | The feature is not configured |

## Tests

```powershell
.\mvnw.cmd test -Dtest=SqliteSourcesTest   # one test class
.\mvnw.cmd clean verify                    # everything, with a coverage report
```

The coverage report is written to `target\site\jacoco\index.html`. Tests use only made-up data and never call PNJ, Vietcombank or LM Studio.

GitHub Actions runs the same build on Linux for every pull request and every push to `main` ([runs](https://github.com/PhucPhan11/pefima-backend/actions/workflows/build.yml)). Each successful run keeps its coverage report for 14 days as the `jacoco-report` artifact.

## Project layout

```text
src/main/java/com/ceu/pefima/backend/
  api/             REST controllers, error handling, local-only request filter
  source/          read-only data interfaces and their models
  source/sqlite/   implementation over the pefima-data SQLite database
  market/          gold price and exchange rates
  advisor/         risk scenarios and the LM Studio client
```

[`CLAUDE.md`](CLAUDE.md) has the detailed design notes and conventions.

## Security and privacy

- There is no login. The app is safe only because it listens on `127.0.0.1` and refuses requests that come from other sites or host names. Don't expose it to a network.
- The database is opened read-only.
- The only calls to the internet are to PNJ and Vietcombank, and only when you turn those features on. They send none of your data.
- The advisor sends profile totals only to LM Studio on this machine.
- This repository is public. Never commit real amounts, account names, Notion links or `pefima-local.properties`.
