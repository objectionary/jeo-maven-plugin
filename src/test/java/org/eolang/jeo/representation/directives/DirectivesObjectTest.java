/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.directives;

import com.jcabi.matchers.XhtmlMatchers;
import com.jcabi.xml.XMLDocument;
import java.time.Instant;
import org.eolang.jeo.representation.ClassName;
import org.eolang.jeo.representation.bytecode.BytecodeClass;
import org.eolang.jeo.representation.bytecode.BytecodeObject;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.xembly.ImpossibleModificationException;
import org.xembly.Transformers;
import org.xembly.Xembler;

/**
 * Test cases for {@link DirectivesObject}.
 * This class verifies the correct generation of object directives
 * and their properties including version, revision, and timestamps.
 *
 * @since 0.1.0
 */
final class DirectivesObjectTest {

    @Test
    void generatesDirectivesWithListing() {
        final ClassName name = new ClassName("Foo");
        final String actual = new Xembler(
            new DirectivesObject(
                new Format(Format.LISTING, "some code"),
                new DirectivesClass(name),
                new DirectivesMetas(name)
            ),
            new Transformers.Node()
        ).xmlQuietly();
        MatcherAssert.assertThat(
            String.format(
                "Can't correctly and without errors create object directives with listing, received XML: %n%s",
                new XMLDocument(actual)
            ),
            actual,
            XhtmlMatchers.hasXPath("/object/listing[.='some code']")
        );
    }

    @Test
    void generatesDirectivesWithoutListing() {
        final ClassName name = new ClassName("Foo");
        final String actual = new Xembler(
            new DirectivesObject(
                new Format(Format.LISTING, ""),
                new DirectivesClass(name),
                new DirectivesMetas(name)
            ),
            new Transformers.Node()
        ).xmlQuietly();
        MatcherAssert.assertThat(
            String.format(
                "Can't correctly and without errors create object directives without listing, received XML: %n%s",
                new XMLDocument(actual)
            ),
            actual,
            Matchers.not(XhtmlMatchers.hasXPath("/object/listing"))
        );
    }

    @Test
    void createsCorrectDirectives() {
        final ClassName name = new ClassName("Foo");
        final String actual = new Xembler(
            new DirectivesObject(new DirectivesClass(name), new DirectivesMetas(name)),
            new Transformers.Node()
        ).xmlQuietly();
        MatcherAssert.assertThat(
            String.format(
                "Can't correctly and without errors create object directives, received XML: %n%s",
                new XMLDocument(actual)
            ),
            actual,
            XhtmlMatchers.hasXPath("/object/o[contains(@name,'Foo')]")
        );
    }

    @Test
    void setsVersion() throws ImpossibleModificationException {
        MatcherAssert.assertThat(
            "We expect that version and revision number will be set from MANIFEST.MF file",
            new Xembler(
                new BytecodeObject(
                    new BytecodeClass("Some")
                ).directives(new Format())
            ).xml(),
            XhtmlMatchers.hasXPaths(
                "/object[@version='1.2.3']",
                "/object[@revision='1234567']",
                "/object[@dob='2023-03-19T00:00:00']"
            )
        );
    }

    @Test
    void recordsCurrentUtcInstantByDefault() throws ImpossibleModificationException {
        final ClassName clazz = new ClassName("Sample");
        final Instant before = Instant.now();
        final String time = new XMLDocument(
            new Xembler(
                new DirectivesObject(new DirectivesClass(clazz), new DirectivesMetas(clazz))
            ).xml()
        ).xpath("/object/@time").get(0);
        final Instant after = Instant.now();
        final Instant recorded = Instant.parse(time);
        MatcherAssert.assertThat(
            String.format(
                "Default timestamp %s must be UTC and between %s and %s", time, before, after
            ),
            time.endsWith("Z") && !recorded.isBefore(before) && !recorded.isAfter(after),
            Matchers.is(true)
        );
    }

    @ParameterizedTest
    @CsvSource({
        "2026-01-01T03:30:15.123+02:00, 2026-01-01T01:30:15.123Z",
        "2026-01-01T23:30:15-02:00, 2026-01-02T01:30:15Z",
        "2026-01-01T01:30:15.123Z, 2026-01-01T01:30:15.123Z",
        "2016-12-31T23:59:60Z, 2016-12-31T23:59:59Z",
        "2026-01-01T24:00:00z, 2026-01-02T00:00:00Z"
    })
    void recordsConfiguredInstant(final String input, final String expected)
        throws ImpossibleModificationException {
        final ClassName clazz = new ClassName("Sample");
        MatcherAssert.assertThat(
            "XMIR must record the chosen build instant",
            new Xembler(
                new DirectivesObject(
                    new Format(Format.TIMESTAMP, input),
                    new DirectivesClass(clazz),
                    new DirectivesMetas(clazz)
                )
            ).xml(),
            XhtmlMatchers.hasXPath(String.format("/object[@time='%s']", expected))
        );
    }

    @Test
    void omitsMilliseconds() throws ImpossibleModificationException {
        final ClassName clazz = new ClassName("Some");
        MatcherAssert.assertThat(
            "We expect that build telemetry will not be written into the document",
            new Xembler(
                new DirectivesObject(
                    new Format(Format.LISTING, "some code"),
                    new DirectivesClass(clazz),
                    new DirectivesMetas(clazz)
                )
            ).xml(),
            Matchers.not(XhtmlMatchers.hasXPath("/object/@ms"))
        );
    }
}
