package com.ceu.pefima.backend.api;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Set;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import org.jspecify.annotations.Nullable;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Keeps the API local. Binding to 127.0.0.1 is not enough on its own: through DNS
 * rebinding a website the user visits can reach the loopback port under its own
 * host name and read the answers. So every request must name a loopback host, and
 * a browser request must come from a loopback origin.
 * <p>
 * It also caps request bodies and adds two response headers that stop content
 * sniffing and framing (Swagger UI). Answers carry no request values.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class LocalOnlyFilter extends OncePerRequestFilter {

    /** Larger than any profile the frontend posts, small enough that bodies stay cheap. */
    static final int MAX_BODY_BYTES = 64 * 1024;

    private static final Set<String> LOOPBACK_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]", "::1");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        if (!isLoopbackHost(request.getServerName())) {
            reject(response, 421, "Host not allowed",
                    "This API answers only requests addressed to localhost");
            return;
        }
        String origin = request.getHeader("Origin");
        if (origin != null && !isLoopbackOrigin(origin)) {
            reject(response, 403, "Origin not allowed",
                    "This API answers only pages served from this machine");
            return;
        }
        if (request.getContentLengthLong() > MAX_BODY_BYTES) {
            reject(response, 413, "Request body too large",
                    "Request bodies are limited to " + MAX_BODY_BYTES + " bytes");
            return;
        }
        chain.doFilter(new CappedBodyRequest(request), response);
    }

    static boolean isLoopbackHost(@Nullable String host) {
        return host != null && LOOPBACK_HOSTS.contains(host.toLowerCase(Locale.ROOT));
    }

    static boolean isLoopbackOrigin(String origin) {
        try {
            URI uri = new URI(origin);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) && uri.getRawUserInfo() == null
                    && isLoopbackHost(uri.getHost());
        }
        catch (URISyntaxException ex) {
            return false;
        }
    }

    private static void reject(HttpServletResponse response, int status, String title, String detail)
            throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter()
            .write("{\"type\":\"about:blank\",\"title\":\"" + title + "\",\"status\":" + status
                    + ",\"detail\":\"" + detail + "\"}");
    }

    /** Stops reading a body without Content-Length (chunked) past the cap. */
    private static final class CappedBodyRequest extends HttpServletRequestWrapper {

        private @Nullable ServletInputStream stream;

        CappedBodyRequest(HttpServletRequest request) {
            super(request);
        }

        @Override
        public ServletInputStream getInputStream() throws IOException {
            if (this.stream == null) {
                this.stream = new CappedInputStream(super.getInputStream());
            }
            return this.stream;
        }

    }

    private static final class CappedInputStream extends ServletInputStream {

        private final ServletInputStream delegate;

        private long read;

        CappedInputStream(ServletInputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public int read() throws IOException {
            int b = this.delegate.read();
            if (b >= 0) {
                count(1);
            }
            return b;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            int n = this.delegate.read(buffer, offset, length);
            if (n > 0) {
                count(n);
            }
            return n;
        }

        private void count(int n) throws IOException {
            this.read += n;
            if (this.read > MAX_BODY_BYTES) {
                throw new IOException("Request body exceeds " + MAX_BODY_BYTES + " bytes");
            }
        }

        @Override
        public boolean isFinished() {
            return this.delegate.isFinished();
        }

        @Override
        public boolean isReady() {
            return this.delegate.isReady();
        }

        @Override
        public void setReadListener(ReadListener listener) {
            this.delegate.setReadListener(listener);
        }

    }

}
