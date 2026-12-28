# Graph Report - pefima-backend  (2026-12-25)

## Corpus Check
- 103 files · ~26,100 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 815 nodes · 2095 edges · 31 communities (12 shown, 19 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 150 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- SQLite Source Configuration
- Snapshot Data REST API
- Risk Scenarios & Profile Analysis
- External HTTP Clients
- Project Docs & Design Notes
- Controller & Client Test Support
- Gold & Exchange Rate Services
- Local-Only Request Filter
- Synthetic Test Database
- Configuration & Filter Tests
- API Error Handling
- Profile Calculator Tests
- Snapshot Cache
- Cached Snapshot Reads
- SQLite Source Tests
- Controllers Without Source Tests
- SQLite Row Mapping
- Transaction Kinds
- Wallet Account Source
- Budget Envelope Source
- OpenAPI & Startup Tests
- Vietcombank Client Tests
- PNJ Client Tests
- Transaction Source
- Application Entry Point
- Advisor Unavailable Exception
- IDE MCP Config
- Maven Project

## God Nodes (most connected - your core abstractions)
1. `SqliteCleanupDatabase` - 31 edges
2. `PefimaDataController` - 25 edges
3. `SqliteSourcesTest` - 22 edges
4. `AssetClass` - 22 edges
5. `PefimaDataControllerTest` - 19 edges
6. `LmStudioClient` - 17 edges
7. `RiskScenario` - 16 edges
8. `ExchangeRateService` - 15 edges
9. `GoldValuationService` - 14 edges
10. `ProfileAnalysis` - 14 edges

## Surprising Connections (you probably didn't know these)
- `Rollout and open questions` --references--> `SqliteCacheWarmer`  [INFERRED]
  docs/proposals/pefima-data-db-performance.md → CLAUDE.md
- `Root cause` --rationale_for--> `SnapshotCache`  [INFERRED]
  docs/proposals/pefima-data-db-performance.md → CLAUDE.md
- `PeFiMa data: database read performance proposal` --references--> `notion_cleanup SQLite contract (schema.sql v1.3)`  [EXTRACTED]
  docs/proposals/pefima-data-db-performance.md → CLAUDE.md
- `Proposal 3: build the app-facing tables at ingest` --references--> `notion_cleanup SQLite contract (schema.sql v1.3)`  [EXTRACTED]
  docs/proposals/pefima-data-db-performance.md → CLAUDE.md
- `Proposal 3: build the app-facing tables at ingest` --references--> `SnapshotCache`  [EXTRACTED]
  docs/proposals/pefima-data-db-performance.md → CLAUDE.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Local-only protection of finance data** — claude_loopback_only, claude_local_only_filter, claude_advisor_configuration, claude_security_hardening, readme_security_and_privacy [INFERRED 0.85]
- **Snapshot read performance options** — docs_proposals_pefima_data_db_performance_proposal_1_per_row_relation_lookups_in_the_three_views, docs_proposals_pefima_data_db_performance_proposal_2_covering_indexes, docs_proposals_pefima_data_db_performance_proposal_3_build_the_app_facing_tables_at_ingest, claude_snapshot_cache [INFERRED 0.85]
- **Advisor analysis flow** — claude_advisor_controller, claude_profile_input, claude_profile_calculator, claude_risk_scenario, claude_advisor_prompt, claude_lm_studio_client, claude_gemma_4_e4b [INFERRED 0.95]

## Communities (31 total, 19 thin omitted)

### Community 0 - "SQLite Source Configuration"
Cohesion: 0.06
Nodes (12): AdvisorConfiguration, AdvisorProperties, OpenApiConfiguration, FxConfiguration, FxProperties, GoldProperties, MarketConfiguration, SqliteCacheWarmer (+4 more)

### Community 1 - "Snapshot Data REST API"
Cohesion: 0.07
Nodes (18): PefimaDataController, BudgetEnvelopeSource, BudgetEnvelope, ExportSnapshot, MonthlyBalance, Provenance, ReviewIssue, SourceContract (+10 more)

### Community 2 - "Risk Scenarios & Profile Analysis"
Cohesion: 0.05
Nodes (29): AdvisorPrompt, AdvisorService, AssetClass, CRYPTO, ETF, FUND, FX, GOLD (+21 more)

### Community 3 - "External HTTP Clients"
Cohesion: 0.05
Nodes (5): LmStudioClient, MarketHttp, PnjGoldPriceClient, VietcombankRateClient, LmStudioClientTest

### Community 4 - "Project Docs & Design Notes"
Cohesion: 0.05
Nodes (67): AdvisorConfiguration, AdvisorController, AdvisorPrompt, ApiExceptionHandler, Future CSV-archive adapter, Data source ports (*Source interfaces), ExchangeRateService, google/gemma-4-e4b (+59 more)

### Community 6 - "Gold & Exchange Rate Services"
Cohesion: 0.06
Nodes (18): ExchangeRate, ExchangeRateClient, ExchangeRates, ExchangeRateService, FxQuote, Row, GoldPriceClient, GoldQuote (+10 more)

### Community 7 - "Local-Only Request Filter"
Cohesion: 0.11
Nodes (3): LocalOnlyFilter, CappedBodyRequest, CappedInputStream

### Community 9 - "Configuration & Filter Tests"
Cohesion: 0.15
Nodes (4): AdvisorConfigurationTest, LocalOnlyFilterTest, FxConfigurationTest, MarketConfigurationTest

### Community 10 - "API Error Handling"
Cohesion: 0.23
Nodes (3): InvalidProfileException, ApiExceptionHandler, SourceNotConfiguredException

### Community 13 - "Snapshot Cache"
Cohesion: 0.21
Nodes (4): SnapshotCache, Key, Stamp, SnapshotCacheTest

### Community 16 - "Controllers Without Source Tests"
Cohesion: 0.28
Nodes (3): AdvisorControllerWithoutAdvisorTest, MarketControllerWithoutGoldTest, PefimaDataControllerWithoutSourceTest

### Community 18 - "Transaction Kinds"
Cohesion: 0.18
Nodes (8): TransactionKind, BUDGET_TRANSFER, CORRECTION, EXPENSE, INCOME, INTERNAL_TRANSFER, SAVING_INVESTING, UNKNOWN

## Knowledge Gaps
- **24 isolated node(s):** `CRYPTO`, `ETF`, `FUND`, `FX`, `GOLD` (+19 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 138 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **19 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SqliteCleanupDatabase` connect `SQLite Source Configuration` to `Snapshot Data REST API`, `Synthetic Test Database`, `Snapshot Cache`, `Cached Snapshot Reads`, `SQLite Source Tests`, `Wallet Account Source`, `Budget Envelope Source`, `Transaction Source`?**
  _High betweenness centrality (0.038) - this node is a cross-community bridge._
- **What connects `CRYPTO`, `ETF`, `FUND` to the rest of the system?**
  _24 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `SQLite Source Configuration` be split into smaller, more focused modules?**
  _Cohesion score 0.05518207282913165 - nodes in this community are weakly interconnected._
- **Why does `AssetClass` connect `Risk Scenarios & Profile Analysis` to `Profile Calculator Tests`, `Controller & Client Test Support`?**
  _High betweenness centrality (0.028) - this node is a cross-community bridge._
- **Should `Snapshot Data REST API` be split into smaller, more focused modules?**
  _Cohesion score 0.07245386192754613 - nodes in this community are weakly interconnected._
- **Why does `TransactionKind` connect `Transaction Kinds` to `Snapshot Data REST API`, `Transaction Source`?**
  _High betweenness centrality (0.021) - this node is a cross-community bridge._
- **Should `Risk Scenarios & Profile Analysis` be split into smaller, more focused modules?**
  _Cohesion score 0.05052631578947368 - nodes in this community are weakly interconnected._