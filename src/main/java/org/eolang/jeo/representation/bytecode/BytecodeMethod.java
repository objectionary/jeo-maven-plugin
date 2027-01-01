/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.bytecode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.eolang.jeo.representation.MethodName;
import org.eolang.jeo.representation.NumberedName;
import org.eolang.jeo.representation.asm.AsmLabels;
import org.eolang.jeo.representation.directives.DirectivesMethod;
import org.eolang.jeo.representation.directives.Format;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Bytecode method.
 *
 * @since 0.1.0
 */
public final class BytecodeMethod {

    /**
     * Try-catch blocks.
     */
    private final List<BytecodeEntry> tryblocks;

    /**
     * Method Instructions.
     */
    private final List<BytecodeEntry> entries;

    /**
     * Method annotations.
     */
    private final BytecodeAnnotations annotations;

    /**
     * Method type annotations.
     */
    private final BytecodeTypeAnnotations types;

    /**
     * Method properties.
     */
    private final BytecodeMethodProperties properties;

    /**
     * Default value.
     */
    private final List<BytecodeDefaultValue> defvalues;

    /**
     * Max stack and locals.
     */
    private final BytecodeMaxs maxs;

    /**
     * Bytecode method attributes.
     */
    private final BytecodeAttributes attributes;

    /**
     * Constructor for tests.
     */
    public BytecodeMethod() {
        this("foo");
    }

    /**
     * Constructor.
     *
     * @param name Method name
     */
    public BytecodeMethod(final String name) {
        this(name, "()V", Opcodes.ACC_PUBLIC);
    }

    /**
     * Constructor.
     *
     * @param instructions Method instructions
     */
    public BytecodeMethod(final BytecodeEntry... instructions) {
        this(
            new ArrayList<>(0),
            Arrays.asList(instructions),
            new BytecodeAnnotations(),
            new BytecodeMethodProperties("foo", "()V", "", Opcodes.ACC_PUBLIC),
            new ArrayList<>(0),
            new BytecodeMaxs(),
            new BytecodeAttributes()
        );
    }

    /**
     * Constructor.
     *
     * @param name Method name
     * @param annotations Method annotations
     */
    public BytecodeMethod(final String name, final BytecodeAnnotations annotations) {
        this(
            new ArrayList<>(0),
            new ArrayList<>(0),
            annotations,
            new BytecodeMethodProperties(name, "()V", "", Opcodes.ACC_PUBLIC),
            new ArrayList<>(0),
            new BytecodeMaxs(),
            new BytecodeAttributes()
        );
    }

    /**
     * Constructor.
     *
     * @param name Method name
     * @param maxs Max stack and locals
     */
    public BytecodeMethod(final String name, final BytecodeMaxs maxs) {
        this(new BytecodeMethodProperties(name, "()V", "", 1), maxs);
    }

    /**
     * Constructor.
     *
     * @param name Method name
     * @param descriptor Method descriptor
     * @param modifiers Method modifiers
     */
    BytecodeMethod(final String name, final String descriptor, final int... modifiers) {
        this(new BytecodeMethodProperties(name, descriptor, "", modifiers));
    }

    /**
     * Constructor.
     *
     * @param properties Method properties
     */
    BytecodeMethod(final BytecodeMethodProperties properties) {
        this(properties, new BytecodeMaxs());
    }

    /**
     * Constructor.
     *
     * @param properties Method properties
     * @param maxs Max stack and locals
     */
    public BytecodeMethod(
        final BytecodeMethodProperties properties,
        final BytecodeMaxs maxs
    ) {
        this(
            new ArrayList<>(0),
            new ArrayList<>(0),
            new BytecodeAnnotations(),
            properties,
            new ArrayList<>(0),
            maxs,
            new BytecodeAttributes()
        );
    }

    /**
     * Constructor.
     *
     * @param tryblocks Try-catch blocks
     * @param instructions Method instructions
     * @param annotations Method annotations
     * @param properties Method properties
     * @param defvalues Default values
     * @param maxs Max stack and locals
     * @param attributes Method attributes
     */
    public BytecodeMethod(
        final List<BytecodeEntry> tryblocks,
        final List<BytecodeEntry> instructions,
        final BytecodeAnnotations annotations,
        final BytecodeMethodProperties properties,
        final List<BytecodeDefaultValue> defvalues,
        final BytecodeMaxs maxs,
        final BytecodeAttributes attributes
    ) {
        this(
            tryblocks,
            instructions,
            annotations,
            new BytecodeTypeAnnotations(),
            properties,
            defvalues,
            maxs,
            attributes
        );
    }

    /**
     * Constructor.
     *
     * @param tryblocks Try-catch blocks
     * @param instructions Method instructions
     * @param annotations Method annotations
     * @param types Method type annotations
     * @param properties Method properties
     * @param defvalues Default values
     * @param maxs Max stack and locals
     * @param attributes Method attributes
     */
    public BytecodeMethod(
        final List<BytecodeEntry> tryblocks,
        final List<BytecodeEntry> instructions,
        final BytecodeAnnotations annotations,
        final BytecodeTypeAnnotations types,
        final BytecodeMethodProperties properties,
        final List<BytecodeDefaultValue> defvalues,
        final BytecodeMaxs maxs,
        final BytecodeAttributes attributes
    ) {
        this.tryblocks = tryblocks;
        this.entries = instructions;
        this.annotations = annotations;
        this.types = types;
        this.properties = properties;
        this.defvalues = defvalues;
        this.maxs = maxs;
        this.attributes = attributes;
    }

    /**
     * Similar method without maxs.
     *
     * @return Method without maxs
     */
    public BytecodeMethod withoutMaxs() {
        return new BytecodeMethod(
            this.tryblocks,
            this.entries,
            this.annotations,
            this.types,
            this.properties,
            this.defvalues,
            new BytecodeMaxs(),
            this.attributes
        );
    }

    /**
     * Add label.
     *
     * @param label Label
     * @return This object
     */
    public BytecodeMethod label(final String label) {
        return this.entry(new BytecodeLabel(label));
    }

    /**
     * Add try-catch block.
     *
     * @param entry Try-catch block
     * @return This object
     */
    public BytecodeMethod trycatch(final BytecodeEntry entry) {
        this.tryblocks.add(entry);
        return this;
    }

    /**
     * Add some bytecode entry.
     *
     * @param entry Entry
     * @return This object
     */
    public BytecodeMethod entry(final BytecodeEntry entry) {
        this.entries.add(entry);
        return this;
    }

    /**
     * Add default value.
     *
     * @param defvalue Default value
     * @return This object
     */
    public BytecodeMethod defvalue(final BytecodeDefaultValue defvalue) {
        this.defvalues.add(defvalue);
        return this;
    }

    /**
     * Method name.
     *
     * @return Method name
     */
    public String name() {
        return this.properties.name();
    }

    /**
     * Method instructions.
     *
     * @return Instructions
     */
    public List<BytecodeEntry> instructions() {
        return Collections.unmodifiableList(this.entries);
    }

    /**
     * Generate directives.
     * Since EO can't have overloaded methods, we need to add suffix to their names.
     * This suffix is a number of the method.
     * For example, if we have two methods with the same name, say 'foo',
     * then we add suffixes to their names:
     * foo and foo-2.
     * That is why we need to pass method number to this method.
     *
     * @param number Method number
     * @return Directives
     */
    public DirectivesMethod directives(final int number) {
        return this.directives(number, new Format());
    }

    /**
     * Generate directives.
     * Since EO can't have overloaded methods, we need to add suffix to their names.
     * This suffix is a number of the method.
     * For example, if we have two methods with the same name, say 'foo',
     * then we add suffixes to their names:
     * foo and foo-2.
     * That is why we need to pass method number to this method.
     *
     * @param number Method number
     * @param format Format of directives
     * @return Directives
     */
    public DirectivesMethod directives(final int number, final Format format) {
        final AtomicInteger ecounter = new AtomicInteger(0);
        final AtomicInteger tcounter = new AtomicInteger(0);
        return new DirectivesMethod(
            format,
            new NumberedName(
                number,
                new MethodName(this.properties.name()).xmir()
            ),
            this.properties.directives(this.maxs, format),
            this.entries.stream().map(e -> e.directives(ecounter.getAndIncrement(), format))
                .collect(Collectors.toList()),
            this.tryblocks.stream().map(e -> e.directives(tcounter.getAndIncrement(), format))
                .collect(Collectors.toList()),
            this.annotations.directives(format),
            this.types.directives(format),
            this.defvalues.stream()
                .map(v -> v.directives(format))
                .collect(Collectors.toList()),
            this.attributes.directives(format, "local-variable-table")
        );
    }

    @Override
    public boolean equals(final Object other) {
        final boolean result;
        if (this == other) {
            result = true;
        } else if (other instanceof BytecodeMethod) {
            final BytecodeMethod method = (BytecodeMethod) other;
            result = Objects.equals(this.tryblocks, method.tryblocks)
                && Objects.equals(this.entries, method.entries)
                && Objects.equals(this.annotations, method.annotations)
                && Objects.equals(this.types, method.types)
                && Objects.equals(this.properties, method.properties)
                && Objects.equals(this.defvalues, method.defvalues)
                && Objects.equals(this.maxs, method.maxs)
                && Objects.equals(this.attributes, method.attributes);
        } else {
            result = false;
        }
        return result;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            this.tryblocks, this.entries, this.annotations, this.types, this.properties,
            this.defvalues, this.maxs, this.attributes
        );
    }

    @Override
    public String toString() {
        return String.format(
            "BytecodeMethod(tryblocks=%s, entries=%s, annotations=%s, types=%s, properties=%s, defvalues=%s, maxs=%s, attributes=%s)",
            this.tryblocks, this.entries, this.annotations, this.types, this.properties,
            this.defvalues, this.maxs, this.attributes
        );
    }

    /**
     * Put the constants loaded by ldc instructions into the constant pool.
     *
     * @param writer Class writer
     */
    void register(final CustomClassWriter writer) {
        this.entries.stream()
            .filter(BytecodeInstruction.class::isInstance)
            .map(BytecodeInstruction.class::cast)
            .forEach(instruction -> instruction.register(writer));
    }

    /**
     * Generate directives.
     *
     * @return Directives
     */
    DirectivesMethod directives() {
        return this.directives(1);
    }

    /**
     * Generate bytecode.
     *
     * @param visitor Visitor
     * @todo #1811:60min Refuse a method that is neither abstract nor native without instructions.
     *  The JVM requires exactly one Code attribute for such a method, so writing it without
     *  a body produces a class that does not load. The check is not here yet, because many
     *  tests build classes with empty non-abstract methods, like
     *  {@code new BytecodeMethod("foo")}, and write them. Those tests should get a body, such
     *  as a single RETURN, and then the check can be added next to the one for abstract and
     *  native methods, with its own test.
     */
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    void write(final CustomClassWriter visitor) {
        try {
            final MethodVisitor mvisitor = this.properties.writeMethod(
                visitor,
                this.maxs.compute()
            );
            this.annotations.write(mvisitor);
            this.types.write(mvisitor);
            this.defvalues.forEach(defvalue -> defvalue.writeTo(mvisitor));
            final AsmLabels all = new AsmLabels();
            if (this.properties.isBodiless() && !this.entries.isEmpty()) {
                throw new IllegalStateException(
                    String.format(
                        "Method %s is abstract or native, so it must have no instructions, while %d found",
                        this.properties,
                        this.entries.size()
                    )
                );
            }
            if (!this.properties.isBodiless()) {
                mvisitor.visitCode();
                this.tryblocks.forEach(block -> block.writeTo(mvisitor, all));
                this.entries.forEach(instruction -> instruction.writeTo(mvisitor, all));
                this.writeMaxs(mvisitor);
            }
            this.attributes.write(mvisitor, all);
            this.entries.stream()
                .filter(BytecodeLabel.class::isInstance)
                .map(BytecodeLabel.class::cast)
                .forEach(label -> label.writeVariableScopes(mvisitor, all));
            mvisitor.visitEnd();
        } catch (final NegativeArraySizeException exception) {
            throw new IllegalStateException(
                String.format(
                    "Failed to write method %s",
                    this.properties
                ),
                exception
            );
        } catch (final UnrecognizedOpcode exception) {
            throw new IllegalStateException(
                String.format(
                    "Failed to write method %s, because some of the opcodes are not recognized",
                    this.properties
                ),
                exception
            );
        } catch (final ClassFormatError format) {
            throw new IllegalStateException(
                String.format(
                    "Failed to generate bytecode method %s due to class format error,",
                    this.properties
                ),
                format
            );
            // @checkstyle IllegalCatchCheck (1 line)
        } catch (final Exception exception) {
            throw new IllegalStateException(
                String.format(
                    "Failed to generate bytecode method %s due to unexpected exception",
                    this.properties
                ),
                exception
            );
        }
    }

    /**
     * Feed the maxs of this method to the visitor.
     *
     * <p>When the method has no maxs in XMIR, its method visitor was created
     * in {@code COMPUTE_ALL_FRAMES} mode by {@link CustomClassWriter}. In this
     * mode ASM recomputes both maxs and StackMap frames itself and ignores the
     * arguments of {@link MethodVisitor#visitMaxs(int, int)}. That is why we do
     * not compute maxs here: they would be calculated and then thrown away.</p>
     *
     * @param mvisitor Visitor
     */
    void writeMaxs(final MethodVisitor mvisitor) {
        if (this.maxs.compute()) {
            mvisitor.visitMaxs(0, 0);
        } else {
            mvisitor.visitMaxs(this.maxs.stack(), this.maxs.locals());
        }
    }

    /**
     * Compute maxs.
     *
     * @return Maxs
     */
    BytecodeMaxs computeMaxs() {
        return new BytecodeMaxs(this.computeStack(), this.computeLocals());
    }

    /**
     * Current maxs.
     *
     * @return Maxs
     */
    BytecodeMaxs currentMaxs() {
        return this.maxs;
    }

    /**
     * Add instruction.
     *
     * @param opcode Opcode
     * @param args Arguments
     * @return This object
     */
    BytecodeMethod opcode(final int opcode, final Object... args) {
        return this.entry(new BytecodeInstruction(opcode, args));
    }

    /**
     * Prints instructions in human-readable format.
     *
     * @return Instructions view in human-readable format
     */
    String instructionsView() {
        return this.entries.stream()
            .map(BytecodeEntry::view)
            .collect(Collectors.joining(System.lineSeparator()));
    }

    private int computeStack() {
        return new MaxStack(
            this.entries,
            this.tryblocks.stream()
                .filter(BytecodeTryCatchBlock.class::isInstance)
                .map(BytecodeTryCatchBlock.class::cast)
                .collect(Collectors.toList())
        ).value();
    }

    private int computeLocals() {
        return new MaxLocals(
            this.properties,
            this.entries,
            this.tryblocks.stream()
                .filter(BytecodeTryCatchBlock.class::isInstance)
                .map(BytecodeTryCatchBlock.class::cast)
                .collect(Collectors.toList())
        ).value();
    }
}
