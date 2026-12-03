package com.ceu.pefima.backend.source.sqlite;

import java.nio.file.Path;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ceu.pefima.backend.source.BudgetEnvelopeSource;
import com.ceu.pefima.backend.source.MonthlyBalanceSource;
import com.ceu.pefima.backend.source.ReviewIssueSource;
import com.ceu.pefima.backend.source.SnapshotSource;
import com.ceu.pefima.backend.source.TransactionSource;
import com.ceu.pefima.backend.source.WalletAccountSource;

/**
 * Registers the SQLite-backed source ports. The SQLite connection stays private
 * to these adapters instead of being exposed as a {@code DataSource} bean, so it
 * can never become the application's primary database.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "pefima.source.sqlite", name = "path")
@EnableConfigurationProperties(SqliteSourceProperties.class)
public class SqliteSourceConfiguration {

    @Bean
    SqliteCleanupDatabase pefimaSqliteCleanupDatabase(SqliteSourceProperties properties) {
        return new SqliteCleanupDatabase(Path.of(properties.path()));
    }

    @Bean
    SnapshotSource snapshotSource(SqliteCleanupDatabase database) {
        return new SqliteSnapshotSource(database);
    }

    @Bean
    BudgetEnvelopeSource budgetEnvelopeSource(SqliteCleanupDatabase database) {
        return new SqliteBudgetEnvelopeSource(database);
    }

    @Bean
    WalletAccountSource walletAccountSource(SqliteCleanupDatabase database) {
        return new SqliteWalletAccountSource(database);
    }

    @Bean
    TransactionSource transactionSource(SqliteCleanupDatabase database) {
        return new SqliteTransactionSource(database);
    }

    @Bean
    MonthlyBalanceSource monthlyBalanceSource(SqliteCleanupDatabase database) {
        return new SqliteMonthlyBalanceSource(database);
    }

    @Bean
    ReviewIssueSource reviewIssueSource(SqliteCleanupDatabase database) {
        return new SqliteReviewIssueSource(database);
    }

    @Bean
    @ConditionalOnBooleanProperty(name = "pefima.source.sqlite.warm-up", matchIfMissing = true)
    SqliteCacheWarmer pefimaSqliteCacheWarmer(SnapshotSource snapshots, TransactionSource transactions,
            WalletAccountSource wallets, BudgetEnvelopeSource budgets, MonthlyBalanceSource monthlyBalances,
            ReviewIssueSource reviewIssues) {
        return new SqliteCacheWarmer(snapshots, transactions, wallets, budgets, monthlyBalances, reviewIssues);
    }

}
