/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo;

import com.jcabi.log.Logger;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eolang.jeo.representation.Counter;
import org.eolang.jeo.representation.directives.Fingerprint;
import org.eolang.jeo.representation.directives.Format;

/**
 * Assembler.
 *
 * <p>This class is responsible for assembling the project's XMIR (EO XML representation) source
 * files into Java bytecode (.class files). It processes all XMIR files from an input directory
 * and generates corresponding bytecode files in an output directory.</p>
 *
 * @since 0.2.0
 */
public final class Assembler {

    /**
     * Input folder with "xmir" files.
     */
    private final Path input;

    /**
     * Output folder for the assembled classes.
     */
    private final Path output;

    /**
     * Enables detailed debug logging.
     */
    private final boolean debug;

    /**
     * Number of threads for parallel processing.
     *
     * <p>When 0, the number of available processors is used automatically.</p>
     */
    private final int threads;

    /**
     * Constructor.
     *
     * @param input Input folder with "xmir" files
     * @param output Output folder for the assembled classes
     * @param debug Enables detailed debug logging
     */
    public Assembler(final Path input, final Path output, final boolean debug) {
        this(input, output, debug, 0);
    }

    /**
     * Constructor.
     *
     * @param input Input folder with "xmir" files
     * @param output Output folder for the assembled classes
     * @param debug Enables detailed debug logging
     * @param threads Number of threads (0 = use available processors automatically)
     */
    public Assembler(
        final Path input, final Path output, final boolean debug, final int threads
    ) {
        this.input = input;
        this.output = output;
        this.debug = debug;
        this.threads = threads;
    }

    /**
     * Assemble all XMIR files.
     *
     * @since 0.2.0
     */
    public void assemble() {
        final List<Path> files = new XmirFiles(this.input).all().collect(Collectors.toList());
        final Counter counter = new Counter(files.size());
        final AtomicInteger cached = new AtomicInteger();
        try (
            Stream<Path> all = new Summary(
                "Assembling",
                "assembled",
                this.input.toString(),
                this.output,
                new ParallelTranslator(
                    path -> this.assemble(path, counter, cached), this.threads
                ),
                cached
            ).apply(files.stream())
        ) {
            all.forEach(this::log);
        }
    }

    private Path assemble(final Path path, final Counter counter, final AtomicInteger cached) {
        final Transformation trans = new Caching(
            new Logging(
                "Assembling",
                "assembled",
                new Informative(new Assembling(this.input, this.output, path)),
                this.debug,
                counter
            ),
            new Fingerprint(new Format()).toString(),
            cached::incrementAndGet
        );
        trans.transform();
        return trans.target();
    }

    private void log(final Path disassembled) {
        try {
            Logger.debug(
                this,
                "Assembling of %[file]s (%[size]s) finished successfully",
                disassembled,
                Files.size(disassembled)
            );
        } catch (final IOException exception) {
            throw new IllegalStateException(
                String.format("Can't get size of '%s'", disassembled),
                exception
            );
        }
    }
}
