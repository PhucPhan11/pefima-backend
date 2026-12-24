package com.ceu.pefima.backend.source.sqlite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;

import com.ceu.pefima.backend.source.PefimaSourceException;

/**
 * In-memory cache of per-snapshot reads. The contract views aggregate the whole
 * {@code relations} table on every query, so one read can take seconds, while a
 * snapshot never changes in the read-only database. The cache is dropped as soon
 * as the database file's modification time or size changes (a re-ingest).
 * <p>
 * Concurrent reads of the same entry share one load. A failed load is not kept,
 * and its exception reaches the caller unchanged. Entries are never evicted: the
 * lists are small and grow only with new snapshots.
 */
final class SnapshotCache {

    private static final Log logger = LogFactory.getLog(SnapshotCache.class);

    private final Path file;

    private final ConcurrentMap<Key, CompletableFuture<List<?>>> entries = new ConcurrentHashMap<>();

    private @Nullable Stamp stamp;

    SnapshotCache(Path file) {
        this.file = file;
    }

    @SuppressWarnings("unchecked")
    <T> List<T> get(String view, String snapshotId, Supplier<? extends List<T>> loader) {
        dropIfFileChanged();
        Key key = new Key(view, snapshotId);
        CompletableFuture<List<?>> created = new CompletableFuture<>();
        CompletableFuture<List<?>> existing = this.entries.putIfAbsent(key, created);
        if (existing == null) {
            try {
                created.complete(List.copyOf(loader.get()));
            }
            catch (RuntimeException | Error ex) {
                this.entries.remove(key, created);
                created.completeExceptionally(ex);
                throw ex;
            }
            return (List<T>) created.join();
        }
        try {
            return (List<T>) existing.join();
        }
        catch (CompletionException ex) {
            if (ex.getCause() instanceof RuntimeException cause) {
                throw cause;
            }
            throw ex;
        }
    }

    private synchronized void dropIfFileChanged() {
        Stamp current = currentStamp();
        if (!current.equals(this.stamp)) {
            this.entries.clear();
            this.stamp = current;
        }
    }

    private Stamp currentStamp() {
        try {
            return new Stamp(Files.getLastModifiedTime(this.file).toMillis(), Files.size(this.file));
        }
        catch (IOException ex) {
            // The message reaches API clients, so the local path goes to the debug log only.
            logger.debug("PeFiMa SQLite database not readable: " + this.file, ex);
            throw new PefimaSourceException("PeFiMa SQLite database not readable", ex);
        }
    }

    private record Key(String view, String snapshotId) {

        Key {
            Objects.requireNonNull(view);
            Objects.requireNonNull(snapshotId);
        }

    }

    private record Stamp(long modifiedMillis, long size) {
    }

}
