/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo;

import com.jcabi.log.Logger;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Cached transformation.
 *
 * <p>This class implements a caching mechanism for transformations. It checks if a transformation
 * has already been performed by comparing file modification times, and skips redundant
 * transformations to improve performance.</p>
 *
 * @since 0.6.0
 */
public final class Caching implements Transformation {

    /**
     * Original transformation.
     */
    private final Transformation origin;

    /**
     * Options and version the target was produced with, empty when they are unknown.
     */
    private final String print;

    /**
     * Callback invoked when a cached target is reused.
     */
    private final Runnable hit;

    /**
     * Constructor.
     *
     * @param origin Original transformation to cache
     */
    Caching(final Transformation origin) {
        this(origin, "");
    }

    /**
     * Constructor.
     *
     * @param origin Original transformation to cache
     * @param fingerprint Options and version the target is produced with
     */
    Caching(final Transformation origin, final String fingerprint) {
        this(origin, fingerprint, () -> { });
    }

    /**
     * Constructor.
     *
     * @param origin Original transformation to cache
     * @param fingerprint Options and version the target is produced with
     * @param hit Callback invoked when a cached target is reused
     */
    Caching(final Transformation origin, final String fingerprint, final Runnable hit) {
        this.origin = origin;
        this.print = fingerprint;
        this.hit = hit;
    }

    @Override
    public Path source() {
        return this.origin.source();
    }

    @Override
    public Path target() {
        return this.origin.target();
    }

    @Override
    public byte[] transform() {
        try {
            return this.tryTransform();
        } catch (final IOException exception) {
            throw new IllegalStateException(
                String.format(
                    "Failed to transform '%s' to '%s'",
                    this.source(),
                    this.target()
                ),
                exception
            );
        }
    }

    private byte[] tryTransform() throws IOException {
        final byte[] result;
        final Path target = this.target();
        if (this.alreadyTransformed()) {
            this.hit.run();
            Logger.info(
                this,
                "The file '%s' is already transformed to '%s'. Skipping.",
                this.source(),
                target
            );
            result = Files.readAllBytes(target);
        } else {
            final byte[] transform = this.origin.transform();
            final Path dir = target.toAbsolutePath().getParent();
            Files.createDirectories(dir);
            final Path temp = Files.createTempFile(
                dir, String.format("%s.", target.getFileName()), ".tmp"
            );
            Files.write(temp, transform);
            Files.deleteIfExists(this.cache());
            try {
                Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (final AtomicMoveNotSupportedException exception) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            if (!this.print.isEmpty()) {
                Files.write(
                    this.cache(), this.stamp(transform).getBytes(StandardCharsets.UTF_8)
                );
            }
            result = transform;
        }
        return result;
    }

    private boolean alreadyTransformed() throws IOException {
        final Path target = this.target();
        return Files.exists(target)
            && Files.size(target) > 0
            && Files.exists(this.source())
            && this.unchanged();
    }

    private boolean newer() throws IOException {
        return Files.exists(this.source())
            && Files.getLastModifiedTime(this.target())
            .compareTo(Files.getLastModifiedTime(this.source())) >= 0;
    }

    private boolean unchanged() throws IOException {
        final boolean same;
        final Path cache = this.cache();
        if (this.print.isEmpty()) {
            same = this.newer();
        } else if (Files.exists(cache)) {
            final String stored = new String(Files.readAllBytes(cache), StandardCharsets.UTF_8);
            final String actual = this.stamp(Files.readAllBytes(this.target()));
            same = stored.contains(" ")
                && stored.substring(0, stored.lastIndexOf(' '))
                .equals(actual.substring(0, actual.lastIndexOf(' ')))
                && (stored.equals(actual) || this.newer());
        } else {
            same = false;
        }
        return same;
    }

    private String stamp(final byte[] target) throws IOException {
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return String.join(
                " ",
                this.print,
                new BigInteger(1, digest.digest(Files.readAllBytes(this.source()))).toString(16),
                new BigInteger(1, digest.digest(target)).toString(16)
            );
        } catch (final NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private Path cache() {
        final Path target = this.target();
        return target.resolveSibling(String.format("%s.jeo-cache", target.getFileName()));
    }
}
