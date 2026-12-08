# PeFiMa data: database read performance proposal

2026-12-03 · proposal for `pefima-data/notion_cleanup` (contract `schema.sql` 1.3). Also kept as a Claude doc: https://claude.ai/artifact/WNf6VJi6d7voZ46UJrrBJG

## Summary

Reading one snapshot of transactions from `notion-clean.sqlite3` takes about 2 s even with the file cached in memory, and up to 16 s right after a restart. Three of the contract views aggregate the **whole** `relations` table, every snapshot, on every query.

I propose three changes in `notion_cleanup`, in this order. Each one was measured on a copy of the real database.

| # | Change | Contract impact | Transactions, latest snapshot | Transactions, all 19 snapshots |
|---|---|---|---|---|
| 0 | Today | — | 1.9–2.6 s | 34–46 s |
| 1 | Rewrite three views: per-row relation lookups | none (same columns, same rows) | 0.26–0.39 s | 9.8 s |
| 2 | Add two covering indexes | none (+126 MB file size) | 0.18 s | 3.9 s |
| 3 | Build app-facing tables at ingest | new contract version (1.4) | 0.03 s | 0.65 s |

Start with 1, the smallest safe change: it returns the same rows faster and needs no change in the backend. Take 2 if the extra file size is acceptable. Take 3 only if the views stay slow for you, because it changes the contract.

## What was measured

The database is a 469 MB file holding 19 snapshots, schema version 1.3, opened with SQLite 3.50.4. It has no `sqlite_stat1` (never analyzed) and runs in `delete` journal mode with 4 KiB pages.

| Table | Rows |
|---|---|
| `field_observations` | 316,192 |
| `relations` | 192,792 (355 to 14,158 per snapshot) |
| `page_observations` | 43,935 |
| `computed_property_observations` | 21,034 |
| `pages` | 5,621 |

Timings for one query of the latest snapshot, warm file cache, current views:

| View | Time |
|---|---|
| `transaction_observations` | 1.9–2.6 s (9.6 s cold) |
| `budget_envelope_observations` | 0.19–0.37 s |
| `wallet_account_observations` | 0.24–0.27 s |
| `monthly_balance_observations` | 5–70 ms |

How it was measured: Python's `sqlite3` with `mode=ro` on the real file, recording only timings, row counts and whether two result sets were equal. The write tests (indexes, `ANALYZE`, a pre-built table) ran on a backup copy in a temporary folder, which was deleted afterwards. No values were read out.

## Root cause

The snapshot filter reaches `field_observations` but never reaches `relations`, so each query aggregates all 192,792 relation rows.

Each view has two parts. A `fields` CTE pivots `field_observations`, and a second CTE pivots `relations` with `GROUP BY snapshot_id, source_page_id`. The second CTE is joined with `LEFT JOIN ... ON r.snapshot_id = f.snapshot_id`.

SQLite pushes `WHERE snapshot_id = ?` into `fields`, because `snapshot_id` is one of its `GROUP BY` columns. It doesn't push a join condition into an aggregate CTE. So it materializes the relations CTE for every snapshot, then builds an automatic index to join it. The plan for `transaction_observations`:

```
CO-ROUTINE fields
  SEARCH field_observations USING INDEX idx_field_observations_snapshot (snapshot_id=?)
  USE TEMP B-TREE FOR GROUP BY
MATERIALIZE relation_values
  SCAN relations USING INDEX idx_relations_source        <- every snapshot
SEARCH r USING AUTOMATIC COVERING INDEX (snapshot_id=? AND page_id=?)
```

| View | CTE that scans all of `relations` |
|---|---|
| `transaction_observations` | `relation_values` (7 relation columns) |
| `wallet_account_observations` | `etf_companies` |
| `budget_envelope_observations` | `emergency_relations` |

`monthly_balance_observations`, `loan_observations` and `debt_observations` don't read `relations` and are already fast.

The cost grows with every weekly ingest. Each new snapshot adds relation rows that every query of every other snapshot then aggregates too.

## Proposal 1: per-row relation lookups in the three views

Replace each aggregating relations CTE with correlated subqueries, one per relation column. Each subquery looks up only the rows of one page in one snapshot through the existing `idx_relations_source (snapshot_id, source_page_id, canonical_field)`.

The result is the same because `MAX(CASE WHEN canonical_field IN (...) THEN target_page_id END)` over a group equals `MAX(target_page_id)` over that group's matching rows. Both ignore NULLs. Tested on all 19 snapshots, all three views returned byte-identical rows in the same order.

For `transaction_observations`, replace `relation_values` with this CTE:

```sql
rv AS (
    SELECT f.*,
        (SELECT MAX(r.target_page_id) FROM relations r
          WHERE r.snapshot_id = f.snapshot_id AND r.source_page_id = f.page_id
            AND r.canonical_field IN ('From', 'from_relation')
            AND r.resolution_status IN ('resolved', 'resolved_configured')) AS from_relation_id,
        -- same pattern for to_relation_id ('To', 'to_relation'),
        -- budget_relation_id ('To Budget', 'to_budget_relation', 'Type'),
        -- budget_id ('income_default_budget_allocation'),
        -- insert_budget_id ('income_insert_budget_allocation'),
        -- to_wallet_id ('To Wallet'), correction_budget_id ('📚 Budget')
    FROM fields f
)
```

Then change the final `SELECT`:

- read from `FROM rv f` instead of `FROM fields f`;
- drop the `LEFT JOIN relation_values r ...` line;
- change every `r.<column>` to `f.<column>`.

The other two views follow the same pattern with one lookup each:

```sql
-- wallet_account_observations: replaces etf_companies
(SELECT MAX(r.target_title) FROM relations r
  WHERE r.snapshot_id = f.snapshot_id AND r.source_page_id = f.page_id
    AND r.canonical_field = 'etf_company' AND r.target_title IS NOT NULL) AS etf_company

-- budget_envelope_observations: replaces emergency_relations
(SELECT MAX(r.target_page_id) FROM relations r
  WHERE r.snapshot_id = f.snapshot_id AND r.source_page_id = f.page_id
    AND r.canonical_field IN ('emergency_fund_relation', 'EmerFund')
    AND r.resolution_status IN ('resolved', 'resolved_configured')) AS emergency_relation_id
```

| View | All 19 snapshots | Latest snapshot |
|---|---|---|
| `transaction_observations` | 46.0 s → 9.8 s | 1,895 → 386 ms |
| `wallet_account_observations` | 7.6 s → 3.1 s | 270 → 113 ms |
| `budget_envelope_observations` | 4.6 s → 1.8 s | 365 → 133 ms |

The contract doesn't change: `initialize_database` already drops and recreates every view, so the next ingest applies it. Column names, types and rows stay the same, so `schema_version` can stay at 1.3.

## Proposal 2: covering indexes

Two wider indexes let both pivots read only the index, never the table. Together with proposal 1 that brings all 19 snapshots of transactions from 9.8 s to 3.9 s, and the latest snapshot to 182 ms.

```sql
CREATE INDEX IF NOT EXISTS idx_field_observations_pivot
    ON field_observations(snapshot_id, page_id, category, canonical_field,
                          resolution_status, normalized_text, raw_text,
                          normalized_decimal, normalized_date);
CREATE INDEX IF NOT EXISTS idx_relations_lookup
    ON relations(snapshot_id, source_page_id, canonical_field,
                 resolution_status, target_page_id, target_title);
```

- **The `fields` pivot.** It groups by `(snapshot_id, page_id, category)` and reads five value columns. The current `idx_field_observations_snapshot` covers neither, so SQLite sorts in a temp B-tree and goes back to the table for each row.
- **Proposal 1's lookups.** They become index-only.

| Cost | Measured |
|---|---|
| File size | 469 MB → 595 MB (+126 MB, mostly the `field_observations` index) |
| Build time on the full database | 10.6 s, once |
| Ingest | slightly slower inserts; not measured |

The existing narrower indexes become redundant prefixes. They can be dropped after the new ones prove themselves.

On its own, without proposal 1, this only helps the current views a little: 34 s → 26 s for all 19 snapshots, because they still aggregate all of `relations`.

## Proposal 3: build the app-facing tables at ingest

The database only changes at ingest, so the importer can write each app-facing result once instead of every reader recomputing it. A pre-built transactions table answers the latest snapshot in 31 ms and all 19 snapshots in 0.65 s, with rows identical to the view.

Sketch:

1. At the end of each ingest, for each app-facing view `X`: `DELETE FROM X_rows WHERE snapshot_id = ?`, then `INSERT INTO X_rows SELECT * FROM X WHERE snapshot_id = ?`, for the snapshots that ingest touched.
2. Index each table on `(snapshot_id, <the column readers sort by>)`. Example: `transaction_rows(snapshot_id, occurred_at, transaction_id)`.
3. Keep the views as the definition. The tables are a cache of them, so `X_rows` and `X` can be compared in a test.
4. Readers switch from `X` to `X_rows`.

| Cost | Measured |
|---|---|
| Building all transactions for 19 snapshots | 6.1 s with the current views (faster after proposal 1; not measured) |
| Extra file size | small next to the 126 MB of proposal 2; not measured |

This is a contract change (new tables, which readers must use), so it means `schema_version` 1.4. The backend accepts exactly one version, so it would need a matching release. A stale table after a partial ingest is the main risk; doing step 1 in the ingest's transaction covers it.

With the backend cache now in place, this matters mainly for the first read after a restart and for other readers of the database.

## Tried and not recommended

- **`ANALYZE` alone.** It took 2 s and made things slower: the current view went from 34 s to 50 s for all 19 snapshots, and the rewritten view from 255 to 1,033 ms on the latest snapshot. Run it only together with proposal 2, where the statistics then match the new indexes.
- **Filtering by snapshot in the reader's SQL.** A copy of the view with `snapshot_id = :id` inside both CTEs was 7–9× faster. But it duplicates the view's mapping in the backend, where it would drift from `schema.sql`. Proposal 1 gives most of the same gain inside the contract.
- **Indexes without proposal 1.** Only 34 s → 26 s (see proposal 2), because the full aggregation of `relations` stays.

## Rollout and open questions

Proposal 1 can ship on its own in one `pefima-data` change, with no backend release.

1. Rewrite the three views in `notion_cleanup/schema.sql` (proposal 1).
2. Add a test that builds the synthetic test database and compares each rewritten view with the old SQL, row for row.
3. Re-ingest, or rerun `initialize_database`, so the views are recreated.
4. Copy the new `schema.sql` to `pefima-backend/src/test/resources/pefima-data/schema-v1.3.sql`, so the backend's tests run against the same views.
5. Optionally add the two indexes (proposal 2) in the same change, then run `ANALYZE` once.
6. Decide on proposal 3 later, as contract 1.4.

The backend needs nothing for 1 and 2. Its in-memory snapshot cache (pefima-backend PR #4) still helps, and the faster views shorten its startup warm-up from 84 s.

Open questions:

- [ ] Is +126 MB acceptable for proposal 2's indexes?
- [ ] Do other tools besides the backend read these views? That decides how much proposal 3 is worth.
- [ ] Should a schema change that keeps the same columns still bump the version, for example to 1.3.1? The backend accepts exactly `1.3` today, so a bump also needs a backend release.
