/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.xmir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.eolang.jeo.representation.bytecode.BytecodeClass;
import org.eolang.jeo.representation.bytecode.BytecodeObject;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test case for {@link JcabiXmlDoc}.
 *
 * @since 0.8
 */
final class JcabiXmlDocTest {

    @Test
    void createsFromFile(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("test.xml");
        Files.write(path, "<object><o>1</o></object>".getBytes(StandardCharsets.UTF_8));
        MatcherAssert.assertThat(
            "Can't read XML from file",
            new JcabiXmlDoc(path).root().xpath("/object/o/text()").get(0),
            Matchers.equalTo("1")
        );
    }

    @Test
    void findsFirstChildInFileWithComment(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("test.xml");
        Files.write(
            path,
            String.format("<!-- Some comment -->%s", "<object><o>2</o></object>")
                .getBytes(StandardCharsets.UTF_8)
        );
        MatcherAssert.assertThat(
            "Can't read XML from file",
            new JcabiXmlDoc(path).root().children().findFirst().orElseThrow(AssertionError::new),
            Matchers.equalTo(new JcabiXmlNode("<o>2</o>"))
        );
    }

    @Test
    void includesFilePathWithoutDumpingXmlOnValidationError(@TempDir final Path dir)
        throws IOException {
        final Path path = dir.resolve("Broken.xmir");
        Files.write(
            path,
            new BytecodeObject(new BytecodeClass("org.jeo.Broken"))
                .xml()
                .toString()
                .replace("name=\"access\"", "name=\"version\"")
                .replace("name='access'", "name='version'")
                .getBytes(StandardCharsets.UTF_8)
        );
        MatcherAssert.assertThat(
            "Validation error must name the broken file and defects without dumping XML",
            Assertions.assertThrows(
                IllegalStateException.class,
                () -> new JcabiXmlDoc(path).validate(),
                "Validation should fail for XMIR with duplicate names"
            ).getMessage(),
            Matchers.allOf(
                Matchers.containsString(path.toString()),
                Matchers.containsString("validate-attribute-names"),
                Matchers.not(Matchers.containsString("<?xml")),
                Matchers.not(Matchers.containsString("<object"))
            )
        );
    }
}
