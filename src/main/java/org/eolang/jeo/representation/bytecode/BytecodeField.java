/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.bytecode;

import java.util.Objects;
import java.util.OptionalInt;
import org.eolang.jeo.representation.PrefixedName;
import org.eolang.jeo.representation.directives.DirectivesField;
import org.eolang.jeo.representation.directives.Format;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;

/**
 * Bytecode field.
 *
 * @since 0.2
 */
public final class BytecodeField {

    /**
     * Field name.
     */
    private final String name;

    /**
     * Descriptor.
     */
    private final String descriptor;

    /**
     * Signature.
     */
    private final String signature;

    /**
     * Set value.
     */
    private final Object value;

    /**
     * Access.
     */
    private final int access;

    /**
     * Annotations.
     */
    private final BytecodeAnnotations annotations;

    /**
     * Type annotations.
     */
    private final BytecodeTypeAnnotations types;

    /**
     * Custom field attributes.
     */
    private final BytecodeAttributes attributes;

    /**
     * Constructor.
     *
     * @param name Name
     * @param descr Descriptor
     * @param signature Signature
     * @param value Value
     * @param access Access
     */
    public BytecodeField(
        final String name,
        final String descr,
        final String signature,
        final Object value,
        final int access
    ) {
        this(name, descr, signature, value, access, new BytecodeAnnotations());
    }

    /**
     * Constructor.
     *
     * @param name Name
     * @param descriptor Descriptor
     * @param signature Signature
     * @param value Value
     * @param access Access
     * @param annotations Annotations
     */
    public BytecodeField(
        final String name,
        final String descriptor,
        final String signature,
        final Object value,
        final int access,
        final BytecodeAnnotations annotations
    ) {
        this(name, descriptor, signature, value, access, annotations, new BytecodeAttributes());
    }

    /**
     * Constructor.
     *
     * @param name Name
     * @param descriptor Descriptor
     * @param signature Signature
     * @param value Value
     * @param access Access
     * @param annotations Annotations
     * @param attributes Custom attributes
     */
    public BytecodeField(
        final String name,
        final String descriptor,
        final String signature,
        final Object value,
        final int access,
        final BytecodeAnnotations annotations,
        final BytecodeAttributes attributes
    ) {
        this(
            name,
            descriptor,
            signature,
            value,
            access,
            annotations,
            new BytecodeTypeAnnotations(),
            attributes
        );
    }

    /**
     * Constructor.
     *
     * @param name Name
     * @param descriptor Descriptor
     * @param signature Signature
     * @param value Value
     * @param access Access
     * @param annotations Annotations
     * @param types Type annotations
     * @param attributes Custom attributes
     */
    public BytecodeField(
        final String name,
        final String descriptor,
        final String signature,
        final Object value,
        final int access,
        final BytecodeAnnotations annotations,
        final BytecodeTypeAnnotations types,
        final BytecodeAttributes attributes
    ) {
        this.name = name;
        this.descriptor = descriptor;
        this.signature = signature;
        this.value = value;
        this.access = access;
        this.annotations = annotations;
        this.types = types;
        this.attributes = attributes;
    }

    /**
     * Write field to a class.
     *
     * @param visitor Visitor
     */
    public void write(final ClassVisitor visitor) {
        final FieldVisitor fvisitor = visitor.visitField(
            this.access,
            this.name,
            this.descriptor,
            this.signature,
            this.value
        );
        if (fvisitor != null) {
            this.annotations.annotations()
                .forEach(annotation -> annotation.write(fvisitor));
            this.types.write(fvisitor);
            this.attributes.write(fvisitor);
            fvisitor.visitEnd();
        }
    }

    /**
     * Convert to directives.
     *
     * @param format Format of the directives
     * @return Directives
     */
    public DirectivesField directives(final Format format) {
        final String xml = this.xmlName();
        return new DirectivesField(
            format,
            this.access,
            xml,
            this.descriptor,
            this.signature,
            this.value,
            this.annotations.directives(
                format, new PrefixedName("annotations-", xml).encode()
            ),
            this.types.directives(format),
            this.attributes.directives(
                format, new PrefixedName("attributes-", xml).encode()
            )
        );
    }

    @Override
    public boolean equals(final Object other) {
        final boolean result;
        if (this == other) {
            result = true;
        } else if (other instanceof BytecodeField) {
            final BytecodeField field = (BytecodeField) other;
            result = this.access == field.access
                && Objects.equals(this.name, field.name)
                && Objects.equals(this.descriptor, field.descriptor)
                && Objects.equals(this.signature, field.signature)
                && Objects.equals(this.value, field.value)
                && Objects.equals(this.annotations, field.annotations)
                && Objects.equals(this.types, field.types)
                && Objects.equals(this.attributes, field.attributes);
        } else {
            result = false;
        }
        return result;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            this.name, this.descriptor, this.signature, this.value, this.access, this.annotations,
            this.types, this.attributes
        );
    }

    @Override
    public String toString() {
        return String.format(
            "BytecodeField(name=%s, descriptor=%s, signature=%s, value=%s, access=%d, annotations=%s, types=%s, attributes=%s)",
            this.name, this.descriptor, this.signature, this.value, this.access, this.annotations,
            this.types, this.attributes
        );
    }

    private String xmlName() {
        final OptionalInt illegal = this.name.codePoints().filter(
            code -> code < ' ' && code != '\t' && code != '\n' && code != '\r'
        ).findFirst();
        if (illegal.isPresent()) {
            throw new IllegalArgumentException(
                String.format(
                    "Field '%s' has the character U+%04X in its name, which XML 1.0 doesn't allow",
                    this.name,
                    illegal.getAsInt()
                )
            );
        }
        return this.name;
    }
}
