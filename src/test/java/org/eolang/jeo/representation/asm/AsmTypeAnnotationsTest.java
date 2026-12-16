/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.asm;

import java.util.Collections;
import org.eolang.jeo.representation.bytecode.BytecodePlainAnnotationValue;
import org.eolang.jeo.representation.bytecode.BytecodeTypeAnnotation;
import org.eolang.jeo.representation.bytecode.BytecodeTypeAnnotations;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.TypeReference;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.RecordComponentNode;

/**
 * Test case for {@link AsmTypeAnnotations}.
 *
 * @since 0.15.0
 */
final class AsmTypeAnnotationsTest {

    @Test
    void mapsValuesOfTypeAnnotation() {
        final RecordComponentNode node = new RecordComponentNode(
            "name", "Ljava/lang/String;", null
        );
        final int ref = TypeReference.FIELD;
        final TypePath path = TypePath.fromString("*");
        final String desc = "Lorg/eolang/jeo/SomeAnnotation;";
        final boolean visible = true;
        final AnnotationVisitor visited = node.visitTypeAnnotation(
            new TypeReference(ref).getValue(),
            path,
            desc,
            visible
        );
        final String key = "key";
        final String value = "value";
        visited.visit(key, value);
        visited.visitEnd();
        MatcherAssert.assertThat(
            "We expect the type annotations to be converted to bytecode type annotations",
            new AsmTypeAnnotations(node).bytecode(),
            Matchers.equalTo(
                new BytecodeTypeAnnotations(
                    new BytecodeTypeAnnotation(
                        ref,
                        path,
                        desc,
                        visible,
                        Collections.singletonList(new BytecodePlainAnnotationValue(key, value))
                    )
                )
            )
        );
    }

    @Test
    void readsVisibleAndInvisibleTypeAnnotationsOfClass() {
        final ClassNode node = new ClassNode();
        final int ref = TypeReference.newSuperTypeReference(-1).getValue();
        node.visitTypeAnnotation(ref, null, "LVisible;", true).visitEnd();
        node.visitTypeAnnotation(ref, TypePath.fromString("0;"), "LInvisible;", false).visitEnd();
        MatcherAssert.assertThat(
            "ClassNode type annotations must be read in visible-then-invisible order",
            new AsmTypeAnnotations(node).bytecode(),
            Matchers.equalTo(
                new BytecodeTypeAnnotations(
                    new BytecodeTypeAnnotation(
                        ref, null, "LVisible;", true, Collections.emptyList()
                    ),
                    new BytecodeTypeAnnotation(
                        ref, TypePath.fromString("0;"), "LInvisible;", false,
                        Collections.emptyList()
                    )
                )
            )
        );
    }

    @Test
    void readsVisibleAndInvisibleTypeAnnotationsOfField() {
        final FieldNode node = new FieldNode(
            Opcodes.ACC_PRIVATE, "field", "Ljava/lang/String;", null, null
        );
        final int ref = TypeReference.newTypeReference(TypeReference.FIELD).getValue();
        node.visitTypeAnnotation(ref, null, "LVisible;", true).visitEnd();
        node.visitTypeAnnotation(ref, null, "LInvisible;", false).visitEnd();
        MatcherAssert.assertThat(
            "FieldNode type annotations must be read in visible-then-invisible order",
            new AsmTypeAnnotations(node).bytecode(),
            Matchers.equalTo(
                new BytecodeTypeAnnotations(
                    new BytecodeTypeAnnotation(
                        ref, null, "LVisible;", true, Collections.emptyList()
                    ),
                    new BytecodeTypeAnnotation(
                        ref, null, "LInvisible;", false, Collections.emptyList()
                    )
                )
            )
        );
    }

    @Test
    void readsVisibleAndInvisibleTypeAnnotationsOfMethod() {
        final MethodNode node = new MethodNode(
            Opcodes.ACC_PUBLIC, "method", "(Ljava/lang/String;)Ljava/lang/String;", null, null
        );
        final int ret = TypeReference.newTypeReference(TypeReference.METHOD_RETURN).getValue();
        final int param = TypeReference.newFormalParameterReference(0).getValue();
        node.visitTypeAnnotation(ret, null, "LVisible;", true).visitEnd();
        node.visitTypeAnnotation(param, null, "LInvisible;", false).visitEnd();
        MatcherAssert.assertThat(
            "MethodNode type annotations must be read in visible-then-invisible order",
            new AsmTypeAnnotations(node).bytecode(),
            Matchers.equalTo(
                new BytecodeTypeAnnotations(
                    new BytecodeTypeAnnotation(
                        ret, null, "LVisible;", true, Collections.emptyList()
                    ),
                    new BytecodeTypeAnnotation(
                        param, null, "LInvisible;", false, Collections.emptyList()
                    )
                )
            )
        );
    }
}
