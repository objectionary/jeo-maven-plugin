/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.bytecode;

import java.util.Arrays;
import java.util.Collections;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;

/**
 * Test cases for the branch and local-variable helpers of
 * {@link BytecodeInstruction}: {@code jumps()}, {@code isJump()},
 * {@code isIf()}, {@code isSwitch()}, {@code isReturn()},
 * {@code isVarInstruction()}, {@code varIndex()} and {@code varSize()}.
 *
 * @since 0.15.0
 */
final class BytecodeInstructionBranchesTest {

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
}
