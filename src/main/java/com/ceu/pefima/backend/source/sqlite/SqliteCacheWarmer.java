package com.ceu.pefima.backend.source.sqlite;

import java.util.Comparator;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import com.ceu.pefima.backend.source.BudgetEnvelopeSource;
import com.ceu.pefima.backend.source.MonthlyBalanceSource;
import com.ceu.pefima.backend.source.ReviewIssueSource;
import com.ceu.pefima.backend.source.SnapshotSource;
import com.ceu.pefima.backend.source.TransactionSource;
import com.ceu.pefima.backend.source.WalletAccountSource;
import com.ceu.pefima.backend.source.model.ExportSnapshot;

/**
 * Fills the {@link SnapshotCache} in the background once the application is
 * ready, newest snapshot first, so the first page loads don't pay for the slow
 * views. Requests made meanwhile share the loads already running. Logs no
 * snapshot IDs or data.
 */
final class SqliteCacheWarmer {

    private static final Log logger = LogFactory.getLog(SqliteCacheWarmer.class);

    private final SnapshotSource snapshots;

    private final TransactionSource transactions;

    private final WalletAccountSource wallets;

    private final BudgetEnvelopeSource budgets;

    private final MonthlyBalanceSource monthlyBalances;

    private final ReviewIssueSource reviewIssues;

    SqliteCacheWarmer(SnapshotSource snapshots, TransactionSource transactions, WalletAccountSource wallets,
            BudgetEnvelopeSource budgets, MonthlyBalanceSource monthlyBalances, ReviewIssueSource reviewIssues) {
        this.snapshots = snapshots;
        this.transactions = transactions;
        this.wallets = wallets;
        this.budgets = budgets;
        this.monthlyBalances = monthlyBalances;
        this.reviewIssues = reviewIssues;
    }

    @EventListener(ApplicationReadyEvent.class)
    void startWarmUp() {
        Thread.ofVirtual().name("pefima-cache-warm-up").start(this::warmUp);
    }

    /** Loads every snapshot into the cache; returns how many were loaded. */
    int warmUp() {
        long start = System.nanoTime();
        int warmed = 0;
        try {
            List<ExportSnapshot> ordered = this.snapshots.listSnapshots()
                .stream()
                .sorted(Comparator.comparing(ExportSnapshot::exportDate).reversed())
                .toList();
            for (ExportSnapshot snapshot : ordered) {
                String id = snapshot.snapshotId();
                this.transactions.findBySnapshot(id);
                this.wallets.findBySnapshot(id);
                this.budgets.findBySnapshot(id);
                this.monthlyBalances.findBySnapshot(id);
                this.reviewIssues.findBySnapshot(id);
                warmed++;
            }
            logger.info("PeFiMa snapshot cache warmed: " + warmed + " snapshots in "
                    + (System.nanoTime() - start) / 1_000_000 + " ms");
        }
        catch (RuntimeException ex) {
            // Requests still load on demand; the exception type alone says what failed.
            logger.warn("PeFiMa snapshot cache warm-up stopped after " + warmed + " snapshots: "
                    + ex.getClass().getSimpleName());
        }
        return warmed;
    }

}
