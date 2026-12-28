package com.ceu.pefima.backend;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Throwaway: proves that a failing test fails the CI build. Never merge. */
class DeliberateFailureTest {

    @Test
    void failsOnPurpose() {
        assertThat("CI").isEqualTo("red");
    }
}
