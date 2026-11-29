/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.bytecode;

import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;

/**
 * Test cases for the stack impact of {@link BytecodeInstruction}, across the
 * instruction families whose impact was not covered by
 * {@link BytecodeInstructionTest} before.
 *
 * @since 0.15.0
 */
final class BytecodeInstructionImpactTest {

    @Test
    void calculatesImpactForIntAddition() {
        MatcherAssert.assertThat(
            "IADD pops two ints and pushes one result",
            new BytecodeInstruction(Opcodes.IADD).impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForPop() {
        MatcherAssert.assertThat(
            "POP discards the top stack slot",
            new BytecodeInstruction(Opcodes.POP).impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForPopTwo() {
        MatcherAssert.assertThat(
            "POP2 discards two stack slots",
            new BytecodeInstruction(Opcodes.POP2).impact(),
            Matchers.equalTo(-2)
        );
    }

    @Test
    void calculatesImpactForLongStore() {
        MatcherAssert.assertThat(
            "LSTORE pops a long value, two slots, into a local variable",
            new BytecodeInstruction(Opcodes.LSTORE, 1).impact(),
            Matchers.equalTo(-2)
        );
    }

    @Test
    void calculatesImpactForIntArrayStore() {
        MatcherAssert.assertThat(
            "IASTORE pops an array reference, an index and an int value",
            new BytecodeInstruction(Opcodes.IASTORE).impact(),
            Matchers.equalTo(-3)
        );
    }

    @Test
    void calculatesImpactForLongComparison() {
        MatcherAssert.assertThat(
            "LCMP pops two longs, four slots, and pushes an int",
            new BytecodeInstruction(Opcodes.LCMP).impact(),
            Matchers.equalTo(-3)
        );
    }

    @Test
    void calculatesImpactForLongArrayStore() {
        MatcherAssert.assertThat(
            "LASTORE pops an array reference, an index and a long value, four slots",
            new BytecodeInstruction(Opcodes.LASTORE).impact(),
            Matchers.equalTo(-4)
        );
    }

    @Test
    void calculatesImpactForNop() {
        MatcherAssert.assertThat(
            "NOP does not change the stack",
            new BytecodeInstruction(Opcodes.NOP).impact(),
            Matchers.equalTo(0)
        );
    }

    @Test
    void calculatesImpactForIinc() {
        MatcherAssert.assertThat(
            "IINC modifies a local variable without touching the stack",
            new BytecodeInstruction(Opcodes.IINC, 1, 1).impact(),
            Matchers.equalTo(0)
        );
    }

    @Test
    void calculatesImpactForIntLoad() {
        MatcherAssert.assertThat(
            "ILOAD pushes one slot",
            new BytecodeInstruction(Opcodes.ILOAD, 1).impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForLongLoad() {
        MatcherAssert.assertThat(
            "LLOAD pushes two slots",
            new BytecodeInstruction(Opcodes.LLOAD, 1).impact(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void calculatesImpactForDup() {
        MatcherAssert.assertThat(
            "DUP duplicates the top stack slot",
            new BytecodeInstruction(Opcodes.DUP).impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForNew() {
        MatcherAssert.assertThat(
            "NEW pushes an uninitialized object reference",
            new BytecodeInstruction(Opcodes.NEW, "java/lang/Object").impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForIntReturn() {
        MatcherAssert.assertThat(
            "IRETURN pops the returned int",
            new BytecodeInstruction(Opcodes.IRETURN).impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForLongReturn() {
        MatcherAssert.assertThat(
            "LRETURN pops the returned long, two slots",
            new BytecodeInstruction(Opcodes.LRETURN).impact(),
            Matchers.equalTo(-2)
        );
    }

    @Test
    void calculatesImpactForVoidReturn() {
        MatcherAssert.assertThat(
            "RETURN pops nothing",
            new BytecodeInstruction(Opcodes.RETURN).impact(),
            Matchers.equalTo(0)
        );
    }

    @Test
    void calculatesImpactForAthrow() {
        MatcherAssert.assertThat(
            "ATHROW clears the stack by popping the thrown reference",
            new BytecodeInstruction(Opcodes.ATHROW).impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForTableSwitch() {
        MatcherAssert.assertThat(
            "TABLESWITCH pops the switched int",
            new BytecodeInstruction(
                Opcodes.TABLESWITCH,
                0,
                1,
                new BytecodeLabel("dflt"),
                new BytecodeLabel("case")
            ).impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForGetstaticInt() {
        MatcherAssert.assertThat(
            "GETSTATIC of an int field pushes one slot",
            new BytecodeInstruction(Opcodes.GETSTATIC, "owner", "name", "I").impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForGetstaticLong() {
        MatcherAssert.assertThat(
            "GETSTATIC of a long field pushes two slots",
            new BytecodeInstruction(Opcodes.GETSTATIC, "owner", "name", "J").impact(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void calculatesImpactForPutstaticInt() {
        MatcherAssert.assertThat(
            "PUTSTATIC of an int field pops one slot",
            new BytecodeInstruction(Opcodes.PUTSTATIC, "owner", "name", "I").impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForGetfieldInt() {
        MatcherAssert.assertThat(
            "GETFIELD of an int field pops the reference and pushes an int",
            new BytecodeInstruction(Opcodes.GETFIELD, "owner", "name", "I").impact(),
            Matchers.equalTo(0)
        );
    }

    @Test
    void calculatesImpactForGetfieldDouble() {
        MatcherAssert.assertThat(
            "GETFIELD of a double field pops the reference and pushes two slots",
            new BytecodeInstruction(Opcodes.GETFIELD, "owner", "name", "D").impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForPutfieldInt() {
        MatcherAssert.assertThat(
            "PUTFIELD of an int field pops the reference and the int",
            new BytecodeInstruction(Opcodes.PUTFIELD, "owner", "name", "I").impact(),
            Matchers.equalTo(-2)
        );
    }

    @Test
    void calculatesImpactForInvokestatic() {
        MatcherAssert.assertThat(
            "INVOKESTATIC (I)I pops one argument and pushes one result",
            new BytecodeInstruction(
                Opcodes.INVOKESTATIC, "owner", "name", "(I)I", false
            ).impact(),
            Matchers.equalTo(0)
        );
    }

    @Test
    void calculatesImpactForInvokevirtual() {
        MatcherAssert.assertThat(
            "INVOKEVIRTUAL (I)I additionally pops the receiver",
            new BytecodeInstruction(
                Opcodes.INVOKEVIRTUAL, "owner", "name", "(I)I", false
            ).impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForInvokespecial() {
        MatcherAssert.assertThat(
            "INVOKESPECIAL ()V pops only the receiver",
            new BytecodeInstruction(
                Opcodes.INVOKESPECIAL, "owner", "name", "()V", false
            ).impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForInvokeinterface() {
        MatcherAssert.assertThat(
            "INVOKEINTERFACE (I)I pops the receiver and one argument, and pushes one result",
            new BytecodeInstruction(
                Opcodes.INVOKEINTERFACE, "owner", "name", "(I)I", true
            ).impact(),
            Matchers.equalTo(-1)
        );
    }

    @Test
    void calculatesImpactForInvokedynamic() {
        MatcherAssert.assertThat(
            "INVOKEDYNAMIC ()V pops nothing and pushes nothing",
            new BytecodeInstruction(
                Opcodes.INVOKEDYNAMIC,
                "name",
                "()V",
                BytecodeInstructionImpactTest.bootstrap()
            ).impact(),
            Matchers.equalTo(0)
        );
    }

    @Test
    void calculatesImpactForMultianewarray() {
        MatcherAssert.assertThat(
            "MULTIANEWARRAY with two dimensions pops two ints and pushes a reference",
            new BytecodeInstruction(Opcodes.MULTIANEWARRAY, "[[I", 2).impact(),
            Matchers.equalTo(-1)
        );
    }

    private static Handle bootstrap() {
        return new Handle(
            Opcodes.H_INVOKESTATIC,
            "java/lang/invoke/ConstantBootstraps",
            "explicitCast",
            "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;",
            false
        );
    }
}
