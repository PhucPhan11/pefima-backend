package com.ceu.pefima.backend.market;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * The HTTP client shared by the market price feeds. It follows no redirects, gives
 * each request one overall timeout (a feed that trickles bytes cannot hold a request
 * open), and reads at most {@link #MAX_BODY_BYTES} of a response.
 */
final class MarketHttp {

    /** Both feeds answer with a few kilobytes. */
    static final int MAX_BODY_BYTES = 1024 * 1024;

    private MarketHttp() {
    }

    static RestClient restClient(Duration timeout) {
        HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(timeout)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(timeout);
        return RestClient.builder()
            .requestFactory(requestFactory)
            .defaultHeader("User-Agent", "Mozilla/5.0 (compatible; pefima-backend)")
            .build();
    }

    /**
     * GETs {@code uri} and returns the body. A non-2xx status, a body over the cap
     * or an I/O failure throws a {@link RestClientException}.
     */
    static byte[] get(RestClient restClient, URI uri) {
        return restClient.get().uri(uri).exchange((request, response) -> {
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IOException("Unexpected status " + response.getStatusCode().value());
            }
            try (InputStream body = response.getBody()) {
                byte[] bytes = body.readNBytes(MAX_BODY_BYTES + 1);
                if (bytes.length > MAX_BODY_BYTES) {
                    throw new IOException("Response body exceeds " + MAX_BODY_BYTES + " bytes");
                }
                return bytes;
            }
        });
    }

}
