/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.directives;

import org.eolang.jeo.representation.bytecode.BytecodeFrame;
import org.eolang.jeo.representation.xmir.NativeXmlNode;
import org.eolang.jeo.representation.xmir.XmlFrame;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.xembly.ImpossibleModificationException;
import org.xembly.Xembler;

/**
 * Test case for {@link DirectivesFrame}.
 *
 * @since 0.3
 */
final class DirectivesFrameTest {

    @Test
    void createsCorrectDirectivesForFrame() throws ImpossibleModificationException {
        final int type = Opcodes.F_NEW;
        final Object[] locals = {"java/lang/Object", Opcodes.LONG};
        final Object[] stack = {"java/lang/String", Opcodes.DOUBLE};
        MatcherAssert.assertThat(
            "We failed to create correct directives for bytecode frame.",
            new XmlFrame(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesFrame(0, new Format(), type, locals, stack)
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(new BytecodeFrame(type, 2, locals, 2, stack))
        );
    }

    @Test
    void convertsAppendFrame() throws ImpossibleModificationException {
        final Object[] locals = {"java/lang/String", Opcodes.INTEGER};
        final Object[] stack = new Object[0];
        MatcherAssert.assertThat(
            "F_APPEND frame must round-trip with its appended local types",
            new XmlFrame(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesFrame(1, new Format(), Opcodes.F_APPEND, locals, stack)
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(new BytecodeFrame(Opcodes.F_APPEND, 2, locals, 0, stack))
        );
    }

    @Test
    void convertsChopFrame() throws ImpossibleModificationException {
        final Object[] locals = new Object[0];
        final Object[] stack = new Object[0];
        MatcherAssert.assertThat(
            "F_CHOP frame must round-trip with its type and empty arrays",
            new XmlFrame(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesFrame(2, new Format(), Opcodes.F_CHOP, locals, stack)
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(new BytecodeFrame(Opcodes.F_CHOP, 0, locals, 0, stack))
        );
    }

    @Test
    void convertsSameFrame() throws ImpossibleModificationException {
        final Object[] locals = new Object[0];
        final Object[] stack = new Object[0];
        MatcherAssert.assertThat(
            "F_SAME frame must round-trip with empty locals and stack",
            new XmlFrame(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesFrame(3, new Format(), Opcodes.F_SAME, locals, stack)
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(new BytecodeFrame(Opcodes.F_SAME, 0, locals, 0, stack))
        );
    }

    @Test
    void convertsSameOneFrame() throws ImpossibleModificationException {
        final Object[] locals = new Object[0];
        final Object[] stack = {"java/lang/Throwable"};
        MatcherAssert.assertThat(
            "F_SAME1 frame must round-trip with its single stack item",
            new XmlFrame(
                new NativeXmlNode(
                    new Xembler(
                        new DirectivesFrame(4, new Format(), Opcodes.F_SAME1, locals, stack)
                    ).xml()
                )
            ).bytecode(),
            Matchers.equalTo(new BytecodeFrame(Opcodes.F_SAME1, 0, locals, 1, stack))
        );
    }
}
