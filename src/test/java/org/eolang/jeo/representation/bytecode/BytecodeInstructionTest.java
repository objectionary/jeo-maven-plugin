/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.bytecode;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import org.eolang.jeo.representation.asm.AsmLabels;
import org.eolang.jeo.representation.directives.DirectivesInstruction;
import org.eolang.jeo.representation.directives.Format;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ConstantDynamic;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.xembly.ImpossibleModificationException;
import org.xembly.Xembler;

/**
 * Test cases for {@link BytecodeInstruction}.
 *
 * @since 0.11.0
 */
@SuppressWarnings({"PMD.TooManyMethods", "PMD.AvoidDuplicateLiterals"})
final class BytecodeInstructionTest {

    @Test
    void covertsInstructionWithTypeToDirectives() throws ImpossibleModificationException {
        MatcherAssert.assertThat(
            "We expect that the bytecode instruction argument with type 'Type' will be wrapped in sting, see https://github.com/objectionary/jeo-maven-plugin/issues/1125",
            new Xembler(
                new BytecodeInstruction(
                    Opcodes.LDC,
                    Type.getType(Integer.class)
                ).directives(0, new Format())
            ).xml(),
            Matchers.equalTo(
                new Xembler(
                    new DirectivesInstruction(
                        0,
                        new Format(),
                        Opcodes.LDC,
                        Type.getType(Integer.class)
                    )
                ).xml()
            )
        );
    }

    @Test
    void calculatesImpactForLdcLong() {
        MatcherAssert.assertThat(
            "LDC with a long constant pushes two slots",
            new BytecodeInstruction(Opcodes.LDC, 42L).impact(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void calculatesImpactForLdcDouble() {
        MatcherAssert.assertThat(
            "LDC with a double constant pushes two slots",
            new BytecodeInstruction(Opcodes.LDC, 42.0d).impact(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void calculatesImpactForLdcInteger() {
        MatcherAssert.assertThat(
            "LDC with an int constant pushes one slot",
            new BytecodeInstruction(Opcodes.LDC, 42).impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForLdcFloat() {
        MatcherAssert.assertThat(
            "LDC with a float constant pushes one slot",
            new BytecodeInstruction(Opcodes.LDC, 42.0f).impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForLdcString() {
        MatcherAssert.assertThat(
            "LDC with a string constant pushes one slot",
            new BytecodeInstruction(Opcodes.LDC, "answer").impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForLdcType() {
        MatcherAssert.assertThat(
            "LDC with a class constant pushes one slot",
            new BytecodeInstruction(Opcodes.LDC, Type.getType(Integer.class)).impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForLdcHandle() {
        MatcherAssert.assertThat(
            "LDC with a method handle pushes one slot",
            new BytecodeInstruction(
                Opcodes.LDC,
                new Handle(Opcodes.H_INVOKESTATIC, "java/lang/Math", "abs", "(I)I", false)
            ).impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void calculatesImpactForLongLdcDynamicConstant() {
        MatcherAssert.assertThat(
            "A long dynamic constant pushes two slots",
            new BytecodeInstruction(
                Opcodes.LDC,
                new ConstantDynamic("longValue", "J", BytecodeInstructionTest.bootstrap(), 42L)
            ).impact(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void calculatesImpactForDoubleLdcDynamicConstant() {
        MatcherAssert.assertThat(
            "A double dynamic constant pushes two slots",
            new BytecodeInstruction(
                Opcodes.LDC,
                new ConstantDynamic("doubleValue", "D", BytecodeInstructionTest.bootstrap(), 42.0d)
            ).impact(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void calculatesImpactForLdcNull() {
        MatcherAssert.assertThat(
            "LDC with a null constant pushes one slot",
            new BytecodeInstruction(Opcodes.LDC, (Object) null).impact(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void writesTheOriginalOperandAfterTheInputArrayChanges() {
        final Object[] arguments = {1};
        final BytecodeInstruction instruction = new BytecodeInstruction(Opcodes.BIPUSH, arguments);
        arguments[0] = 2;
        final AtomicInteger written = new AtomicInteger();
        instruction.writeTo(
            new MethodVisitor(Opcodes.ASM9) {
                @Override
                public void visitIntInsn(final int opcode, final int operand) {
                    written.set(operand);
                }
            },
            new AsmLabels()
        );
        MatcherAssert.assertThat(
            "The emitted operand changed through the caller's varargs array",
            written.get(), Matchers.equalTo(1)
        );
    }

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
    void calculatesImpactForPop2() {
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
                BytecodeInstructionTest.bootstrap()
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

    @Test
    void returnsJumpsForGoto() {
        final BytecodeLabel target = new BytecodeLabel("target");
        MatcherAssert.assertThat(
            "GOTO jumps to a single label",
            new BytecodeInstruction(Opcodes.GOTO, target).jumps(),
            Matchers.equalTo(Collections.singletonList(target))
        );
    }

    @Test
    void returnsJumpsForJsr() {
        final BytecodeLabel target = new BytecodeLabel("target");
        MatcherAssert.assertThat(
            "JSR jumps to a single label",
            new BytecodeInstruction(Opcodes.JSR, target).jumps(),
            Matchers.equalTo(Collections.singletonList(target))
        );
    }

    @Test
    void returnsJumpsForConditionalBranch() {
        final BytecodeLabel target = new BytecodeLabel("target");
        MatcherAssert.assertThat(
            "IFEQ jumps to a single label",
            new BytecodeInstruction(Opcodes.IFEQ, target).jumps(),
            Matchers.equalTo(Collections.singletonList(target))
        );
    }

    @Test
    void returnsJumpsForNullCheckBranch() {
        final BytecodeLabel target = new BytecodeLabel("target");
        MatcherAssert.assertThat(
            "IFNULL jumps to a single label",
            new BytecodeInstruction(Opcodes.IFNULL, target).jumps(),
            Matchers.equalTo(Collections.singletonList(target))
        );
    }

    @Test
    void returnsJumpsForTableSwitch() {
        final BytecodeLabel dflt = new BytecodeLabel("dflt");
        final BytecodeLabel single = new BytecodeLabel("single");
        MatcherAssert.assertThat(
            "TABLESWITCH jumps to the default and every case label",
            new BytecodeInstruction(Opcodes.TABLESWITCH, 0, 1, dflt, single).jumps(),
            Matchers.equalTo(Arrays.asList(dflt, single))
        );
    }

    @Test
    void returnsJumpsForLookupSwitch() {
        final BytecodeLabel dflt = new BytecodeLabel("dflt");
        final BytecodeLabel first = new BytecodeLabel("first");
        final BytecodeLabel second = new BytecodeLabel("second");
        MatcherAssert.assertThat(
            "LOOKUPSWITCH jumps to the default label and every case label, ignoring the keys",
            new BytecodeInstruction(Opcodes.LOOKUPSWITCH, dflt, 1, 2, first, second).jumps(),
            Matchers.equalTo(Arrays.asList(dflt, first, second))
        );
    }

    @Test
    void throwsForJumpsOfNonBranchInstruction() {
        Assertions.assertThrows(
            IllegalStateException.class,
            () -> new BytecodeInstruction(Opcodes.NOP).jumps(),
            "We expect that jumps() is not applicable to a non-branch instruction"
        );
    }

    @Test
    void recognizesGotoAsJump() {
        MatcherAssert.assertThat(
            "GOTO is a jump instruction",
            new BytecodeInstruction(Opcodes.GOTO, new BytecodeLabel("x")).isJump(),
            Matchers.is(true)
        );
    }

    @Test
    void recognizesJsrAsJump() {
        MatcherAssert.assertThat(
            "JSR is a jump instruction",
            new BytecodeInstruction(Opcodes.JSR, new BytecodeLabel("x")).isJump(),
            Matchers.is(true)
        );
    }

    @Test
    void doesNotRecognizeConditionalBranchAsJump() {
        MatcherAssert.assertThat(
            "IFEQ is not a jump instruction",
            new BytecodeInstruction(Opcodes.IFEQ, new BytecodeLabel("x")).isJump(),
            Matchers.is(false)
        );
    }

    @Test
    void recognizesIfeqAsIf() {
        MatcherAssert.assertThat(
            "IFEQ is a conditional branch",
            new BytecodeInstruction(Opcodes.IFEQ, new BytecodeLabel("x")).isIf(),
            Matchers.is(true)
        );
    }

    @Test
    void recognizesIfIcmpltAsIf() {
        MatcherAssert.assertThat(
            "IF_ICMPLT is a conditional branch",
            new BytecodeInstruction(Opcodes.IF_ICMPLT, new BytecodeLabel("x")).isIf(),
            Matchers.is(true)
        );
    }

    @Test
    void recognizesIfnonnullAsIf() {
        MatcherAssert.assertThat(
            "IFNONNULL is a conditional branch",
            new BytecodeInstruction(Opcodes.IFNONNULL, new BytecodeLabel("x")).isIf(),
            Matchers.is(true)
        );
    }

    @Test
    void doesNotRecognizeGotoAsIf() {
        MatcherAssert.assertThat(
            "GOTO is an unconditional jump, not a conditional branch",
            new BytecodeInstruction(Opcodes.GOTO, new BytecodeLabel("x")).isIf(),
            Matchers.is(false)
        );
    }

    @Test
    void recognizesTableSwitchAsSwitch() {
        MatcherAssert.assertThat(
            "TABLESWITCH is a switch instruction",
            new BytecodeInstruction(Opcodes.TABLESWITCH, 0, 1).isSwitch(),
            Matchers.is(true)
        );
    }

    @Test
    void recognizesLookupSwitchAsSwitch() {
        MatcherAssert.assertThat(
            "LOOKUPSWITCH is a switch instruction",
            new BytecodeInstruction(Opcodes.LOOKUPSWITCH, new BytecodeLabel("x"), 1).isSwitch(),
            Matchers.is(true)
        );
    }

    @Test
    void doesNotRecognizeGotoAsSwitch() {
        MatcherAssert.assertThat(
            "GOTO is not a switch instruction",
            new BytecodeInstruction(Opcodes.GOTO, new BytecodeLabel("x")).isSwitch(),
            Matchers.is(false)
        );
    }

    @Test
    void recognizesVoidReturnAsReturn() {
        MatcherAssert.assertThat(
            "RETURN is a return instruction",
            new BytecodeInstruction(Opcodes.RETURN).isReturn(),
            Matchers.is(true)
        );
    }

    @Test
    void recognizesLongReturnAsReturn() {
        MatcherAssert.assertThat(
            "LRETURN is a return instruction",
            new BytecodeInstruction(Opcodes.LRETURN).isReturn(),
            Matchers.is(true)
        );
    }

    @Test
    void recognizesReferenceReturnAsReturn() {
        MatcherAssert.assertThat(
            "ARETURN is a return instruction",
            new BytecodeInstruction(Opcodes.ARETURN).isReturn(),
            Matchers.is(true)
        );
    }

    @Test
    void doesNotRecognizeGotoAsReturn() {
        MatcherAssert.assertThat(
            "GOTO is not a return instruction",
            new BytecodeInstruction(Opcodes.GOTO, new BytecodeLabel("x")).isReturn(),
            Matchers.is(false)
        );
    }

    @Test
    void recognizesIntLoadAsVarInstruction() {
        MatcherAssert.assertThat(
            "ILOAD is a variable instruction",
            new BytecodeInstruction(Opcodes.ILOAD, 2).isVarInstruction(),
            Matchers.is(true)
        );
    }

    @Test
    void recognizesRetAsVarInstruction() {
        MatcherAssert.assertThat(
            "RET is a variable instruction",
            new BytecodeInstruction(Opcodes.RET, 2).isVarInstruction(),
            Matchers.is(true)
        );
    }

    @Test
    void doesNotRecognizeNopAsVarInstruction() {
        MatcherAssert.assertThat(
            "NOP is not a variable instruction",
            new BytecodeInstruction(Opcodes.NOP).isVarInstruction(),
            Matchers.is(false)
        );
    }

    @Test
    void retrievesVarIndex() {
        MatcherAssert.assertThat(
            "The variable index of ILOAD is its first argument",
            new BytecodeInstruction(Opcodes.ILOAD, 2).varIndex(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void retrievesVarSizeForInt() {
        MatcherAssert.assertThat(
            "An int local variable occupies one slot",
            new BytecodeInstruction(Opcodes.ILOAD, 2).varSize(),
            Matchers.equalTo(1)
        );
    }

    @Test
    void retrievesVarSizeForLong() {
        MatcherAssert.assertThat(
            "A long local variable occupies two slots",
            new BytecodeInstruction(Opcodes.LLOAD, 2).varSize(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void retrievesVarSizeForDouble() {
        MatcherAssert.assertThat(
            "A double local variable occupies two slots",
            new BytecodeInstruction(Opcodes.DSTORE, 2).varSize(),
            Matchers.equalTo(2)
        );
    }

    @Test
    void throwsForVarIndexOfNonVarInstruction() {
        Assertions.assertThrows(
            IllegalStateException.class,
            () -> new BytecodeInstruction(Opcodes.NOP).varIndex(),
            "We expect that varIndex() is not applicable to a non-variable instruction"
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
