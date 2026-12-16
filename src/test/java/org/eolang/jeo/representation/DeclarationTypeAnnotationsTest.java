/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation;

import com.jcabi.matchers.XhtmlMatchers;
import com.jcabi.xml.XML;
import java.util.Collections;
import org.eolang.jeo.VerifiedBytecode;
import org.eolang.jeo.representation.bytecode.Bytecode;
import org.eolang.jeo.representation.bytecode.BytecodeAnnotations;
import org.eolang.jeo.representation.bytecode.BytecodeAttributes;
import org.eolang.jeo.representation.bytecode.BytecodeMaxs;
import org.eolang.jeo.representation.bytecode.BytecodeMethod;
import org.eolang.jeo.representation.bytecode.BytecodeMethodProperties;
import org.eolang.jeo.representation.bytecode.BytecodeTypeAnnotation;
import org.eolang.jeo.representation.bytecode.BytecodeTypeAnnotations;
import org.eolang.jeo.representation.directives.Format;
import org.eolang.jeo.representation.xmir.JcabiXmlDoc;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.TypeReference;

/**
 * Round-trip tests for declaration-level type annotations on classes, fields and methods.
 * Covers <a href="https://github.com/objectionary/jeo-maven-plugin/issues/1598">#1598</a>.
 *
 * @since 0.15.0
 */
final class DeclarationTypeAnnotationsTest {

    /**
     * Debug disassemble format.
     */
    private static final Format DEBUG = new Format(Format.MODE, "debug");

    /**
     * Runtime-visible type-use annotation descriptor.
     */
    private static final String MARKED = "Lexample/Marked;";

    /**
     * Runtime-invisible type-use annotation descriptor.
     */
    private static final String HIDDEN = "Lexample/Hidden;";

    @Test
    void keepsClassFieldAndMethodTypeAnnotationsInDebugMode() {
        final Bytecode original = new Bytecode(DeclarationTypeAnnotationsTest.annotatedClass());
        MatcherAssert.assertThat(
            "Declaration type annotations on classes, fields and methods must survive a debug round trip",
            new XmirRepresentation(
                new BytecodeRepresentation(original).toXmir(DeclarationTypeAnnotationsTest.DEBUG)
            ).toBytecode().toString(),
            Matchers.equalTo(original.toString())
        );
    }

    @Test
    void keepsClassFieldAndMethodTypeAnnotationsInShortMode() {
        final Bytecode original = new Bytecode(DeclarationTypeAnnotationsTest.annotatedClass());
        MatcherAssert.assertThat(
            "Declaration type annotations on classes, fields and methods must survive a short round trip",
            new XmirRepresentation(
                new BytecodeRepresentation(original).toXmir(new Format())
            ).toBytecode().toString(),
            Matchers.equalTo(original.toString())
        );
    }

    @Test
    void writesTypeAnnotationsUnderClassFieldAndMethod() {
        MatcherAssert.assertThat(
            "XMIR must carry type-annotations children under the annotated class, field and method",
            new BytecodeRepresentation(
                new Bytecode(DeclarationTypeAnnotationsTest.annotatedClass())
            ).toXmir(DeclarationTypeAnnotationsTest.DEBUG).toString(),
            XhtmlMatchers.hasXPaths(
                "//o[o[contains(@base, 'class')]]/o[@name='type-annotations']/o[starts-with(@name, 'type-annotation')]",
                "//o[o[contains(@base, 'field')]]/o[@name='type-annotations']/o[starts-with(@name, 'type-annotation')]",
                "//o[o[contains(@base, 'method')]]/o[@name='type-annotations']/o[starts-with(@name, 'type-annotation')]"
            )
        );
    }

    @Test
    void validatesXmirAndBytecodeWithDeclarationTypeAnnotations() {
        final XML xmir = new BytecodeRepresentation(
            new Bytecode(DeclarationTypeAnnotationsTest.annotatedClass())
        ).toXmir(DeclarationTypeAnnotationsTest.DEBUG);
        Assertions.assertDoesNotThrow(
            () -> {
                new JcabiXmlDoc(xmir).validate();
                new VerifiedBytecode(new XmirRepresentation(xmir).toBytecode().bytes()).verify();
            },
            "Annotated class must produce valid XMIR and verified bytecode"
        );
    }

    @Test
    void omitsEmptyTypeAnnotationsOnPlainClass() {
        MatcherAssert.assertThat(
            "Classes, fields and methods without type annotations must not emit empty type-annotations containers",
            new BytecodeRepresentation(
                new Bytecode(DeclarationTypeAnnotationsTest.plainClass())
            ).toXmir(DeclarationTypeAnnotationsTest.DEBUG).toString(),
            Matchers.not(XhtmlMatchers.hasXPath("//o[@name='type-annotations']"))
        );
    }

    @Test
    void keepsTypeAnnotationsWhenStrippingMaxs() {
        final BytecodeTypeAnnotations types = new BytecodeTypeAnnotations(
            new BytecodeTypeAnnotation(
                TypeReference.newTypeReference(TypeReference.METHOD_RETURN).getValue(),
                null,
                DeclarationTypeAnnotationsTest.MARKED,
                true,
                Collections.emptyList()
            )
        );
        final BytecodeMethodProperties props = new BytecodeMethodProperties(
            "foo", "()Ljava/lang/String;", "", Opcodes.ACC_PUBLIC
        );
        MatcherAssert.assertThat(
            "Stripping maxs from a method must keep its declaration type annotations",
            new BytecodeMethod(
                Collections.emptyList(),
                Collections.emptyList(),
                new BytecodeAnnotations(),
                types,
                props,
                Collections.emptyList(),
                new BytecodeMaxs(1, 2),
                new BytecodeAttributes()
            ).withoutMaxs(),
            Matchers.equalTo(
                new BytecodeMethod(
                    Collections.emptyList(),
                    Collections.emptyList(),
                    new BytecodeAnnotations(),
                    types,
                    props,
                    Collections.emptyList(),
                    new BytecodeMaxs(),
                    new BytecodeAttributes()
                )
            )
        );
    }

    private static byte[] annotatedClass() {
        final ClassWriter writer = new ClassWriter(0);
        writer.visit(
            Opcodes.V1_8,
            Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT,
            "example/Sample",
            "Ljava/util/ArrayList<Ljava/lang/String;>;Ljava/io/Serializable;",
            "java/util/ArrayList",
            new String[] {"java/io/Serializable"}
        );
        DeclarationTypeAnnotationsTest.annotateClass(writer);
        DeclarationTypeAnnotationsTest.annotateFields(writer);
        DeclarationTypeAnnotationsTest.annotateMethods(writer);
        writer.visitEnd();
        return writer.toByteArray();
    }

    private static void annotateClass(final ClassWriter writer) {
        final AnnotationVisitor supertype = writer.visitTypeAnnotation(
            TypeReference.newSuperTypeReference(-1).getValue(),
            null,
            DeclarationTypeAnnotationsTest.MARKED,
            true
        );
        supertype.visitEnd();
        final AnnotationVisitor arg = writer.visitTypeAnnotation(
            TypeReference.newSuperTypeReference(-1).getValue(),
            TypePath.fromString("0;"),
            DeclarationTypeAnnotationsTest.MARKED,
            true
        );
        arg.visit("value", "elem");
        arg.visitEnd();
        final AnnotationVisitor iface = writer.visitTypeAnnotation(
            TypeReference.newSuperTypeReference(0).getValue(),
            null,
            DeclarationTypeAnnotationsTest.HIDDEN,
            false
        );
        iface.visitEnd();
    }

    private static void annotateFields(final ClassWriter writer) {
        final FieldVisitor first = writer.visitField(
            Opcodes.ACC_PRIVATE, "field", "Ljava/lang/String;", null, null
        );
        first.visitTypeAnnotation(
            TypeReference.newTypeReference(TypeReference.FIELD).getValue(),
            null,
            DeclarationTypeAnnotationsTest.MARKED,
            true
        ).visitEnd();
        first.visitEnd();
        final FieldVisitor second = writer.visitField(
            Opcodes.ACC_PRIVATE,
            "items",
            "Ljava/util/List;",
            "Ljava/util/List<Ljava/lang/String;>;",
            null
        );
        second.visitTypeAnnotation(
            TypeReference.newTypeReference(TypeReference.FIELD).getValue(),
            TypePath.fromString("0;"),
            DeclarationTypeAnnotationsTest.HIDDEN,
            false
        ).visitEnd();
        second.visitEnd();
    }

    private static void annotateMethods(final ClassWriter writer) {
        final MethodVisitor concrete = writer.visitMethod(
            Opcodes.ACC_PUBLIC,
            "method",
            "(Ljava/lang/String;)Ljava/lang/String;",
            null,
            new String[] {"java/lang/Exception"}
        );
        concrete.visitTypeAnnotation(
            TypeReference.newTypeReference(TypeReference.METHOD_RETURN).getValue(),
            null,
            DeclarationTypeAnnotationsTest.MARKED,
            true
        ).visitEnd();
        concrete.visitTypeAnnotation(
            TypeReference.newFormalParameterReference(0).getValue(),
            null,
            DeclarationTypeAnnotationsTest.HIDDEN,
            false
        ).visitEnd();
        concrete.visitTypeAnnotation(
            TypeReference.newExceptionReference(0).getValue(),
            null,
            DeclarationTypeAnnotationsTest.MARKED,
            true
        ).visitEnd();
        concrete.visitCode();
        concrete.visitVarInsn(Opcodes.ALOAD, 1);
        concrete.visitInsn(Opcodes.ARETURN);
        concrete.visitMaxs(1, 2);
        concrete.visitEnd();
        final MethodVisitor abs = writer.visitMethod(
            Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT,
            "compute",
            "(Ljava/lang/String;)Ljava/lang/String;",
            null,
            null
        );
        abs.visitTypeAnnotation(
            TypeReference.newTypeReference(TypeReference.METHOD_RETURN).getValue(),
            null,
            DeclarationTypeAnnotationsTest.MARKED,
            true
        ).visitEnd();
        abs.visitTypeAnnotation(
            TypeReference.newFormalParameterReference(0).getValue(),
            null,
            DeclarationTypeAnnotationsTest.MARKED,
            true
        ).visitEnd();
        abs.visitEnd();
    }

    private static byte[] plainClass() {
        final ClassWriter writer = new ClassWriter(0);
        writer.visit(
            Opcodes.V1_8,
            Opcodes.ACC_PUBLIC,
            "example/Plain",
            null,
            "java/lang/Object",
            null
        );
        writer.visitField(Opcodes.ACC_PRIVATE, "value", "I", null, null).visitEnd();
        final MethodVisitor method = writer.visitMethod(
            Opcodes.ACC_PUBLIC, "get", "()I", null, null
        );
        method.visitCode();
        method.visitInsn(Opcodes.ICONST_0);
        method.visitInsn(Opcodes.IRETURN);
        method.visitMaxs(1, 1);
        method.visitEnd();
        writer.visitEnd();
        return writer.toByteArray();
    }
}
