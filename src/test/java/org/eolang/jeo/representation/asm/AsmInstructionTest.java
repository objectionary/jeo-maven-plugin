/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.asm;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import org.eolang.jeo.representation.bytecode.BytecodeFrame;
import org.eolang.jeo.representation.bytecode.BytecodeInstruction;
import org.eolang.jeo.representation.bytecode.BytecodeLabel;
import org.eolang.jeo.representation.bytecode.BytecodeLine;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MultiANewArrayInsnNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Test cases for {@link AsmInstruction}.
 *
 * @since 0.6
 */
@SuppressWarnings({"PMD.TooManyMethods", "PMD.AvoidDuplicateLiterals"})
final class AsmInstructionTest {

    @Test
    void convertsPlainInstruction() {
        MatcherAssert.assertThat(
            "We expect that a plain instruction is converted to a bytecode instruction",
            new AsmInstruction(new InsnNode(Opcodes.NOP)).bytecode(),
            Matchers.equalTo(new BytecodeInstruction(Opcodes.NOP))
        );
    }

    @Test
    void convertsIntInstruction() {
        MatcherAssert.assertThat(
            "We expect that an int instruction is converted with its operand",
            new AsmInstruction(new IntInsnNode(Opcodes.BIPUSH, 5)).bytecode(),
            Matchers.equalTo(new BytecodeInstruction(Opcodes.BIPUSH, 5))
        );
    }

    @Test
    void convertsVarInstruction() {
        MatcherAssert.assertThat(
            "We expect that a var instruction is converted with its index",
            new AsmInstruction(new VarInsnNode(Opcodes.ILOAD, 2)).bytecode(),
            Matchers.equalTo(new BytecodeInstruction(Opcodes.ILOAD, 2))
        );
    }

    @Test
    void convertsTypeInstruction() {
        MatcherAssert.assertThat(
            "We expect that a type instruction is converted with its descriptor",
            new AsmInstruction(new TypeInsnNode(Opcodes.NEW, "java/lang/String")).bytecode(),
            Matchers.equalTo(new BytecodeInstruction(Opcodes.NEW, "java/lang/String"))
        );
    }

    @Test
    void convertsFieldInstruction() {
        MatcherAssert.assertThat(
            "We expect that a field instruction is converted with owner, name and descriptor",
            new AsmInstruction(
                new FieldInsnNode(Opcodes.GETFIELD, "owner", "name", "I")
            ).bytecode(),
            Matchers.equalTo(new BytecodeInstruction(Opcodes.GETFIELD, "owner", "name", "I"))
        );
    }

    @Test
    void convertsMethodInstruction() {
        MatcherAssert.assertThat(
            "We expect that a method instruction is converted with owner, name, descriptor and itf",
            new AsmInstruction(
                new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "owner", "name", "()V", false)
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeInstruction(Opcodes.INVOKEVIRTUAL, "owner", "name", "()V", false)
            )
        );
    }

    @Test
    void convertsInvokeDynamicInstruction() {
        final Handle bsm = new Handle(Opcodes.H_INVOKESTATIC, "owner", "bsm", "()V", false);
        MatcherAssert.assertThat(
            "We expect that an invokedynamic instruction is converted with name, descriptor, bootstrap method and arguments",
            new AsmInstruction(
                new InvokeDynamicInsnNode("name", "()V", bsm, 42, "argument")
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeInstruction(Opcodes.INVOKEDYNAMIC, "name", "()V", bsm, 42, "argument")
            )
        );
    }

    @Test
    void convertsJumpInstruction() {
        MatcherAssert.assertThat(
            "We expect that a jump instruction is converted with the identifier of its target label",
            new AsmInstruction(
                new JumpInsnNode(Opcodes.GOTO, new LabelNode())
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeInstruction(Opcodes.GOTO, new BytecodeLabel("L0"))
            )
        );
    }

    @Test
    void convertsLabel() {
        MatcherAssert.assertThat(
            "We expect that a label node is converted to a bytecode label with the first identifier",
            new AsmInstruction(new LabelNode()).bytecode(),
            Matchers.equalTo(new BytecodeLabel("L0"))
        );
    }

    @Test
    void convertsLdcInstruction() {
        MatcherAssert.assertThat(
            "We expect that an LDC instruction is converted with its constant",
            new AsmInstruction(new LdcInsnNode("constant")).bytecode(),
            Matchers.equalTo(new BytecodeInstruction(Opcodes.LDC, "constant"))
        );
    }

    @Test
    void convertsIincInstruction() {
        MatcherAssert.assertThat(
            "We expect that an IINC instruction is converted with its index and increment",
            new AsmInstruction(new IincInsnNode(1, 2)).bytecode(),
            Matchers.equalTo(new BytecodeInstruction(Opcodes.IINC, 1, 2))
        );
    }

    @Test
    void convertsTableSwitchInstruction() {
        final LabelNode dflt = new LabelNode();
        final LabelNode first = new LabelNode();
        MatcherAssert.assertThat(
            "We expect that a table switch instruction is converted with min, max and label identifiers",
            new AsmInstruction(
                new TableSwitchInsnNode(0, 1, dflt, first)
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeInstruction(
                    Opcodes.TABLESWITCH,
                    0,
                    1,
                    new BytecodeLabel("L0"),
                    new BytecodeLabel("L1")
                )
            )
        );
    }

    @Test
    void convertsLookupSwitchInstruction() {
        final LabelNode dflt = new LabelNode();
        final LabelNode first = new LabelNode();
        final LabelNode second = new LabelNode();
        MatcherAssert.assertThat(
            "We expect that a lookup switch instruction is converted with the default label, keys and labels",
            new AsmInstruction(
                new LookupSwitchInsnNode(dflt, new int[] {1, 2}, new LabelNode[] {first, second})
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeInstruction(
                    Opcodes.LOOKUPSWITCH,
                    new BytecodeLabel("L0"),
                    1,
                    2,
                    new BytecodeLabel("L1"),
                    new BytecodeLabel("L2")
                )
            )
        );
    }

    @Test
    void convertsMultiANewArrayInstruction() {
        MatcherAssert.assertThat(
            "We expect that a multi array instruction is converted with its descriptor and dimensions",
            new AsmInstruction(new MultiANewArrayInsnNode("[[I", 2)).bytecode(),
            Matchers.equalTo(new BytecodeInstruction(Opcodes.MULTIANEWARRAY, "[[I", 2))
        );
    }

    @Test
    void convertsFrame() {
        final LabelNode local = new LabelNode();
        MatcherAssert.assertThat(
            "We expect that a frame is converted with its locals and stack, where label nodes are replaced by identifiers",
            new AsmInstruction(
                new FrameNode(
                    Opcodes.F_NEW,
                    2,
                    new Object[] {Opcodes.INTEGER, local},
                    1,
                    new Object[] {Opcodes.INTEGER}
                )
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeFrame(
                    Opcodes.F_NEW,
                    Arrays.asList(Opcodes.INTEGER, new BytecodeLabel("L0")),
                    Collections.singletonList(Opcodes.INTEGER)
                )
            )
        );
    }

    @Test
    void convertsLine() {
        MatcherAssert.assertThat(
            "We expect that a line number is converted with its number and the identifier of its start label",
            new AsmInstruction(
                new LineNumberNode(10, new LabelNode())
            ).bytecode(),
            Matchers.equalTo(
                new BytecodeLine(10, new BytecodeLabel("L0"))
            )
        );
    }

    @Test
    void throwsForUnknownInstructionType() {
        final AbstractInsnNode unknown = new AbstractInsnNode(Opcodes.NOP) {
            @Override
            public int getType() {
                return -1;
            }

            @Override
            public AbstractInsnNode clone(
                final Map<LabelNode, LabelNode> labels
            ) {
                throw new UnsupportedOperationException("Cloning is not supported");
            }

            @Override
            public void accept(final org.objectweb.asm.MethodVisitor visitor) {
                throw new UnsupportedOperationException("Visiting is not supported");
            }
        };
        MatcherAssert.assertThat(
            "We expect that an unknown instruction type cannot be converted",
            Assertions.assertThrows(
                IllegalStateException.class,
                () -> new AsmInstruction(unknown).bytecode()
            ).getMessage(),
            Matchers.containsString("Unknown instruction type")
        );
    }
}
