/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.directives;

import com.jcabi.manifests.Manifests;
import java.time.Instant;
import java.util.Iterator;
import org.xembly.Directive;
import org.xembly.Directives;

/**
 * Program representation as Xembly directives.
 *
 * @since 0.1
 */
public final class DirectivesObject implements Iterable<Directive> {

    /**
     * Format of the directives.
     */
    private final Format format;

    /**
     * Top-level class.
     * This field uses atomic reference because the field can't be initialized in the constructor.
     * It is the Java ASM framework limitation.
     */
    private final DirectivesClass klass;

    /**
     * Metas.
     */
    private final DirectivesMetas metas;

    /**
     * Constructor.
     *
     * @param klass Top-level class
     * @param metas Metas
     */
    public DirectivesObject(final DirectivesClass klass, final DirectivesMetas metas) {
        this(new Format(), klass, metas);
    }

    /**
     * Constructor.
     *
     * @param format Format
     * @param klass Class
     * @param metas Metas
     */
    public DirectivesObject(
        final Format format,
        final DirectivesClass klass,
        final DirectivesMetas metas
    ) {
        this.format = format;
        this.klass = klass;
        this.metas = metas;
    }

    @Override
    public Iterator<Directive> iterator() {
        final String time = this.format.timestamp();
        final Instant instant;
        if (time.isEmpty()) {
            instant = Instant.now();
        } else {
            instant = Instant.parse(time);
        }
        final Directives directives = new Directives()
            .add("object")
            .attr("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance")
            .attr("version", Manifests.read("JEO-Version"))
            .attr("revision", Manifests.read("JEO-Revision"))
            .attr("dob", Manifests.read("JEO-Dob"))
            .attr("time", instant.toString())
            .attr("author", "jeo-maven-plugin")
            .attr("xsi:noNamespaceSchemaLocation", "https://www.eolang.org/xsd/XMIR-0.58.6.xsd");
        final String listing = this.format.listing();
        if (!listing.isEmpty()) {
            directives.add("listing").set(listing).up();
        }
        directives.append(this.metas);
        directives.append(this.klass);
        directives.up();
        return directives.iterator();
    }
}
