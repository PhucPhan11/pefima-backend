# Graph Report - pefima-backend  (2026-11-16)

## Corpus Check
- 96 files · ~20,019 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: .xml 3, (none) 2, .properties 2)

## Summary
- 652 nodes · 1687 edges · 25 communities (13 shown, 12 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 109 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `56dfde02`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PefimaDataController.java
- Advisor Prompt & Profile Math
- Spring Configuration & HTTP Clients
- org.junit.jupiter.api.Test
- autowired
- Architecture Docs (CLAUDE.md)
- Advisor Service & LM Studio
- Market Price Parsing (XML/JSON)
- SqliteCleanupDatabase
- API Error Mapping
- GoldValuationService
- ExchangeRateService
- AdvisorControllerTest.java
- MarketControllerTest.java
- TransactionKind
- Application Entry Point
- Advisor Unavailable Error
- MCP Config
- Maven Coordinates

## God Nodes (most connected - your core abstractions)
1. `SqliteCleanupDatabase` - 29 edges
2. `PefimaDataController` - 24 edges
3. `AssetClass` - 22 edges
4. `PefimaDataControllerTest` - 19 edges
5. `SqliteSourcesTest` - 19 edges
6. `LmStudioClient` - 16 edges
7. `RiskScenario` - 16 edges
8. `ExportSnapshot` - 15 edges
9. `TransactionKind` - 15 edges
10. `ProfileAnalysis` - 14 edges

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

## Communities (25 total, 12 thin omitted)

### Community 0 - "PefimaDataController.java"
Cohesion: 0.13
Nodes (7): AdvisorController, MarketController, PefimaDataController, ExportSnapshot, SourceContract, SnapshotSource, PefimaDataControllerTest

### Community 1 - "Advisor Prompt & Profile Math"
Cohesion: 0.06
Nodes (23): AdvisorPrompt, AssetClass, CRYPTO, ETF, FUND, FX, GOLD, OTHER (+15 more)

### Community 2 - "Spring Configuration & HTTP Clients"
Cohesion: 0.09
Nodes (10): AdvisorConfiguration, AdvisorProperties, OpenApiConfiguration, FxConfiguration, FxProperties, GoldProperties, MarketConfiguration, MarketHttp (+2 more)

### Community 3 - "org.junit.jupiter.api.Test"
Cohesion: 0.05
Nodes (9): BudgetEnvelope, SqliteSnapshotSource, AdvisorConfigurationTest, FxConfigurationTest, MarketConfigurationTest, VietcombankRateClientTest, SqliteSourceConfigurationTest, SqliteSourcesTest (+1 more)

### Community 6 - "Architecture Docs (CLAUDE.md)"
Cohesion: 0.06
Nodes (36): AdvisorConfiguration (pefima.advisor.* settings), AdvisorController (POST /api/advisor/analysis), AdvisorPrompt (figures in millions, direction spelled out), ApiExceptionHandler (ProblemDetail mapping 404/500/502/503), Future CSV-archive adapter, Source-agnostic read-only ports (SnapshotSource, BudgetEnvelopeSource, WalletAccountSource, TransactionSource, MonthlyBalanceSource, ReviewIssueSource), ExchangeRateService (cache >= 5 minutes), google/gemma-4-e4b local model via LM Studio (+28 more)

### Community 7 - "Advisor Service & LM Studio"
Cohesion: 0.15
Nodes (6): AdvisorService, LmStudioClient, AiReview, AdvisorServiceTest, FakeClient, LmStudioClientTest

### Community 8 - "Market Price Parsing (XML/JSON)"
Cohesion: 0.07
Nodes (3): PnjGoldPriceClient, VietcombankRateClient, PnjGoldPriceClientTest

### Community 9 - "SqliteCleanupDatabase"
Cohesion: 0.05
Nodes (16): BudgetEnvelopeSource, MonthlyBalance, ReviewIssue, WalletAccount, MonthlyBalanceSource, PefimaSourceException, ReviewIssueSource, SqliteBudgetEnvelopeSource (+8 more)

### Community 10 - "API Error Mapping"
Cohesion: 0.24
Nodes (3): InvalidProfileException, ApiExceptionHandler, SourceNotConfiguredException

### Community 14 - "GoldValuationService"
Cohesion: 0.10
Nodes (9): GoldPriceClient, GoldQuote, GoldValuation, GoldValuationService, MarketPriceUnavailableException, MarketControllerTest, CountingClient, GoldValuationServiceTest (+1 more)

### Community 15 - "ExchangeRateService"
Cohesion: 0.14
Nodes (7): ExchangeRateClient, ExchangeRateService, FxQuote, Row, CountingClient, ExchangeRateServiceTest, MutableClock

### Community 16 - "AdvisorControllerTest.java"
Cohesion: 0.19
Nodes (4): AdvisorControllerTest, AdvisorControllerWithoutAdvisorTest, MarketControllerWithoutGoldTest, PefimaDataControllerWithoutSourceTest

### Community 18 - "TransactionKind"
Cohesion: 0.11
Nodes (11): Provenance, Transaction, TransactionKind, BUDGET_TRANSFER, CORRECTION, EXPENSE, INCOME, INTERNAL_TRANSFER (+3 more)

## Knowledge Gaps
- **29 isolated node(s):** `com.ceu.pefima:backend`, `SAFE`, `GOLD`, `FX`, `FUND` (+24 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 134 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **12 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AssetClass` connect `Advisor Prompt & Profile Math` to `AdvisorControllerTest.java`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **What connects `com.ceu.pefima:backend`, `SAFE`, `GOLD` to the rest of the system?**
  _29 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `PefimaDataController.java` be split into smaller, more focused modules?**
  _Cohesion score 0.12659698025551683 - nodes in this community are weakly interconnected._
- **Why does `GoldValuationServiceTest` connect `GoldValuationService` to `PnjGoldPriceClientTest.java`, `ExchangeRateService`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **Should `Advisor Prompt & Profile Math` be split into smaller, more focused modules?**
  _Cohesion score 0.05608322026232474 - nodes in this community are weakly interconnected._
- **Why does `SqliteCleanupDatabase` connect `SqliteCleanupDatabase` to `Spring Configuration & HTTP Clients`, `org.junit.jupiter.api.Test`?**
  _High betweenness centrality (0.031) - this node is a cross-community bridge._
- **Should `Spring Configuration & HTTP Clients` be split into smaller, more focused modules?**
  _Cohesion score 0.09268707482993198 - nodes in this community are weakly interconnected._