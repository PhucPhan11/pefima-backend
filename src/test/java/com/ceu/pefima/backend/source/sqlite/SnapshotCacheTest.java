package com.ceu.pefima.backend.source.sqlite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.ceu.pefima.backend.source.PefimaSourceException;
import com.ceu.pefima.backend.source.UnknownSnapshotException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class SnapshotCacheTest {

    @TempDir
    Path tempDir;

    private Path file;

    private SnapshotCache cache;

    private final AtomicInteger loads = new AtomicInteger();

    @BeforeEach
    void createFile() throws IOException {
        this.file = Files.writeString(this.tempDir.resolve("db.sqlite3"), "synthetic");
        this.cache = new SnapshotCache(this.file);
    }

    @Test
    void loadsOncePerViewAndSnapshot() {
        assertThat(this.cache.get("view", "snapshot-a", this::load)).containsExactly("row-1");
        assertThat(this.cache.get("view", "snapshot-a", this::load)).containsExactly("row-1");
        assertThat(this.loads).hasValue(1);
        this.cache.get("view", "snapshot-b", this::load);
        this.cache.get("other-view", "snapshot-a", this::load);
        assertThat(this.loads).hasValue(3);
    }

    @Test
    void returnsUnmodifiableLists() {
        List<String> rows = this.cache.get("view", "snapshot-a", () -> new ArrayList<>(List.of("row")));
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> rows.add("more"));
    }

    @Test
    void sharesOneLoadBetweenConcurrentReads() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            List<Future<List<String>>> results = new ArrayList<>();
            results.add(executor.submit(() -> this.cache.get("view", "snapshot-a", () -> {
                started.countDown();
                await(release);
                return load();
            })));
            assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();
            for (int i = 0; i < 3; i++) {
                results.add(executor.submit(() -> this.cache.get("view", "snapshot-a", this::load)));
            }
            release.countDown();
            for (Future<List<String>> result : results) {
                assertThat(result.get(5, TimeUnit.SECONDS)).containsExactly("row-1");
            }
        }
        assertThat(this.loads).hasValue(1);
    }

    @Test
    void doesNotKeepFailedLoads() {
        UnknownSnapshotException failure = new UnknownSnapshotException("missing");
        assertThatExceptionOfType(UnknownSnapshotException.class)
            .isThrownBy(() -> this.cache.get("view", "missing", () -> {
                throw failure;
            }))
            .isSameAs(failure);
        assertThat(this.cache.get("view", "missing", this::load)).containsExactly("row-1");
    }

    @Test
    void dropsEntriesWhenTheFileChanges() throws IOException {
        this.cache.get("view", "snapshot-a", this::load);
        Files.setLastModifiedTime(this.file, FileTime.from(Instant.parse("2020-01-01T00:00:00Z")));
        assertThat(this.cache.get("view", "snapshot-a", this::load)).containsExactly("row-2");
        Files.writeString(this.file, "synthetic, re-ingested");
        assertThat(this.cache.get("view", "snapshot-a", this::load)).containsExactly("row-3");
        assertThat(this.loads).hasValue(3);
    }

    @Test
    void failsWhenTheFileIsGone() throws IOException {
        Files.delete(this.file);
        assertThatExceptionOfType(PefimaSourceException.class)
            .isThrownBy(() -> this.cache.get("view", "snapshot-a", this::load))
            .withMessageContaining("not readable")
            .satisfies((ex) -> assertThat(ex.getMessage()).doesNotContain(this.file.getFileName().toString()));
    }

    private List<String> load() {
        return List.of("row-" + this.loads.incrementAndGet());
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(5, TimeUnit.SECONDS);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

}
