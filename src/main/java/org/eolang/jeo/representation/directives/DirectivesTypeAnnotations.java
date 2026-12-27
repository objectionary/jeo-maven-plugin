/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.directives;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import org.xembly.Directive;

/**
 * Directives Type Annotations.
 *
 * @since 0.15.0
 */
public final class DirectivesTypeAnnotations implements Iterable<Directive> {

    /**
     * Annotations name.
     */
    private final String name;

    /**
     * All the annotations.
     */
    private final List<Iterable<Directive>> annotations;

    /**
     * Constructor.
     *
     * @param annotations Annotations
     */
    @SafeVarargs
    public DirectivesTypeAnnotations(final Iterable<Directive>... annotations) {
        this(Arrays.asList(annotations));
    }

    /**
     * Constructor.
     *
     * @param annotations Annotations
     */
    public DirectivesTypeAnnotations(final List<Iterable<Directive>> annotations) {
        this("type-annotations", annotations);
    }

    /**
     * Constructor.
     *
     * @param name Name
     * @param annotations Annotations
     */
    private DirectivesTypeAnnotations(
        final String name, final List<Iterable<Directive>> annotations) {
        this.name = name;
        this.annotations = annotations;
    }

    @Override
    public Iterator<Directive> iterator() {
        return new DirectivesSeq(
            this.name,
            this.annotations
        ).iterator();
    }

    /**
     * Whether there are no annotations.
     *
     * @return True if there are no annotations
     */
    public boolean isEmpty() {
        return this.annotations.isEmpty();
    }

    @Override
    public boolean equals(final Object other) {
        final boolean result;
        if (this == other) {
            result = true;
        } else if (other instanceof DirectivesTypeAnnotations) {
            final DirectivesTypeAnnotations directives = (DirectivesTypeAnnotations) other;
            result = Objects.equals(this.name, directives.name)
                && Objects.equals(this.annotations, directives.annotations);
        } else {
            result = false;
        }
        return result;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.annotations);
    }

    @Override
    public String toString() {
        return String.format(
            "DirectivesTypeAnnotations(name=%s, annotations=%s)", this.name, this.annotations
        );
    }
}
