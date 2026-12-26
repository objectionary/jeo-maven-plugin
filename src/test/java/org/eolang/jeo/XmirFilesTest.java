/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import org.cactoos.io.ResourceOf;
import org.eolang.jeo.representation.BytecodeRepresentation;
import org.eolang.jeo.representation.bytecode.BytecodeClass;
import org.eolang.jeo.representation.bytecode.BytecodeObject;
import org.eolang.jeo.representation.directives.Format;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test cases for {@link XmirFiles}.
 * This class verifies the functionality of XMIR file operations,
 * including retrieval, validation, and error handling.
 *
 * @since 0.1.0
 */
final class XmirFilesTest {

    @Test
    void retrievesObjectsSuccessfully(@TempDir final Path temp) throws IOException {
        final int expected = 2;
        final Path directory = temp.resolve(Paths.get("xmirs"));
        Files.createDirectories(directory);
        Files.write(
            directory.resolve("first.xmir"),
            new BytecodeObject(new BytecodeClass("org.jeo.First")).xml().toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        Files.write(
            directory.resolve("second.xmir"),
            new BytecodeObject(new BytecodeClass("org.jeo.Second")).xml().toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        MatcherAssert.assertThat(
            String.format("Objects were not retrieved, we expected '%d' objects", expected),
            new XmirFiles(temp).all().collect(Collectors.toList()),
            Matchers.hasSize(expected)
        );
    }

    @Test
    void ignoresNonXmlFiles(@TempDir final Path temp) throws IOException {
        final Path directory = temp.resolve(Paths.get("xmirs"));
        Files.createDirectories(directory);
        Files.write(
            directory.resolve("first.xmir"),
            new BytecodeObject(new BytecodeClass("org.jeo.First")).xml().toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        Files.write(
            directory.resolve("second.txt"),
            "rendom text".getBytes(StandardCharsets.UTF_8)
        );
        MatcherAssert.assertThat(
            "We expect that all files except XMIR files are ignored",
            new XmirFiles(temp).all().collect(Collectors.toList()),
            Matchers.hasSize(1)
        );
    }

    @Test
    void retrievesEmptyObjectsIfFolderIsEmpty(@TempDir final Path temp) throws IOException {
        Files.createDirectories(temp.resolve("some-path"));
        MatcherAssert.assertThat(
            "Objects were not retrieved, we expected empty list",
            new XmirFiles(temp).all().collect(Collectors.toList()),
            Matchers.empty()
        );
    }

    @Test
    void failsIfFolderDoesNotExist(@TempDir final Path temp) {
        Assertions.assertThrows(
            IllegalStateException.class,
            () -> new XmirFiles(temp.resolve("missing")).all(),
            "XmirFiles did not fail on a missing folder"
        );
    }

    @Test
    void usesDifferentSubfolder(@TempDir final Path temp) throws IOException {
        final Path generated = temp.resolve("generated-sources");
        final Path path = generated.resolve("opeo-xmir");
        Files.createDirectories(path);
        Files.write(
            path.resolve("opeo-class.xmir"),
            new BytecodeObject(new BytecodeClass("org.jeo.OpeoClass")).xml().toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        MatcherAssert.assertThat(
            String.format(
                "Objects were not retrieved, we expected exactly one object was read from %s",
                path
            ),
            new XmirFiles(path).all().collect(Collectors.toList()),
            Matchers.hasSize(1)
        );
    }

    @Test
    void verifiesXmirFilesGeneratedFromBytecode(@TempDir final Path temp) throws IOException {
        Files.write(
            temp.resolve("MethodByte.xmir"),
            new BytecodeRepresentation(new ResourceOf("MethodByte.class"))
                .toXmir()
                .toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        Assertions.assertDoesNotThrow(
            () -> new XmirFiles(temp).verify(),
            "We expected no exceptions when verifying the correct xmir files"
        );
    }

    @Test
    void verifiesDebugXmirGeneratedFromBytecode(@TempDir final Path temp) throws IOException {
        Files.write(
            temp.resolve("MethodByte.xmir"),
            new BytecodeRepresentation(new ResourceOf("MethodByte.class"))
                .toXmir(new Format(Format.MODE, "debug"))
                .toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        Assertions.assertDoesNotThrow(
            () -> new XmirFiles(temp).verify(),
            "Debug XMIR generated from bytecode must pass verification"
        );
    }

    @Test
    void verifiesXmirFileGeneratedFromModuleInfo(@TempDir final Path temp) throws IOException {
        Files.write(
            temp.resolve("open-module-info.xmir"),
            new BytecodeRepresentation(new ResourceOf("open-module-info.class"))
                .toXmir()
                .toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        Assertions.assertDoesNotThrow(
            () -> new XmirFiles(temp).verify(),
            "We expected no exceptions when verifying the xmir file generated from module-info.class"
        );
    }

    @Test
    void verifiesXmirFileGeneratedFromTypeAnnotations(@TempDir final Path temp)
        throws IOException {
        Files.write(
            temp.resolve("TypeAnnotations.xmir"),
            new BytecodeRepresentation(new ResourceOf("TypeAnnotations.class"))
                .toXmir()
                .toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        Assertions.assertDoesNotThrow(
            () -> new XmirFiles(temp).verify(),
            "XMIR generated from a class with type annotations on local variables must pass verification"
        );
    }

    @Test
    void verifiesXmirFileGeneratedFromMultiRangeTypeAnnotation(@TempDir final Path temp)
        throws IOException {
        Files.write(
            temp.resolve("TypeAnnotationsMultiRange.xmir"),
            new BytecodeRepresentation(new ResourceOf("TypeAnnotationsMultiRange.class"))
                .toXmir()
                .toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        Assertions.assertDoesNotThrow(
            () -> new XmirFiles(temp).verify(),
            "XMIR generated from a class with a multi-range type annotation must pass verification"
        );
    }

    @Test
    void failsOnInvalidXmirFile(@TempDir final Path temp) throws IOException {
        Files.write(
            temp.resolve("Invalid.xmir"),
            "<program></program>".getBytes(StandardCharsets.UTF_8)
        );
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new XmirFiles(temp).verify(),
            "We expected an exception when verifying the invalid xmir files"
        );
    }

    @Test
    void throwsExceptionIfXmirIsInvalid(@TempDir final Path temp) throws IOException {
        Files.write(
            temp.resolve("MethodByte.xmir"),
            new BytecodeObject(
                new BytecodeClass("org/eolang/foo/Math")
            ).xml().toString().replace("<head>package</head>", "")
                .getBytes(StandardCharsets.UTF_8)
        );
        MatcherAssert.assertThat(
            "We expect that XSD violation message will be easily understandable by developers",
            Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new XmirFiles(temp).verify()
            ).getMessage(),
            Matchers.allOf(
                Matchers.containsString("MethodByte.xmir"),
                Matchers.containsString("1 error(s) in XML document")
            )
        );
    }

    @Test
    void reportsFilePathWithoutWholeDocumentWhenLintsFail(@TempDir final Path temp)
        throws IOException {
        final Path broken = temp.resolve("Ops.xmir");
        Files.write(
            broken,
            new BytecodeObject(new BytecodeClass("org.jeo.Ops"))
                .xml()
                .toString()
                .replace("name=\"access\"", "name=\"version\"")
                .replace("name='access'", "name='version'")
                .getBytes(StandardCharsets.UTF_8)
        );
        MatcherAssert.assertThat(
            "Failure message should name the XMIR file and defect without dumping XML",
            Assertions.assertThrows(
                IllegalStateException.class,
                () -> new XmirFiles(temp).verify(),
                "XmirFiles.verify() should fail on lint defects"
            ).getMessage(),
            Matchers.allOf(
                Matchers.containsString(broken.toString()),
                Matchers.containsString("validate-attribute-names"),
                Matchers.not(Matchers.containsString("<?xml")),
                Matchers.not(Matchers.containsString("<object"))
            )
        );
    }

    @Test
    void retrievesObjectsFromSymlinkedDirectory(@TempDir final Path temp) throws IOException {
        final Path target = temp.resolve("target");
        Files.createDirectories(target);
        Files.write(
            target.resolve("First.xmir"),
            new BytecodeObject(new BytecodeClass("org.jeo.First"))
                .xml()
                .toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        final Path linked = temp.resolve("linked");
        XmirFilesTest.symlink(linked, target);
        MatcherAssert.assertThat(
            "XmirFiles should read XMIR files through a symlinked directory",
            new XmirFiles(linked).all().collect(Collectors.toList()),
            Matchers.hasSize(1)
        );
    }

    @Test
    void verifiesXmirFilesInSymlinkedDirectory(@TempDir final Path temp) throws IOException {
        final Path target = temp.resolve("target");
        Files.createDirectories(target);
        Files.write(
            target.resolve("MethodByte.xmir"),
            new BytecodeRepresentation(new ResourceOf("MethodByte.class"))
                .toXmir()
                .toString()
                .getBytes(StandardCharsets.UTF_8)
        );
        final Path linked = temp.resolve("linked");
        XmirFilesTest.symlink(linked, target);
        Assertions.assertDoesNotThrow(
            () -> new XmirFiles(linked).verify(),
            "XmirFiles.verify() should verify XMIR files inside a symlinked directory"
        );
    }

    private static void symlink(final Path link, final Path target) throws IOException {
        try {
            Files.createSymbolicLink(link, target);
        } catch (final FileSystemException exception) {
            Assumptions.assumeTrue(false, exception.getMessage());
        }
    }
}
