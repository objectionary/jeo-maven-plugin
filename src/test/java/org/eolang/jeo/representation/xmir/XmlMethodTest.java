/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.xmir;

import java.util.Collections;
import org.eolang.jeo.representation.bytecode.BytecodeAnnotation;
import org.eolang.jeo.representation.bytecode.BytecodeAnnotations;
import org.eolang.jeo.representation.bytecode.BytecodeAttributes;
import org.eolang.jeo.representation.bytecode.BytecodeLabel;
import org.eolang.jeo.representation.bytecode.BytecodeLine;
import org.eolang.jeo.representation.bytecode.BytecodeMaxs;
import org.eolang.jeo.representation.bytecode.BytecodeMethod;
import org.eolang.jeo.representation.bytecode.BytecodeMethodProperties;
import org.eolang.jeo.representation.bytecode.BytecodeTryCatchBlock;
import org.eolang.jeo.representation.bytecode.BytecodeTypeAnnotation;
import org.eolang.jeo.representation.bytecode.BytecodeTypeAnnotations;
import org.eolang.jeo.representation.directives.DirectivesAnnotation;
import org.eolang.jeo.representation.directives.DirectivesMaxs;
import org.eolang.jeo.representation.directives.DirectivesMethod;
import org.eolang.jeo.representation.directives.DirectivesMethodParams;
import org.eolang.jeo.representation.directives.DirectivesMethodProperties;
import org.eolang.jeo.representation.directives.Format;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypeReference;
import org.xembly.Directives;
import org.xembly.ImpossibleModificationException;
import org.xembly.Xembler;

/**
 * Test cases for {@link XmlMethod}.
 * This class verifies the functionality of XML method representation,
 * ensuring proper creation and handling of method objects from XML format.
 *
 * @since 0.1.0
 */
final class XmlMethodTest {

    @Test
    void transformsToBytecode() throws ImpossibleModificationException {
        final String name = "Hello";
        final int access = 100;
        final String descriptor = "()I";
        final String signature = "";
        MatcherAssert.assertThat(
            "We expect that directives will generate correct method",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesMethod(
                            name,
                            new DirectivesMethodProperties(access, name, descriptor, signature)
                        )
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeMethod(
                    new BytecodeMethodProperties(name, descriptor, signature, access),
                    new BytecodeMaxs()
                )
            )
        );
    }

    @Test
    void createsMethodByValues() {
        final String name = "name";
        final int access = 0;
        final String descriptor = "()V";
        MatcherAssert.assertThat(
            "We expect that method will be correctly parsed",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesMethod(
                            name,
                            new DirectivesMethodProperties(access, name, descriptor, "")
                        )
                    ).xmlQuietly()
                )
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeMethod(
                    new BytecodeMethodProperties(name, descriptor, "", access),
                    new BytecodeMaxs()
                )
            )
        );
    }

    @Test
    void createsConstructor() {
        MatcherAssert.assertThat(
            "Method name is not equal to expected, it should be <init>",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesMethod(
                            "object@init@",
                            new DirectivesMethodProperties(Opcodes.ACC_PUBLIC, "<init>", "()V", "")
                        )
                    ).xmlQuietly()
                )
            ).bytecode().name(),
            Matchers.equalTo("<init>")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"step-2", "size-8", "object@init@", "class@clinit@"})
    void keepsTheStoredNameAsItIs(final String name) {
        MatcherAssert.assertThat(
            "The stored bytecode name of a method must come back unchanged",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesMethod(
                            "jm$foo",
                            new DirectivesMethodProperties(Opcodes.ACC_STATIC, name, "()V", "")
                        )
                    ).xmlQuietly()
                )
            ).bytecode().name(),
            Matchers.equalTo(name)
        );
    }

    @Test
    void retrievesMethodProperties() {
        final String name = "name";
        final int access = 0;
        final String descriptor = "()V";
        final String[] exceptions = {"java/lang/Exception", "java/lang/Throwable"};
        MatcherAssert.assertThat(
            "Method properties are not equal to expected",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesMethod(
                            name,
                            new DirectivesMethodProperties(access, name, descriptor, "", exceptions)
                        )
                    ).xmlQuietly()
                )
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeMethod(
                    new BytecodeMethodProperties(access, name, descriptor, "", exceptions),
                    new BytecodeMaxs()
                )
            )
        );
    }

    @Test
    void createsMethodWithMaxStackAndMaxLocals() {
        final String name = "foo";
        MatcherAssert.assertThat(
            "We expect that max stack and max locals will be correctly parsed",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesMethod(
                            name,
                            new DirectivesMethodProperties(
                                Opcodes.ACC_PUBLIC,
                                name,
                                "()V",
                                "",
                                new String[0],
                                new DirectivesMaxs(new Format(), 1, 2),
                                new DirectivesMethodParams()
                            )
                        )
                    ).xmlQuietly()
                )
            ).bytecode(),
            Matchers.equalTo(new BytecodeMethod("foo", new BytecodeMaxs(1, 2)))
        );
    }

    @Test
    void transformsAnnotationsToXmir() throws ImpossibleModificationException {
        final String descriptor = "Consumer";
        final boolean visible = true;
        final String name = "foo";
        MatcherAssert.assertThat(
            "We expect that annotation dirictes will be added to the method",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesMethod(name)
                            .withAnnotation(new DirectivesAnnotation(descriptor, visible))
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeMethod(
                    name,
                    new BytecodeAnnotations(
                        new BytecodeAnnotation(descriptor, visible)
                    )
                )
            )
        );
    }

    @Test
    void parsesLineNumbers() throws ImpossibleModificationException {
        final BytecodeLine expected = new BytecodeLine(42, new BytecodeLabel("label"));
        MatcherAssert.assertThat(
            "We expect that line numbers will be parsed correctly",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(new BytecodeMethod().entry(expected).directives(1)).xml()
                )
            ).bytecode().instructions(),
            Matchers.allOf(
                Matchers.iterableWithSize(1),
                Matchers.hasItem(expected)
            )
        );
    }

    /**
     * Ensures that a method with try-catch blocks is correctly parsed from XML to bytecode.
     * Pay attention that the name of the method contains 'exceptions' word.
     * This name caused issues in parsing:
     * <a href="https://github.com/objectionary/jeo-maven-plugin/issues/1348">#1348</a>
     *
     * @throws ImpossibleModificationException if something goes wrong
     */
    @Test
    void parsesWithExceptions() throws ImpossibleModificationException {
        final BytecodeMethod original = new BytecodeMethod("exceptionsAndFailedTasks").trycatch(
            new BytecodeTryCatchBlock(
                "start",
                "end",
                "handler",
                "java/io/IOException"
            )
        );
        MatcherAssert.assertThat(
            "We expect that method with try-catch blocks will be correctly parsed",
            new XmlMethod(new JcabiXmlNode(new Xembler(original.directives(1)).xml())).bytecode(),
            Matchers.equalTo(original)
        );
    }

    @Test
    void doesNotConfuseTypeAnnotationsWithRegularAnnotations()
        throws ImpossibleModificationException {
        final BytecodeMethod original = new BytecodeMethod(
            Collections.emptyList(),
            Collections.emptyList(),
            new BytecodeAnnotations(),
            new BytecodeTypeAnnotations(
                new BytecodeTypeAnnotation(
                    TypeReference.newTypeReference(TypeReference.METHOD_RETURN).getValue(),
                    null,
                    "LMarked;",
                    true,
                    Collections.emptyList()
                )
            ),
            new BytecodeMethodProperties("foo", "()Ljava/lang/String;", "", Opcodes.ACC_PUBLIC),
            Collections.emptyList(),
            new BytecodeMaxs(),
            new BytecodeAttributes()
        );
        MatcherAssert.assertThat(
            "Removing the regular annotations container must not cause type-annotations to be read as regular annotations",
            new XmlMethod(
                new NativeXmlNode(
                    new Xembler(
                        new Directives(original.directives(1))
                            .xpath("/o/o[@name='annotations']")
                            .remove()
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(original)
        );
    }
}
