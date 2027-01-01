/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation;

import com.jcabi.log.Logger;
import com.jcabi.matchers.XhtmlMatchers;
import com.jcabi.xml.XML;
import com.jcabi.xml.XMLDocument;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.cactoos.bytes.BytesOf;
import org.cactoos.io.ResourceOf;
import org.eolang.jeo.representation.bytecode.Bytecode;
import org.eolang.jeo.representation.bytecode.BytecodeClass;
import org.eolang.jeo.representation.bytecode.BytecodeObject;
import org.eolang.jeo.representation.directives.Format;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InnerClassNode;
import org.xembly.Directives;
import org.xembly.Xembler;

/**
 * Test cases for {@link XmirRepresentation}.
 * This class verifies the functionality of XMIR representation,
 * including conversion between XMIR and bytecode formats.
 *
 * @since 0.1.0
 */
final class XmirRepresentationTest {

    /**
     * Message for assertion.
     */
    @SuppressWarnings("JTCOP.RuleProhibitStaticFields")
    private static final String MESSAGE =
        "The bytecode representation of the EO object is not correct,%nexpected:%n%s%nbut got:%n%s";

    /**
     * Math class name.
     */
    @SuppressWarnings("JTCOP.RuleProhibitStaticFields")
    private static final String MATH = "org/eolang/foo/Math";

    @Test
    void retrievesName() {
        final String pckg = "org/eolang/foo";
        final String expected = "org/eolang/foo/Math";
        final String actual = new XmirRepresentation(
            new BytecodeObject(
                pckg,
                new BytecodeClass(String.format("%s/%s", pckg, "Math"))
            ).xml()
        ).name();
        MatcherAssert.assertThat(
            String.format(
                "The name of the class is not retrieved correctly, we expected '%s', but got '%s'",
                expected,
                actual
            ),
            actual,
            Matchers.equalTo(expected)
        );
    }

    @Test
    void retrievesNameOfClassInDefaultPackage() {
        MatcherAssert.assertThat(
            "The name of a class in the default package must not carry the packageless marker",
            new XmirRepresentation(new BytecodeObject(new BytecodeClass("Math")).xml()).name(),
            Matchers.equalTo("Math")
        );
    }

    @Test
    void throwsDescriptiveExceptionWhenNameAttributeIsAbsent() {
        final XML broken = new XMLDocument(
            new Xembler(
                new Directives().xpath("/object/o/@name").remove()
            ).applyQuietly(
                new BytecodeObject(new BytecodeClass("Math")).xml().inner()
            )
        );
        MatcherAssert.assertThat(
            "XmirRepresentation#name should describe the missing object name",
            Assertions.assertThrows(
                IllegalStateException.class,
                () -> new XmirRepresentation(broken).name()
            ).getMessage(),
            Matchers.containsString("object name")
        );
    }

    @Test
    void retrievesEmptyPackageWhenXmirWithoutMetas() {
        final String actual = new XmirRepresentation(
            new XMLDocument(
                new Xembler(new Directives().xpath("/object/metas").remove())
                    .applyQuietly(new BytecodeObject(new BytecodeClass("Math")).xml().inner())
            )
        ).name();
        final String expected = "Math";
        MatcherAssert.assertThat(
            String.format(
                "The name of the class (without package) is not retrieved correctly, we expected '%s', but got '%s'",
                expected,
                actual
            ),
            actual,
            Matchers.equalTo(expected)
        );
    }

    @Test
    void returnsXmlRepresentationOfEo() {
        MatcherAssert.assertThat(
            "The XML representation of the EO object is not correct",
            new BytecodeObject(
                "org.eolang",
                new BytecodeClass(XmirRepresentationTest.MATH)
            ).xml(),
            XhtmlMatchers.hasXPath("/object/o[@name='j$Math']")
        );
    }

    @Test
    void returnsBytecodeRepresentationOfEo() {
        final String name = "Bar";
        final BytecodeClass clazz = new BytecodeClass(name);
        final Bytecode expected = new BytecodeObject(
            new BytecodeClass(name)
        ).bytecode();
        final Bytecode actual = new XmirRepresentation(
            new BytecodeObject(clazz).xml()
        ).toBytecode();
        MatcherAssert.assertThat(
            String.format(XmirRepresentationTest.MESSAGE, expected, actual),
            actual,
            Matchers.equalTo(expected)
        );
    }

    @Test
    void returnsBytecodeRepresentationOfEoObjectWithFields() {
        final Bytecode expected = new BytecodeObject(
            new BytecodeClass("Fields").withField("foo")
        ).bytecode();
        final Bytecode actual = new XmirRepresentation(
            new BytecodeRepresentation(expected).toXmir()
        ).toBytecode();
        MatcherAssert.assertThat(
            String.format(XmirRepresentationTest.MESSAGE, expected, actual),
            actual,
            Matchers.equalTo(expected)
        );
    }

    @Test
    void convertsHelloWordEoRepresentationIntoBytecode() {
        final Bytecode expected = new BytecodeObject(
            new BytecodeClass("Application").helloWorldMethod()
        ).bytecode();
        final Bytecode actual = new XmirRepresentation(
            new BytecodeRepresentation(expected).toXmir(new Format(Format.MODE, "debug"))
        ).toBytecode();
        MatcherAssert.assertThat(
            String.format(XmirRepresentationTest.MESSAGE, expected, actual),
            actual,
            Matchers.equalTo(expected)
        );
    }

    @Test
    void failsToOpenBrokenXmirRepresentationFromFile(@TempDir final Path dir) throws IOException {
        final Path xmir = dir.resolve("Math.xmir");
        Files.write(
            xmir,
            new BytecodeObject(
                new BytecodeClass(XmirRepresentationTest.MATH)
            ).xml().toString().substring(42).getBytes(StandardCharsets.UTF_8)
        );
        Assertions.assertThrows(
            IllegalStateException.class,
            () -> new XmirRepresentation(xmir).toBytecode(),
            "We expect that the error message will be easily understandable by developers"
        );
    }

    @Test
    void reportsTheXmirFileWhenBytecodeConversionFails(@TempDir final Path dir) throws IOException {
        final Path xmir = dir.resolve("Math.xmir");
        MatcherAssert.assertThat(
            "The message should name the XMIR file and no XML document identity hash",
            XmirRepresentationTest.conversionFailure(xmir).getMessage(),
            Matchers.allOf(
                Matchers.containsString(xmir.toAbsolutePath().toString()),
                Matchers.not(Matchers.containsString("JcabiXmlDoc@"))
            )
        );
    }

    @Test
    void preservesTheCauseOfTheBytecodeConversionFailure(@TempDir final Path dir)
        throws IOException {
        MatcherAssert.assertThat(
            "The original exception should be preserved as the cause",
            XmirRepresentationTest.conversionFailure(dir.resolve("Math.xmir")).getCause(),
            Matchers.instanceOf(IllegalArgumentException.class)
        );
    }

    @Test
    void generatesValidBytecodeWithNestMembersAttributeFromXmir() throws Exception {
        MatcherAssert.assertThat(
            "We expect to parse the same bytecode with the 'NestMembers' attribute",
            new XmirRepresentation(
                new BytecodeRepresentation(
                    new Bytecode(new BytesOf(new ResourceOf("Check.class")).asBytes())
                ).toXmir()
            ).toBytecode().toString(),
            Matchers.containsString("NESTMEMBER")
        );
    }

    @Test
    void preservesAnEmptyInnerNameInBytecode() {
        MatcherAssert.assertThat(
            "an empty inner name must stay empty, since index zero means an anonymous class",
            XmirRepresentationTest.innerName(
                XmirRepresentationTest.roundTripped(), "com/example/Outer$Module"
            ),
            Matchers.equalTo("")
        );
    }

    @Test
    void keepsAnAnonymousInnerClassInBytecode() {
        MatcherAssert.assertThat(
            "an anonymous class must stay anonymous",
            XmirRepresentationTest.innerName(
                XmirRepresentationTest.roundTripped(), "com/example/Outer$1"
            ),
            Matchers.nullValue()
        );
    }

    /**
     * This is a performance test, which is disabled by default.
     * It is used to measure the performance of the conversion of the EO object
     * into the bytecode representation and back.
     */
    @Test
    @Disabled("Performance test disabled by default")
    void convertsToXmirAndBack() {
        final Bytecode before = new BytecodeObject(
            new BytecodeClass(XmirRepresentationTest.MATH)
                .helloWorldMethod()
        ).bytecode();
        final int attempts = 500;
        final long start = System.currentTimeMillis();
        for (int current = 0; current < attempts; ++current) {
            final Bytecode actual = new XmirRepresentation(
                new BytecodeRepresentation(
                    before
                ).toXmir()
            ).toBytecode();
            MatcherAssert.assertThat(
                String.format(XmirRepresentationTest.MESSAGE, before, actual),
                actual,
                Matchers.equalTo(before)
            );
        }
        final long end = System.currentTimeMillis();
        Logger.info(
            this,
            "We made %d attempts to convert bytecode to XMIR and back in %[ms]s",
            attempts,
            end - start
        );
    }

    @Test
    void createsXmirRepresentationFromFile(@TempDir final Path path) throws IOException {
        final BytecodeObject program = new BytecodeObject(
            new BytecodeClass(XmirRepresentationTest.MATH).helloWorldMethod()
        );
        final Bytecode expected = program.bytecode();
        final Path address = path.resolve("Math.xmir");
        Files.write(address, program.xml().toString().getBytes(StandardCharsets.UTF_8));
        MatcherAssert.assertThat(
            "We expect that XMIR representation will be created from the file successfully",
            new XmirRepresentation(address).toBytecode(),
            Matchers.equalTo(expected)
        );
    }

    private static IllegalArgumentException conversionFailure(final Path xmir) throws IOException {
        Files.write(
            xmir,
            new XMLDocument(
                new Xembler(
                    new Directives().xpath("/object/o/o[@name='version']/@base").set("Φ.jeo.weird")
                ).applyQuietly(
                    new BytecodeObject(
                        new BytecodeClass(XmirRepresentationTest.MATH)
                    ).xml().inner()
                )
            ).toString().getBytes(StandardCharsets.UTF_8)
        );
        return Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new XmirRepresentation(xmir).toBytecode(),
            "We expect that the error message will be easily understandable by developers"
        );
    }

    private static ClassNode roundTripped() {
        final ClassWriter writer = new ClassWriter(0);
        writer.visit(
            Opcodes.V17,
            Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT,
            "com/example/Outer",
            null,
            "java/lang/Object",
            null
        );
        writer.visitInnerClass(
            "com/example/Outer$Module",
            "com/example/Outer",
            "",
            Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC
        );
        writer.visitInnerClass(
            "com/example/Outer$1",
            "com/example/Outer",
            null,
            Opcodes.ACC_FINAL
        );
        writer.visitEnd();
        final ClassNode node = new ClassNode();
        new ClassReader(
            new XmirRepresentation(
                new BytecodeRepresentation(new Bytecode(writer.toByteArray())).toXmir()
            ).toBytecode().bytes()
        ).accept(node, 0);
        return node;
    }

    private static String innerName(final ClassNode node, final String name) {
        String result = null;
        boolean found = false;
        for (final InnerClassNode inner : node.innerClasses) {
            if (name.equals(inner.name)) {
                result = inner.innerName;
                found = true;
            }
        }
        if (!found) {
            throw new IllegalStateException(
                String.format("No inner class '%s'", name)
            );
        }
        return result;
    }
}
