# Graph Report - pefima-backend  (2026-12-13)

## Corpus Check
- 103 files · ~25,237 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 10 file(s) not represented in the graph (top: .xml 3, (none) 2, .properties 2)

## Summary
- 776 nodes · 2034 edges · 28 communities (15 shown, 13 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 122 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f7c5bf43`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SnapshotCacheTest.java
- AssetClass
- Spring Configuration & HTTP Clients
- org.junit.jupiter.api.Test
- bigdecimal
- LocalOnlyFilter.java
- Architecture Docs (CLAUDE.md)
- LmStudioClient
- Market Price Parsing (XML/JSON)
- SqliteSourcesTest.java
- API Error Mapping
- SqliteSourcesTest
- ProfileCalculator.java
- PefimaDataController
- ExchangeRateService
- AdvisorControllerTest.java
- PeFiMa data: database read performance proposal
- PefimaSourceException
- Application Entry Point
- Advisor Unavailable Error
- MCP Config
- Maven Coordinates
- SyntheticCleanupDatabase
- AiReview
- LmStudioClientTest
- AdvisorPrompt

## God Nodes (most connected - your core abstractions)
1. `SqliteCleanupDatabase` - 31 edges
2. `PefimaDataController` - 25 edges
3. `AssetClass` - 22 edges
4. `SqliteSourcesTest` - 22 edges
5. `PefimaDataControllerTest` - 19 edges
6. `SnapshotSource` - 18 edges
7. `LmStudioClient` - 17 edges
8. `RiskScenario` - 16 edges
9. `BudgetEnvelopeSource` - 16 edges
10. `MonthlyBalanceSource` - 16 edges

## Surprising Connections (you probably didn't know these)
- `AdvisorConfiguration` --references--> `AdvisorProperties`  [EXTRACTED]
  src/main/java/com/ceu/pefima/backend/advisor/AdvisorConfiguration.java → src/main/java/com/ceu/pefima/backend/advisor/AdvisorProperties.java
- `AdvisorController` --references--> `AdvisorService`  [EXTRACTED]
  src/main/java/com/ceu/pefima/backend/api/AdvisorController.java → src/main/java/com/ceu/pefima/backend/advisor/AdvisorService.java
- `AdvisorControllerTest` --references--> `AdvisorService`  [EXTRACTED]
  src/test/java/com/ceu/pefima/backend/api/AdvisorControllerTest.java → src/main/java/com/ceu/pefima/backend/advisor/AdvisorService.java
- `LocalOnlyFilterTest` --references--> `AdvisorService`  [EXTRACTED]
  src/test/java/com/ceu/pefima/backend/api/LocalOnlyFilterTest.java → src/main/java/com/ceu/pefima/backend/advisor/AdvisorService.java
- `AllocationLine` --references--> `AssetClass`  [EXTRACTED]
  src/main/java/com/ceu/pefima/backend/advisor/ProfileAnalysis.java → src/main/java/com/ceu/pefima/backend/advisor/AssetClass.java

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Investment profile advisor analysis flow** — claude_advisor_controller, claude_profile_input, claude_profile_calculator, claude_risk_scenario, claude_lm_studio_client, claude_advisor_prompt [EXTRACTED 1.00]
- **Live market price flow (controller, services, PNJ/Vietcombank clients)** — claude_market_controller, claude_gold_valuation_service, claude_pnj_gold_price_client, claude_exchange_rate_service, claude_vietcombank_rate_client [EXTRACTED 1.00]
- **Features gated by local properties (no beans, 503 when disabled)** — claude_sqlite_adapter, claude_gold_valuation_service, claude_exchange_rate_service, claude_advisor_configuration, claude_pefima_local_properties [INFERRED 0.85]

## Communities (28 total, 13 thin omitted)

### Community 0 - "SnapshotCacheTest.java"
Cohesion: 0.06
Nodes (5): SnapshotCache, Key, Stamp, UnknownSnapshotException, SnapshotCacheTest

### Community 1 - "AssetClass"
Cohesion: 0.10
Nodes (14): AssetClass, CRYPTO, ETF, FUND, FX, GOLD, OTHER, SAFE (+6 more)

### Community 2 - "Spring Configuration & HTTP Clients"
Cohesion: 0.09
Nodes (10): AdvisorConfiguration, OpenApiConfiguration, FxConfiguration, MarketConfiguration, SqliteBudgetEnvelopeSource, SqliteCleanupDatabase, SqliteMonthlyBalanceSource, SqliteReviewIssueSource (+2 more)

### Community 3 - "org.junit.jupiter.api.Test"
Cohesion: 0.06
Nodes (12): ProfileCalculator, ProfileInput, Holding, AdvisorConfigurationTest, ProfileCalculatorTest, LocalOnlyFilterTest, OpenApiDocsTest, FxConfigurationTest (+4 more)

### Community 4 - "bigdecimal"
Cohesion: 0.08
Nodes (7): ExchangeRate, ExchangeRates, MarketCache, AdvisorControllerTest, AdvisorControllerWithoutAdvisorTest, MarketControllerWithoutGoldTest, PefimaDataControllerWithoutSourceTest

### Community 5 - "LocalOnlyFilter.java"
Cohesion: 0.12
Nodes (3): LocalOnlyFilter, CappedBodyRequest, CappedInputStream

### Community 6 - "Architecture Docs (CLAUDE.md)"
Cohesion: 0.06
Nodes (36): AdvisorConfiguration (pefima.advisor.* settings), AdvisorController (POST /api/advisor/analysis), AdvisorPrompt (figures in millions, direction spelled out), ApiExceptionHandler (ProblemDetail mapping 404/500/502/503), Future CSV-archive adapter, Source-agnostic read-only ports (SnapshotSource, BudgetEnvelopeSource, WalletAccountSource, TransactionSource, MonthlyBalanceSource, ReviewIssueSource), ExchangeRateService (cache >= 5 minutes), google/gemma-4-e4b local model via LM Studio (+28 more)

### Community 8 - "Market Price Parsing (XML/JSON)"
Cohesion: 0.06
Nodes (7): AdvisorProperties, FxProperties, GoldProperties, MarketHttp, PnjGoldPriceClient, VietcombankRateClient, SqliteSourceProperties

### Community 9 - "SqliteSourcesTest.java"
Cohesion: 0.06
Nodes (16): BudgetEnvelopeSource, BudgetEnvelope, ExportSnapshot, MonthlyBalance, Provenance, ReviewIssue, SourceContract, Transaction (+8 more)

### Community 10 - "API Error Mapping"
Cohesion: 0.24
Nodes (3): InvalidProfileException, ApiExceptionHandler, SourceNotConfiguredException

### Community 14 - "PefimaDataController"
Cohesion: 0.21
Nodes (3): AdvisorController, MarketController, PefimaDataController

### Community 15 - "ExchangeRateService"
Cohesion: 0.06
Nodes (16): ExchangeRateClient, ExchangeRateService, FxQuote, Row, GoldPriceClient, GoldQuote, GoldValuation, GoldValuationService (+8 more)

### Community 17 - "PeFiMa data: database read performance proposal"
Cohesion: 0.20
Nodes (9): PeFiMa data: database read performance proposal, Proposal 1: per-row relation lookups in the three views, Proposal 2: covering indexes, Proposal 3: build the app-facing tables at ingest, Rollout and open questions, Root cause, Summary, Tried and not recommended (+1 more)

### Community 18 - "PefimaSourceException"
Cohesion: 0.08
Nodes (12): TransactionKind, BUDGET_TRANSFER, CORRECTION, EXPENSE, INCOME, INTERNAL_TRANSFER, SAVING_INVESTING, UNKNOWN (+4 more)

### Community 25 - "AiReview"
Cohesion: 0.38
Nodes (3): AiReview, AdvisorServiceTest, FakeClient

## Knowledge Gaps
- **29 isolated node(s):** `com.ceu.pefima:backend`, `SAFE`, `GOLD`, `FX`, `FUND` (+24 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 154 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **13 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SqliteCleanupDatabase` connect `Spring Configuration & HTTP Clients` to `SnapshotCacheTest.java`, `SyntheticCleanupDatabase`, `PefimaSourceException`, `SqliteSourcesTest`?**
  _High betweenness centrality (0.032) - this node is a cross-community bridge._
- **What connects `com.ceu.pefima:backend`, `SAFE`, `GOLD` to the rest of the system?**
  _29 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `SnapshotCacheTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.058279370952821465 - nodes in this community are weakly interconnected._
- **Why does `AssetClass` connect `AssetClass` to `AdvisorControllerTest.java`, `org.junit.jupiter.api.Test`, `ProfileCalculator.java`?**
  _High betweenness centrality (0.030) - this node is a cross-community bridge._
- **Should `AssetClass` be split into smaller, more focused modules?**
  _Cohesion score 0.09881422924901186 - nodes in this community are weakly interconnected._
- **Why does `TransactionKind` connect `PefimaSourceException` to `SqliteSourcesTest.java`?**
  _High betweenness centrality (0.024) - this node is a cross-community bridge._
- **Should `Spring Configuration & HTTP Clients` be split into smaller, more focused modules?**
  _Cohesion score 0.08888888888888889 - nodes in this community are weakly interconnected._