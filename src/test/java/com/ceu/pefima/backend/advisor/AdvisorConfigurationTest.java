package com.ceu.pefima.backend.advisor;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class AdvisorConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
        .withUserConfiguration(AdvisorConfiguration.class);

    @Test
    void registersNothingUnlessEnabled() {
        this.contextRunner.run((context) -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(AdvisorService.class);
        });
    }

    @Test
    void registersTheAdvisorWithLmStudioDefaults() {
        this.contextRunner.withPropertyValues("pefima.advisor.enabled=true").run((context) -> {
            assertThat(context).hasSingleBean(AdvisorService.class);
            AdvisorProperties properties = context.getBean(AdvisorProperties.class);
            assertThat(properties.baseUrl()).isEqualTo(URI.create("http://127.0.0.1:1234"));
            assertThat(properties.model()).isEqualTo("google/gemma-4-e4b");
            assertThat(properties.timeout()).isEqualTo(Duration.ofSeconds(285));
            assertThat(properties.maxTokens()).isEqualTo(600);
            assertThat(context.getBean(AdvisorService.class).model()).isEqualTo("google/gemma-4-e4b");
        });
    }

    @Test
    void acceptsLocalhost() {
        this.contextRunner
            .withPropertyValues("pefima.advisor.enabled=true", "pefima.advisor.base-url=http://localhost:1234")
            .run((context) -> assertThat(context).hasNotFailed());
    }

    @Test
    void refusesAnLlmOffThisMachine() {
        this.contextRunner
            .withPropertyValues("pefima.advisor.enabled=true", "pefima.advisor.base-url=http://192.0.2.10:1234")
            .run((context) -> {
                assertThat(context).hasFailed();
                assertThat(context.getStartupFailure()).rootCause()
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("stay local");
            });
    }

    @Test
    void acceptsLoopbackLiteralsOnly() {
        for (String url : List.of("http://127.0.0.1:1234", "http://localhost:1234", "http://[::1]:1234",
                "http://127.0.0.2:1234")) {
            AdvisorConfiguration.requireLoopback(URI.create(url));
        }
        for (String url : List.of("http://localhost.attacker.example:1234", "http://attacker.example:1234",
                "http://127.0.0.1@attacker.example:1234", "http://user@127.0.0.1:1234", "http://0.0.0.0:1234",
                "http://[::]:1234", "http://2130706433:1234")) {
            assertThatIllegalStateException().as(url)
                .isThrownBy(() -> AdvisorConfiguration.requireLoopback(URI.create(url)));
        }
    }

}
