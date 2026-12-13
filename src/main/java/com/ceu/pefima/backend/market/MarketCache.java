package com.ceu.pefima.backend.market;

import java.time.Duration;

/**
 * Cache settings shared by the market price services.
 */
final class MarketCache {

    /** How long a failed fetch is answered from memory before the feed is asked again. */
    static final Duration FAILURE_TTL = Duration.ofSeconds(60);

    private MarketCache() {
    }

}
