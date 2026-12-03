# Graph Report - pefima-backend  (2026-12-03)

## Corpus Check
- 99 files · ~21,358 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 13 file(s) not represented in the graph (top: .xml 3, .stackdump 3, (none) 2)

## Summary
- 706 nodes · 1848 edges · 21 communities (13 shown, 8 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 131 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `722809d8`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SnapshotCacheTest.java
- Advisor Prompt & Profile Math
- Spring Configuration & HTTP Clients
- org.junit.jupiter.api.Test
- AdvisorControllerTest.java
- Architecture Docs (CLAUDE.md)
- Advisor Service & LM Studio
- Market Price Parsing (XML/JSON)
- PefimaDataController.java
- API Error Mapping
- SqliteSourcesTest.java
- GoldValuationService
- ExchangeRateService
- ExportSnapshot
- Application Entry Point
- Advisor Unavailable Error
- MCP Config
- Maven Coordinates
- SyntheticCleanupDatabase

## God Nodes (most connected - your core abstractions)
1. `SqliteCleanupDatabase` - 31 edges
2. `PefimaDataController` - 24 edges
3. `AssetClass` - 22 edges
4. `SqliteSourcesTest` - 22 edges
5. `PefimaDataControllerTest` - 19 edges
6. `SnapshotSource` - 18 edges
7. `LmStudioClient` - 16 edges
8. `RiskScenario` - 16 edges
9. `BudgetEnvelopeSource` - 16 edges
10. `MonthlyBalanceSource` - 16 edges

## Surprising Connections (you probably didn't know these)
- `AdvisorController` --references--> `AdvisorService`  [EXTRACTED]
  src/main/java/com/ceu/pefima/backend/api/AdvisorController.java → src/main/java/com/ceu/pefima/backend/advisor/AdvisorService.java
- `AdvisorControllerTest` --references--> `AdvisorService`  [EXTRACTED]
  src/test/java/com/ceu/pefima/backend/api/AdvisorControllerTest.java → src/main/java/com/ceu/pefima/backend/advisor/AdvisorService.java
- `AiReview` --references--> `RiskScenario`  [EXTRACTED]
  src/main/java/com/ceu/pefima/backend/advisor/ProfileAnalysis.java → src/main/java/com/ceu/pefima/backend/advisor/RiskScenario.java
- `AdvisorServiceTest` --references--> `ProfileInput`  [EXTRACTED]
  src/test/java/com/ceu/pefima/backend/advisor/AdvisorServiceTest.java → src/main/java/com/ceu/pefima/backend/advisor/ProfileInput.java
- `ApiExceptionHandler` --references--> `AdvisorController`  [EXTRACTED]
  src/main/java/com/ceu/pefima/backend/api/ApiExceptionHandler.java → src/main/java/com/ceu/pefima/backend/api/AdvisorController.java

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Investment profile advisor analysis flow** — claude_advisor_controller, claude_profile_input, claude_profile_calculator, claude_risk_scenario, claude_lm_studio_client, claude_advisor_prompt [EXTRACTED 1.00]
- **Live market price flow (controller, services, PNJ/Vietcombank clients)** — claude_market_controller, claude_gold_valuation_service, claude_pnj_gold_price_client, claude_exchange_rate_service, claude_vietcombank_rate_client [EXTRACTED 1.00]
- **Features gated by local properties (no beans, 503 when disabled)** — claude_sqlite_adapter, claude_gold_valuation_service, claude_exchange_rate_service, claude_advisor_configuration, claude_pefima_local_properties [INFERRED 0.85]

## Communities (21 total, 8 thin omitted)

### Community 0 - "SnapshotCacheTest.java"
Cohesion: 0.07
Nodes (5): Key, SnapshotCache, Stamp, UnknownSnapshotException, SnapshotCacheTest

### Community 1 - "Advisor Prompt & Profile Math"
Cohesion: 0.06
Nodes (23): AdvisorPrompt, AssetClass, CRYPTO, ETF, FUND, FX, GOLD, OTHER (+15 more)

### Community 2 - "Spring Configuration & HTTP Clients"
Cohesion: 0.08
Nodes (12): AdvisorConfiguration, AdvisorProperties, OpenApiConfiguration, FxConfiguration, FxProperties, GoldProperties, MarketConfiguration, MarketHttp (+4 more)

### Community 3 - "org.junit.jupiter.api.Test"
Cohesion: 0.06
Nodes (9): WalletAccount, SqliteWalletAccountSource, AdvisorConfigurationTest, OpenApiDocsTest, FxConfigurationTest, PnjGoldPriceClientTest, VietcombankRateClientTest, PefimaBackendApplicationTests (+1 more)

### Community 4 - "AdvisorControllerTest.java"
Cohesion: 0.09
Nodes (5): AdvisorControllerTest, AdvisorControllerWithoutAdvisorTest, MarketControllerWithoutGoldTest, PefimaDataControllerWithoutSourceTest, MarketConfigurationTest

### Community 6 - "Architecture Docs (CLAUDE.md)"
Cohesion: 0.06
Nodes (36): AdvisorConfiguration (pefima.advisor.* settings), AdvisorController (POST /api/advisor/analysis), AdvisorPrompt (figures in millions, direction spelled out), ApiExceptionHandler (ProblemDetail mapping 404/500/502/503), Future CSV-archive adapter, Source-agnostic read-only ports (SnapshotSource, BudgetEnvelopeSource, WalletAccountSource, TransactionSource, MonthlyBalanceSource, ReviewIssueSource), ExchangeRateService (cache >= 5 minutes), google/gemma-4-e4b local model via LM Studio (+28 more)

### Community 7 - "Advisor Service & LM Studio"
Cohesion: 0.15
Nodes (6): AdvisorService, LmStudioClient, AiReview, AdvisorServiceTest, FakeClient, LmStudioClientTest

### Community 9 - "PefimaDataController.java"
Cohesion: 0.11
Nodes (10): BudgetEnvelopeSource, MonthlyBalance, MonthlyBalanceSource, ReviewIssueSource, SnapshotSource, SqliteCacheWarmer, SqliteMonthlyBalanceSource, TransactionSource (+2 more)

### Community 10 - "API Error Mapping"
Cohesion: 0.24
Nodes (3): InvalidProfileException, ApiExceptionHandler, SourceNotConfiguredException

### Community 11 - "SqliteSourcesTest.java"
Cohesion: 0.06
Nodes (11): ReviewIssue, SourceContract, Transaction, TransactionKind, BUDGET_TRANSFER, CORRECTION, EXPENSE, INCOME (+3 more)

### Community 14 - "GoldValuationService"
Cohesion: 0.07
Nodes (12): AdvisorController, MarketController, PefimaDataController, GoldPriceClient, GoldQuote, GoldValuation, GoldValuationService, MarketPriceUnavailableException (+4 more)

### Community 15 - "ExchangeRateService"
Cohesion: 0.12
Nodes (9): ExchangeRate, ExchangeRateClient, ExchangeRates, ExchangeRateService, FxQuote, Row, CountingClient, ExchangeRateServiceTest (+1 more)

### Community 18 - "ExportSnapshot"
Cohesion: 0.10
Nodes (8): BudgetEnvelope, ExportSnapshot, Provenance, PefimaSourceException, SqliteBudgetEnvelopeSource, SqliteRows, SqliteSnapshotSource, SqliteTransactionSource

## Knowledge Gaps
- **29 isolated node(s):** `com.ceu.pefima:backend`, `SAFE`, `GOLD`, `FX`, `FUND` (+24 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 148 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **8 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SqliteCleanupDatabase` connect `Spring Configuration & HTTP Clients` to `SnapshotCacheTest.java`, `org.junit.jupiter.api.Test`, `PefimaDataController.java`, `ExportSnapshot`, `SyntheticCleanupDatabase`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **What connects `com.ceu.pefima:backend`, `SAFE`, `GOLD` to the rest of the system?**
  _29 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `SnapshotCacheTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06736353077816493 - nodes in this community are weakly interconnected._
- **Why does `AssetClass` connect `Advisor Prompt & Profile Math` to `AdvisorControllerTest.java`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **Should `Advisor Prompt & Profile Math` be split into smaller, more focused modules?**
  _Cohesion score 0.060655737704918035 - nodes in this community are weakly interconnected._
- **Why does `GoldValuationServiceTest` connect `GoldValuationService` to `AdvisorControllerTest.java`, `ExchangeRateService`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._
- **Should `Spring Configuration & HTTP Clients` be split into smaller, more focused modules?**
  _Cohesion score 0.08345428156748912 - nodes in this community are weakly interconnected._