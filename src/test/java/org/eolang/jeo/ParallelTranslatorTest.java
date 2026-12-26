/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eolang.jeo.representation.bytecode.BytecodeClass;
import org.eolang.jeo.representation.bytecode.BytecodeObject;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.hamcrest.io.FileMatchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test case for {@link ParallelTranslator}.
 *
 * @since 0.1.0
 */
final class ParallelTranslatorTest {

    @Test
    void savesXml(@TempDir final Path temp) throws IOException {
        final Path clazz = temp.resolve("Application.class");
        Files.write(
            clazz,
            new BytecodeObject(
                "org/eolang/jeo",
                new BytecodeClass("Application")
            ).bytecode().bytes()
        );
        new ParallelTranslator(ParallelTranslatorTest::transform)
            .apply(Stream.of(clazz))
            .forEach(ignored -> { });
        MatcherAssert.assertThat(
            "XML file was not saved",
            temp.resolve("Application.xmir").toFile(),
            FileMatchers.anExistingFile()
        );
    }

    @Test
    void overwritesXml(@TempDir final Path temp) throws IOException {
        final Path path = Paths.get(temp.toString(), "Application.class");
        Files.createDirectories(path.getParent());
        Files.write(
            path,
            new BytecodeObject(
                "org/eolang/jeo",
                new BytecodeClass("Application")
            ).bytecode().bytes()
        );
        final ParallelTranslator trans = new ParallelTranslator(ParallelTranslatorTest::transform);
        trans.apply(Stream.of(path)).forEach(ignored -> { });
        trans.apply(Stream.of(path)).forEach(ignored -> { });
        MatcherAssert.assertThat(
            "XML file was not successfully overwritten",
            temp.resolve("Application.xmir").toFile(),
            FileMatchers.anExistingFile()
        );
    }

    @Test
    void assemblesSuccessfully(@TempDir final Path temp) throws IOException {
        final String fake = "Fake";
        final Path path = temp.resolve("jeo")
            .resolve("xmir")
            .resolve(String.format("%s.xmir", fake));
        Files.createDirectories(path.getParent());
        Files.write(
            path,
            new BytecodeObject(
                "jeo/xmir",
                new BytecodeClass(fake)
            ).xml().toString().getBytes(StandardCharsets.UTF_8)
        );
        new ParallelTranslator(ParallelTranslatorTest::transform)
            .apply(Stream.of(path))
            .forEach(ignored -> { });
        MatcherAssert.assertThat(
            String.format(
                "Bytecode file was not saved for the representation with the name '%s'",
                fake
            ),
            temp.resolve("jeo")
                .resolve("xmir")
                .resolve("Fake.class")
                .toFile(),
            FileMatchers.anExistingFile()
        );
    }

    @Test
    void rejectsNegativeThreads() {
        MatcherAssert.assertThat(
            "The error must explain the allowed range of threads",
            Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new ParallelTranslator(ParallelTranslatorTest::transform, -1)
                    .apply(Stream.empty()),
                "A negative thread count must be rejected with a descriptive error"
            ).getMessage(),
            Matchers.containsString("between 0 and 32767")
        );
    }

    @Test
    void rejectsThreadsAboveLimit() {
        MatcherAssert.assertThat(
            "The error must explain that at most 32767 threads are allowed",
            Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new ParallelTranslator(ParallelTranslatorTest::transform, 32_768)
                    .apply(Stream.empty()),
                "A thread count above the ForkJoinPool limit must be rejected with a descriptive error"
            ).getMessage(),
            Matchers.containsString("between 0 and 32767")
        );
    }

    @Test
    void acceptsMaximumThreads(@TempDir final Path temp) throws IOException {
        final Path clazz = temp.resolve("Maximum.class");
        Files.write(
            clazz,
            new BytecodeObject(
                "org/eolang/jeo",
                new BytecodeClass("Maximum")
            ).bytecode().bytes()
        );
        new ParallelTranslator(ParallelTranslatorTest::transform, 32_767)
            .apply(Stream.of(clazz))
            .forEach(ignored -> { });
        MatcherAssert.assertThat(
            "The maximum number of threads allowed by ForkJoinPool must be accepted",
            temp.resolve("Maximum.xmir").toFile(),
            FileMatchers.anExistingFile()
        );
    }

    @Test
    void translatesConcurrentlyAcrossMultipleThreads(@TempDir final Path temp) {
        final CyclicBarrier barrier = new CyclicBarrier(2);
        final AtomicInteger overlapped = new AtomicInteger(0);
        new ParallelTranslator(
            path -> ParallelTranslatorTest.waitForPeer(path, barrier, overlapped),
            2
        ).apply(
            Stream.of(temp.resolve("First.class"), temp.resolve("Second.class"))
        ).forEach(ignored -> { });
        MatcherAssert.assertThat(
            "Both workers must meet at the barrier concurrently when two threads are requested",
            overlapped.get(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void translatesMultipleFilesWithAutoThreads(@TempDir final Path temp) {
        final Path first = temp.resolve("First.class");
        final Path second = temp.resolve("Second.class");
        final Path third = temp.resolve("Third.class");
        MatcherAssert.assertThat(
            "Auto thread selection (threads=0) must translate every input path",
            new ParallelTranslator(Function.identity(), 0)
                .apply(Stream.of(first, second, third))
                .collect(Collectors.toList()),
            Matchers.containsInAnyOrder(first, second, third)
        );
    }

    @Test
    void stopsTranslationWhenWaitingThreadIsInterrupted(@TempDir final Path temp)
        throws InterruptedException {
        final CountDownLatch started = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final CountDownLatch stopped = new CountDownLatch(1);
        final CountDownLatch completed = new CountDownLatch(1);
        final AtomicBoolean restored = new AtomicBoolean();
        final AtomicBoolean continued = new AtomicBoolean();
        final Thread caller = new Thread(
            () -> {
                try {
                    new ParallelTranslator(
                        path -> ParallelTranslatorTest.interruptibleTranslation(
                            path, started, release, stopped, continued
                        ),
                        1
                    ).apply(Stream.of(temp.resolve("input"))).forEach(ignored -> { });
                } catch (final IllegalStateException exception) {
                    restored.set(Thread.currentThread().isInterrupted());
                } finally {
                    completed.countDown();
                }
            }
        );
        caller.start();
        try {
            started.await(5L, TimeUnit.SECONDS);
            caller.interrupt();
            MatcherAssert.assertThat(
                "The interrupted call must wait until its worker stops",
                completed.await(5L, TimeUnit.SECONDS) && stopped.getCount() == 0L
                    && restored.get() && !continued.get()
            );
        } finally {
            release.countDown();
            caller.interrupt();
            caller.join(TimeUnit.SECONDS.toMillis(5L));
        }
    }

    private static Path interruptibleTranslation(
        final Path path, final CountDownLatch started, final CountDownLatch release,
        final CountDownLatch stopped, final AtomicBoolean continued
    ) {
        started.countDown();
        final Path result;
        try {
            release.await();
            continued.set(true);
            result = path;
        } catch (final InterruptedException exception) {
            stopped.countDown();
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
        return result;
    }

    private static Path waitForPeer(
        final Path path,
        final CyclicBarrier barrier,
        final AtomicInteger overlapped
    ) {
        try {
            barrier.await(5L, TimeUnit.SECONDS);
            overlapped.incrementAndGet();
        } catch (final InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        } catch (final BrokenBarrierException | TimeoutException exception) {
            throw new IllegalStateException("Workers did not overlap concurrently", exception);
        }
        return path;
    }

    private static Path transform(final Path path) {
        final Path result;
        try {
            final String name = path.getFileName().toString();
            if (name.endsWith(".class")) {
                final Path target = path.resolveSibling(name.replace(".class", ".xmir"));
                Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
                result = target;
            } else if (name.endsWith(".xmir")) {
                final Path target = path.resolveSibling(name.replace(".xmir", ".class"));
                Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
                result = target;
            } else {
                throw new IllegalArgumentException(String.format("Unexpected file type: %s", name));
            }
        } catch (final IOException exception) {
            throw new IllegalStateException(
                String.format("Can't transform file '%s'", path),
                exception
            );
        }
        return result;
    }
}
