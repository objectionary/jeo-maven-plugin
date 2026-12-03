/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo;

import java.lang.reflect.Field;
import org.apache.maven.plugin.MojoExecutionException;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Test case for {@link DisassembleMojo}.
 *
 * @since 0.15
 */
final class DisassembleMojoTest {

    @Test
    @SuppressWarnings("PMD.AvoidAccessibilityAlteration")
    void rejectsUnknownModeBeforeAnyWork() throws Exception {
        final DisassembleMojo mojo = new DisassembleMojo();
        final Field mode = DisassembleMojo.class.getDeclaredField("mode");
        mode.setAccessible(true);
        mode.set(mojo, "Debag");
        MatcherAssert.assertThat(
            "An unknown mode must be rejected as a configuration error before disassembling",
            Assertions.assertThrows(MojoExecutionException.class, mojo::execute).getMessage(),
            Matchers.containsString("Unknown disassemble mode: Debag")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"yesterday", "2026-01-01", "2026-01-01T03:30:15"})
    @SuppressWarnings("PMD.AvoidAccessibilityAlteration")
    void rejectsInvalidTimestampBeforeAnyWork(final String value) throws Exception {
        final DisassembleMojo mojo = new DisassembleMojo();
        final Field mode = DisassembleMojo.class.getDeclaredField("mode");
        mode.setAccessible(true);
        mode.set(mojo, "debug");
        final Field stamp = DisassembleMojo.class.getDeclaredField("timestamp");
        stamp.setAccessible(true);
        stamp.set(mojo, value);
        MatcherAssert.assertThat(
            "An invalid timestamp must identify the Maven option and its value before reading classes",
            Assertions.assertThrows(MojoExecutionException.class, mojo::execute).getMessage(),
            Matchers.allOf(
                Matchers.containsString("jeo.disassemble.timestamp"), Matchers.containsString(value)
            )
        );
    }

    @Test
    void rejectsThreadsAboveLimitBeforeAnyWork() throws Exception {
        MatcherAssert.assertThat(
            "A thread count above the ForkJoinPool limit must be rejected with a message naming the parameter",
            Assertions.assertThrows(
                MojoExecutionException.class,
                () -> DisassembleMojoTest.mojoWithThreads(40_000).execute()
            ).getMessage(),
            Matchers.allOf(
                Matchers.containsString("jeo.disassemble.threads"),
                Matchers.containsString("between 0 and 32767")
            )
        );
    }

    @Test
    void rejectsMaximumIntegerThreads() throws Exception {
        MatcherAssert.assertThat(
            "The largest integer must be rejected with the same range message",
            Assertions.assertThrows(
                MojoExecutionException.class,
                () -> DisassembleMojoTest.mojoWithThreads(Integer.MAX_VALUE).execute()
            ).getMessage(),
            Matchers.containsString("between 0 and 32767")
        );
    }

    @SuppressWarnings("PMD.AvoidAccessibilityAlteration")
    private static DisassembleMojo mojoWithThreads(final int threads) throws Exception {
        final DisassembleMojo mojo = new DisassembleMojo();
        final Field field = DisassembleMojo.class.getDeclaredField("threads");
        field.setAccessible(true);
        field.set(mojo, threads);
        return mojo;
    }
}
