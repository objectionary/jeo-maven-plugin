/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.xmir;

import java.util.Optional;
import org.eolang.jeo.representation.bytecode.BytecodeDefaultValue;
import org.eolang.jeo.representation.bytecode.BytecodeMethod;
import org.eolang.jeo.representation.bytecode.BytecodePlainAnnotationValue;
import org.eolang.jeo.representation.directives.DirectivesJeoObject;
import org.eolang.jeo.representation.directives.Format;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.xembly.ImpossibleModificationException;
import org.xembly.Xembler;

/**
 * Test cases for {@link XmlDefaultValue}.
 *
 * @since 0.15.0
 */
final class XmlDefaultValueTest {

    @Test
    void convertsDefaultValueToBytecode() throws ImpossibleModificationException {
        final BytecodeDefaultValue expected = new BytecodeDefaultValue(
            new BytecodePlainAnnotationValue("value", "default-text")
        );
        MatcherAssert.assertThat(
            "Default annotation value XMIR must round-trip to the original bytecode value",
            new XmlDefaultValue(
                new NativeXmlNode(
                    new Xembler(expected.directives(new Format())).xml()
                )
            ).bytecode(),
            Matchers.equalTo(Optional.of(expected))
        );
    }

    @Test
    void returnsEmptyWhenNoChildPropertyPresent() throws ImpossibleModificationException {
        MatcherAssert.assertThat(
            "Default value node without children must produce an empty Optional",
            new XmlDefaultValue(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesJeoObject(
                            "annotation-default-value",
                            "annotation-defvalue"
                        )
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(Optional.empty())
        );
    }

    @Test
    void writesDefaultValueToMethod() throws ImpossibleModificationException {
        final BytecodeDefaultValue expected = new BytecodeDefaultValue(
            new BytecodePlainAnnotationValue("count", 42)
        );
        final BytecodeMethod actual = new BytecodeMethod();
        new XmlDefaultValue(
            new NativeXmlNode(
                new Xembler(expected.directives(new Format())).xml()
            )
        ).writeTo(actual);
        MatcherAssert.assertThat(
            "Writing XmlDefaultValue to a method must attach the parsed default value",
            actual,
            Matchers.equalTo(new BytecodeMethod().defvalue(expected))
        );
    }

    @Test
    void recognizesDefaultValueNode() throws ImpossibleModificationException {
        MatcherAssert.assertThat(
            "A node with the annotation-default-value base must be recognized",
            new XmlDefaultValue(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesJeoObject(
                            "annotation-default-value",
                            "annotation-defvalue"
                        )
                    ).xml()
                )
            ).isDefaultValue(),
            Matchers.is(true)
        );
    }

    @Test
    void rejectsNonDefaultValueNode() throws ImpossibleModificationException {
        MatcherAssert.assertThat(
            "A node with a different base must not be recognized as a default value",
            new XmlDefaultValue(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesJeoObject("frame", "f0")
                    ).xml()
                )
            ).isDefaultValue(),
            Matchers.is(false)
        );
    }
}
