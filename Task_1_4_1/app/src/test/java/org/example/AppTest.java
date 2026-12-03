package org.example;

import org.junit.jupiter.api.Test;

/** Smoke tests for {@link App}. */
class AppTest {
    /** Verifies that the demo entry point runs without throwing exceptions. */
    @Test
    void testMainRuns() {
        App.main(new String[0]);
    }
}
