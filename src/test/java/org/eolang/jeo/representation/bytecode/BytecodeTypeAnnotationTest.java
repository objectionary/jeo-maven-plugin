/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.bytecode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.eolang.jeo.representation.directives.DirectivesTypeAnnotation;
import org.eolang.jeo.representation.directives.Format;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.TypeReference;
import org.xembly.ImpossibleModificationException;
import org.xembly.Xembler;

/**
 * Tests for {@link BytecodeTypeAnnotation}.
 *
 * @since 0.15.0
 */
final class BytecodeTypeAnnotationTest {

    @ParameterizedTest
    @MethodSource("annotations")
    void finishesAcceptedAnnotation(final BytecodeTypeAnnotation annotation) {
        final List<String> events = new ArrayList<>(0);
        annotation.write(
            new RecordComponentVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitTypeAnnotation(
                    final int ref, final TypePath path, final String desc, final boolean visible
                ) {
                    return new AnnotationVisitor(Opcodes.ASM9) {
                        @Override
                        public void visit(final String name, final Object value) {
                            events.add("value");
                        }

                        @Override
                        public void visitEnd() {
                            events.add("end");
                        }
                    };
                }
            }
        );
        MatcherAssert.assertThat(
            "An accepted annotation ends exactly once after its values", events,
            Matchers.anyOf(Matchers.contains("end"), Matchers.contains("value", "end"))
        );
    }

    @ParameterizedTest
    @MethodSource("annotations")
    void skipsDeclinedAnnotation(final BytecodeTypeAnnotation annotation) {
        Assertions.assertDoesNotThrow(
            () -> annotation.write(new RecordComponentVisitor(Opcodes.ASM9) { }),
            "A declined type annotation has no visitor to finish"
        );
    }

    @ParameterizedTest
    @MethodSource("annotations")
    void skipsDeclinedDeclarationVisitors(final BytecodeTypeAnnotation annotation) {
        Assertions.assertDoesNotThrow(
            () -> {
                annotation.write(new ClassVisitor(Opcodes.ASM9) { });
                annotation.write(new FieldVisitor(Opcodes.ASM9) { });
                annotation.write(new MethodVisitor(Opcodes.ASM9) { });
            },
            "Declined class, field and method type annotation visitors must be skipped safely"
        );
    }

    @Test
    void finishesAcceptedDeclarationAnnotations() {
        final List<String> events = new ArrayList<>(0);
        final BytecodeTypeAnnotation annotation = new BytecodeTypeAnnotation(
            TypeReference.newTypeReference(TypeReference.FIELD).getValue(),
            null,
            "LExample;",
            true,
            Collections.singletonList(new BytecodePlainAnnotationValue("name", "value"))
        );
        final AnnotationVisitor recorder = new AnnotationVisitor(Opcodes.ASM9) {
            @Override
            public void visit(final String name, final Object value) {
                events.add("value");
            }

            @Override
            public void visitEnd() {
                events.add("end");
            }
        };
        annotation.write(
            new ClassVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitTypeAnnotation(
                    final int ref, final TypePath path, final String desc, final boolean visible
                ) {
                    events.add("class");
                    return recorder;
                }
            }
        );
        annotation.write(
            new FieldVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitTypeAnnotation(
                    final int ref, final TypePath path, final String desc, final boolean visible
                ) {
                    events.add("field");
                    return recorder;
                }
            }
        );
        annotation.write(
            new MethodVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitTypeAnnotation(
                    final int ref, final TypePath path, final String desc, final boolean visible
                ) {
                    events.add("method");
                    return recorder;
                }
            }
        );
        MatcherAssert.assertThat(
            "Each accepted declaration visitor must receive the annotation value and visitEnd",
            events,
            Matchers.contains(
                "class", "value", "end", "field", "value", "end", "method", "value", "end"
            )
        );
    }

    @Test
    void convertsToDirectives() throws ImpossibleModificationException {
        final int ref = TypeReference.FIELD;
        final TypePath path = TypePath.fromString("*");
        final String desc = "Lorg/eolang/jeo/Directives;";
        final boolean visible = true;
        final Format format = new Format();
        final BytecodePlainAnnotationValue value = new BytecodePlainAnnotationValue(
            "format", "json"
        );
        final int index = 42;
        MatcherAssert.assertThat(
            "We expect the bytecode type annotation to be converted to directives type annotation",
            new Xembler(
                new BytecodeTypeAnnotation(
                    ref,
                    path,
                    desc,
                    visible,
                    Collections.singletonList(
                        value
                    )
                ).directives(index, format)
            ).xml(),
            Matchers.equalTo(
                new Xembler(
                    new DirectivesTypeAnnotation(
                        format,
                        index,
                        ref,
                        path.toString(),
                        desc,
                        visible,
                        Collections.singletonList(
                            value.directives(0, format)
                        )
                    )
                ).xml()
            )
        );
    }

    @Test
    void writesAbsentPathAsEmptyOne() throws ImpossibleModificationException {
        final Format format = new Format();
        MatcherAssert.assertThat(
            "A type annotation right on the type has no path, it must be written as the empty one",
            new Xembler(
                new BytecodeTypeAnnotation(
                    TypeReference.newTypeReference(TypeReference.FIELD).getValue(),
                    null,
                    "LNonNull;",
                    true,
                    Collections.emptyList()
                ).directives(0, format)
            ).xml(),
            Matchers.equalTo(
                new Xembler(
                    new DirectivesTypeAnnotation(
                        format,
                        0,
                        TypeReference.newTypeReference(TypeReference.FIELD).getValue(),
                        "",
                        "LNonNull;",
                        true,
                        Collections.emptyList()
                    )
                ).xml()
            )
        );
    }

    private static Stream<BytecodeTypeAnnotation> annotations() {
        return Stream.of(
            Collections.<BytecodeAnnotationValue>emptyList(),
            Collections.<BytecodeAnnotationValue>singletonList(
                new BytecodePlainAnnotationValue("name", "value")
            )
        ).map(values -> new BytecodeTypeAnnotation(0, null, "LExample;", true, values));
    }
}
