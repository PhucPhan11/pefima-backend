package com.ceu.pefima.backend.api;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.ceu.pefima.backend.advisor.AdvisorService;

import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest({ PefimaDataController.class, AdvisorController.class })
class LocalOnlyFilterTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private AdvisorService advisor;

    @Test
    void passesRequestsAddressedToLocalhostAndAddsSafetyHeaders() {
        // No source is configured, so a request that gets through answers 503.
        assertThat(this.mvc.get().uri("/api/snapshots").header("Host", "localhost:8080"))
            .hasStatus(HttpStatus.SERVICE_UNAVAILABLE)
            .hasHeader("X-Content-Type-Options", "nosniff")
            .hasHeader("X-Frame-Options", "DENY");
        assertThat(this.mvc.get().uri("/api/snapshots").header("Host", "127.0.0.1:8080"))
            .hasStatus(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(this.mvc.get().uri("/api/snapshots").header("Host", "[::1]:8080"))
            .hasStatus(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void refusesAForeignHostAsInDnsRebinding() {
        assertThat(this.mvc.get().uri("/api/snapshots").header("Host", "attacker.example:8080")).hasStatus(421)
            .bodyJson()
            .extractingPath("$.title")
            .isEqualTo("Host not allowed");
        assertThat(this.mvc.get().uri("/swagger-ui.html").header("Host", "attacker.example")).hasStatus(421);
    }

    @Test
    void refusesAForeignOrigin() {
        assertThat(this.mvc.get().uri("/api/snapshots").header("Origin", "http://attacker.example"))
            .hasStatus(HttpStatus.FORBIDDEN);
        assertThat(this.mvc.get().uri("/api/snapshots").header("Origin", "null")).hasStatus(HttpStatus.FORBIDDEN);
        assertThat(this.mvc.get().uri("/api/snapshots").header("Origin", "http://localhost:3000"))
            .hasStatus(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void refusesAnOversizedBody() {
        String body = "{\"holdings\":[],\"pad\":\"" + "x".repeat(LocalOnlyFilter.MAX_BODY_BYTES) + "\"}";
        assertThat(this.mvc.post().uri("/api/advisor/analysis").contentType(MediaType.APPLICATION_JSON).content(body))
            .hasStatus(HttpStatus.CONTENT_TOO_LARGE);
    }

    @Test
    void recognisesLoopbackOriginsOnly() {
        assertThat(LocalOnlyFilter.isLoopbackOrigin("http://localhost:3000")).isTrue();
        assertThat(LocalOnlyFilter.isLoopbackOrigin("https://127.0.0.1")).isTrue();
        assertThat(LocalOnlyFilter.isLoopbackOrigin("http://[::1]:5173")).isTrue();
        assertThat(LocalOnlyFilter.isLoopbackOrigin("http://localhost.attacker.example")).isFalse();
        assertThat(LocalOnlyFilter.isLoopbackOrigin("http://127.0.0.1.attacker.example")).isFalse();
        assertThat(LocalOnlyFilter.isLoopbackOrigin("file://localhost")).isFalse();
        assertThat(LocalOnlyFilter.isLoopbackOrigin("not a uri")).isFalse();
    }

}
