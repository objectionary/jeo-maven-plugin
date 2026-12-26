/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.bytecode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.eolang.jeo.representation.ClassName;
import org.eolang.jeo.representation.directives.DirectivesClass;
import org.eolang.jeo.representation.directives.Format;
import org.objectweb.asm.Opcodes;

/**
 * Bytecode representation of a Java class.
 *
 * <p>This class represents a Java class in bytecode form, containing methods, fields, annotations,
 * attributes, and class properties. It provides functionality for building bytecode classes
 * programmatically and converting them to various formats.</p>
 *
 * @since 0.1.0
 */
@SuppressWarnings("PMD.TooManyMethods")
public final class BytecodeClass {

    /**
     * Class name.
     */
    private final ClassName name;

    /**
     * Methods.
     */
    private final List<BytecodeMethod> cmethods;

    /**
     * Fields.
     */
    private final List<BytecodeField> fields;

    /**
     * Annotations.
     */
    private final BytecodeAnnotations annotations;

    /**
     * Type annotations.
     */
    private final BytecodeTypeAnnotations types;

    /**
     * Attributes.
     */
    private final BytecodeAttributes attributes;

    /**
     * Class properties (access, signature, supername, interfaces).
     */
    private final BytecodeClassProperties props;

    /**
     * Default constructor.
     * Creates a simple class with default settings.
     */
    public BytecodeClass() {
        this("Simple");
    }

    /**
     * Constructor.
     *
     * @param name The class name
     */
    public BytecodeClass(final String name) {
        this(name, Opcodes.ACC_PUBLIC);
    }

    /**
     * Constructor.
     *
     * @param name The class name
     * @param access The access modifiers
     */
    public BytecodeClass(final String name, final int access) {
        this(name, new BytecodeClassProperties(access));
    }

    /**
     * Constructor.
     *
     * @param name The class name
     * @param properties The class properties
     */
    public BytecodeClass(
        final String name,
        final BytecodeClassProperties properties
    ) {
        this(name, new ArrayList<>(0), properties);
    }

    /**
     * Constructor.
     *
     * @param name The class name
     * @param methods The class methods
     * @param properties The class properties
     */
    public BytecodeClass(
        final String name,
        final List<BytecodeMethod> methods,
        final BytecodeClassProperties properties
    ) {
        this(
            new ClassName(name),
            methods,
            new ArrayList<>(0),
            new BytecodeAnnotations(),
            new BytecodeAttributes(),
            properties
        );
    }

    /**
     * Constructor.
     *
     * @param name The class name
     * @param methods The class methods
     * @param fields The class fields
     * @param annotations The class annotations
     * @param attributes The class attributes
     * @param props The class properties
     */
    public BytecodeClass(
        final ClassName name,
        final List<BytecodeMethod> methods,
        final List<BytecodeField> fields,
        final BytecodeAnnotations annotations,
        final BytecodeAttributes attributes,
        final BytecodeClassProperties props
    ) {
        this(
            name,
            methods,
            fields,
            annotations,
            new BytecodeTypeAnnotations(),
            attributes,
            props
        );
    }

    /**
     * Constructor.
     *
     * @param name The class name
     * @param methods The class methods
     * @param fields The class fields
     * @param annotations The class annotations
     * @param types The class type annotations
     * @param attributes The class attributes
     * @param props The class properties
     */
    public BytecodeClass(
        final ClassName name,
        final List<BytecodeMethod> methods,
        final List<BytecodeField> fields,
        final BytecodeAnnotations annotations,
        final BytecodeTypeAnnotations types,
        final BytecodeAttributes attributes,
        final BytecodeClassProperties props
    ) {
        this.name = name;
        this.cmethods = methods;
        this.fields = fields;
        this.annotations = annotations;
        this.types = types;
        this.attributes = attributes;
        this.props = props;
    }

    /**
     * Class name.
     *
     * @return Name
     */
    public ClassName name() {
        return this.name;
    }

    /**
     * Add constructor to the class.
     *
     * @param modifiers The constructor access modifiers
     * @return The method builder for chaining
     */
    public BytecodeMethodBuilder withConstructor(final int... modifiers) {
        return this.withConstructor("()V", modifiers);
    }

    /**
     * Add method to the class.
     *
     * @param properties The method properties
     * @return The method builder for chaining
     */
    public BytecodeMethodBuilder withMethod(final BytecodeMethodProperties properties) {
        return this.withMethod(properties, new BytecodeMaxs());
    }

    /**
     * Add method to the class.
     *
     * @param properties The method properties
     * @param maxs The method stack/locals maxs
     * @return The method builder for chaining
     */
    public BytecodeMethodBuilder withMethod(
        final BytecodeMethodProperties properties, final BytecodeMaxs maxs
    ) {
        return this.withMethod(new BytecodeMethod(properties, maxs));
    }

    /**
     * Add constructor.
     *
     * @param descriptor Constructor descriptor
     * @param modifiers Constructor modifiers
     * @return This object
     */
    public BytecodeMethodBuilder withConstructor(final String descriptor, final int... modifiers) {
        return this.withMethod("<init>", descriptor, modifiers);
    }

    /**
     * Add field.
     *
     * @param fname Field name
     * @return This object
     */
    public BytecodeClass withField(final String fname) {
        this.withField(
            fname,
            "Ljava/lang/String;",
            null,
            "bar",
            Opcodes.ACC_PUBLIC
        );
        return this;
    }

    /**
     * Add method.
     *
     * @param mname Method name
     * @param descriptor Method descriptor
     * @param modifiers Access modifiers
     * @return This object
     */
    public BytecodeMethodBuilder withMethod(
        final String mname, final String descriptor, final int... modifiers
    ) {
        return this.withMethod(new BytecodeMethod(mname, descriptor, modifiers));
    }

    /**
     * Hello world bytecode.
     *
     * @return The same class with the hello world method
     */
    public BytecodeClass helloWorldMethod() {
        return this.withMethod(
            new BytecodeMethodProperties(
                "main",
                "([Ljava/lang/String;)V",
                Opcodes.ACC_PUBLIC,
                Opcodes.ACC_STATIC
                )
            )
            .label()
            .opcode(Opcodes.GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;")
            .opcode(Opcodes.LDC, "Hello, world!").opcode(
                Opcodes.INVOKEVIRTUAL,
                "java/io/PrintStream",
                "println",
                "(Ljava/lang/String;)V",
                false
            )
            .label()
            .opcode(Opcodes.RETURN)
            .up();
    }

    /**
     * Properties.
     *
     * @return Class properties
     */
    public BytecodeClassProperties properties() {
        return this.props;
    }

    /**
     * Retrieve class methods.
     *
     * @return Class methods
     */
    public List<BytecodeMethod> methods() {
        return Collections.unmodifiableList(this.cmethods);
    }

    /**
     * Without methods.
     *
     * @return The same class without methods
     */
    public BytecodeClass withoutMethods() {
        this.cmethods.clear();
        return this;
    }

    /**
     * Convert to directives.
     *
     * @return Directives
     */
    public DirectivesClass directives() {
        return this.directives(new Format());
    }

    /**
     * Convert to directives.
     *
     * @param format Format of the directives
     * @return Directives
     */
    public DirectivesClass directives(final Format format) {
        return new DirectivesClass(
            format,
            this.name(),
            this.props.directives(format, this.name()),
            this.fields.stream().map(f -> f.directives(format)).collect(Collectors.toList()),
            this.cmethods.stream()
                .map(method -> method.directives(this.mnumber(method), format))
                .collect(Collectors.toList()),
            this.props.signature(),
            this.annotations.directives(format),
            this.types.directives(format),
            this.attributes.directives(format, "attributes")
        );
    }

    @Override
    public boolean equals(final Object other) {
        final boolean result;
        if (this == other) {
            result = true;
        } else if (other instanceof BytecodeClass) {
            final BytecodeClass clazz = (BytecodeClass) other;
            result = Objects.equals(this.name, clazz.name)
                && Objects.equals(this.cmethods, clazz.cmethods)
                && Objects.equals(this.fields, clazz.fields)
                && Objects.equals(this.annotations, clazz.annotations)
                && Objects.equals(this.types, clazz.types)
                && Objects.equals(this.attributes, clazz.attributes)
                && Objects.equals(this.props, clazz.props);
        } else {
            result = false;
        }
        return result;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            this.name, this.cmethods, this.fields, this.annotations,
            this.types, this.attributes, this.props
        );
    }

    @Override
    public String toString() {
        return String.format(
            "BytecodeClass(name=%s, cmethods=%s, fields=%s, annotations=%s, types=%s, attributes=%s, props=%s)",
            this.name, this.cmethods, this.fields, this.annotations,
            this.types, this.attributes, this.props
        );
    }

    /**
     * Constructor.
     *
     * @param visitor Writer
     */
    void writeTo(final CustomClassWriter visitor) {
        try {
            visitor.visit(
                this.props.version(),
                this.props.access(),
                this.name().full(),
                this.props.signature(),
                this.supername(),
                this.props.interfaces()
            );
            this.cmethods.forEach(method -> method.register(visitor));
            this.annotations.write(visitor);
            this.types.write(visitor);
            this.fields.forEach(field -> field.write(visitor));
            this.cmethods.forEach(method -> method.write(visitor));
            this.attributes.write(visitor);
            visitor.visitEnd();
        } catch (final IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                String.format("Can't create bytecode for the class '%s' ", this.name),
                exception
            );
        } catch (final IllegalStateException exception) {
            throw new IllegalStateException(
                String.format(
                    "Bytecode creation for the '%s' class is not possible due to unmet preconditions.",
                    this.name.full()
                ),
                exception
            );
        }
    }

    private String supername() {
        final String result;
        if ("module-info".equals(this.name.full()) || "java/lang/Object".equals(this.name.full())) {
            result = null;
        } else {
            result = this.props.supername();
        }
        return result;
    }

    private int mnumber(final BytecodeMethod method) {
        final Set<String> taken = this.methods().stream()
            .map(BytecodeMethod::name)
            .collect(Collectors.toSet());
        final int position = this.methods().stream()
            .filter(m -> m.name().equals(method.name()))
            .collect(Collectors.toList())
            .indexOf(method);
        int number = 0;
        for (int step = 0; step <= position; ++step) {
            ++number;
            while (number > 1
                && taken.contains(String.format("%s-%d", method.name(), number))) {
                ++number;
            }
        }
        return number;
    }

    private BytecodeMethodBuilder withMethod(final BytecodeMethod method) {
        this.cmethods.add(method);
        return new BytecodeMethodBuilder(this, method);
    }

    private BytecodeField withField(
        final String fname,
        final String descriptor,
        final String signature,
        final Object value,
        final int... modifiers
    ) {
        int access = 0;
        for (final int modifier : modifiers) {
            access |= modifier;
        }
        final BytecodeField field = new BytecodeField(fname, descriptor, signature, value, access);
        this.fields.add(field);
        return field;
    }
}
