/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.xmir;

import com.jcabi.xml.XML;
import com.jcabi.xml.XMLDocument;
import com.jcabi.xml.XSL;
import com.jcabi.xml.XSLDocument;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eolang.lints.Defect;
import org.eolang.lints.Source;
import org.eolang.parser.StrictXmir;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Jcabi XML node.
 *
 * @since 0.8
 */
public final class JcabiXmlNode implements XmlNode {

    /**
     * Set of ignored defects.
     */
    private static final Collection<String> IGNORE = JcabiXmlNode.ignored();

    /**
     * EO parser check that finds attributes declared twice in one formation.
     */
    private static final XSL DUPLICATES = new XSLDocument(
        JcabiXmlNode.class.getResourceAsStream(
            "/org/eolang/parser/parse/validate-attribute-names.xsl"
        )
    );

    /**
     * XML document.
     */
    private final XML doc;

    /**
     * Ctor.
     *
     * @param xml XML string
     */
    JcabiXmlNode(final String... xml) {
        this(new XMLDocument(String.join(System.lineSeparator(), xml)).inner().getFirstChild());
    }

    /**
     * Ctor.
     *
     * @param item XML node
     */
    JcabiXmlNode(final Node item) {
        this(new XMLDocument(item));
    }

    /**
     * Ctor.
     *
     * @param root XML document
     */
    JcabiXmlNode(final XML root) {
        this.doc = root;
    }

    @Override
    public Stream<XmlNode> children() {
        return this.objects().map(JcabiXmlNode::new);
    }

    @Override
    public String text() {
        return this.doc.inner().getTextContent();
    }

    @Override
    public Optional<String> attribute(final String name) {
        Optional<String> result = Optional.empty();
        final NamedNodeMap attributes = this.doc.inner().getAttributes();
        final int length = attributes.getLength();
        for (int index = 0; index < length; ++index) {
            final Node item = attributes.item(index);
            if (item.getNodeName().equals(name)) {
                result = Optional.of(item.getTextContent());
                break;
            }
        }
        return result;
    }

    @Override
    public XmlNode child(final String name) {
        return this.optchild(name).orElseThrow(() -> this.notFound(name));
    }

    @Override
    public List<String> xpath(final String xpath) {
        return this.doc.xpath(xpath);
    }

    @Override
    public void validate() {
        final Collection<String> defects = Stream.concat(
            new Source(new StrictXmir(this.doc)).defects()
                .stream()
                .filter(defect -> !defect.experimental())
                .filter(JcabiXmlNode::notIgnored)
                .map(Object::toString),
            JcabiXmlNode.DUPLICATES.transform(this.doc)
                .xpath("/object/errors/error[@check='validate-attribute-names']/text()")
                .stream()
                .map(error -> String.format("[validate-attribute-names CRITICAL] %s", error))
        ).collect(Collectors.toList());
        if (!defects.isEmpty()) {
            throw new IllegalStateException(
                String.format(
                    "XMIR is incorrect (%d errors): %s",
                    defects.size(),
                    String.join(System.lineSeparator(), defects)
                )
            );
        }
    }

    @Override
    public boolean equals(final Object other) {
        final boolean result;
        if (this == other) {
            result = true;
        } else if (other instanceof JcabiXmlNode) {
            result = Objects.equals(this.doc, ((JcabiXmlNode) other).doc);
        } else {
            result = false;
        }
        return result;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.doc);
    }

    @Override
    public String toString() {
        return String.format("JcabiXmlNode(doc=%s)", this.doc);
    }

    private Optional<XmlNode> optchild(final String name) {
        Optional<XmlNode> result = Optional.empty();
        final NodeList children = this.doc.inner().getChildNodes();
        final int length = children.getLength();
        for (int index = 0; index < length; ++index) {
            final Node current = children.item(index);
            if (current.getNodeName().equals(name)) {
                result = Optional.of(new JcabiXmlNode(current));
                break;
            }
        }
        return result;
    }

    private IllegalStateException notFound(final String name) {
        return new IllegalStateException(
            String.format(
                "Can't find %s in '%s'",
                name,
                this.doc
            )
        );
    }

    private Stream<Node> objects() {
        final NodeList children = this.doc.inner().getChildNodes();
        final List<Node> res = new ArrayList<>(children.getLength());
        for (int index = 0; index < children.getLength(); ++index) {
            final Node child = children.item(index);
            if ("o".equals(child.getNodeName())) {
                res.add(child);
            }
        }
        return res.stream();
    }

    private static boolean notIgnored(final Defect defect) {
        final String rule = defect.rule();
        final int space = rule.indexOf(' ');
        final String first;
        if (space == -1) {
            first = rule;
        } else {
            first = rule.substring(0, space);
        }
        return !JcabiXmlNode.IGNORE.contains(first);
    }

    private static Collection<String> ignored() {
        final List<String> rules = Arrays.asList(
            "no-attribute-formation",
            "redundant-object",
            "duplicate-names-in-diff-context",
            "unit-test-missing",
            "sparse-decoration",
            "idempotent-attribute-is-not-first",
            "empty-object",
            "object-has-data",
            "line-is-absent",
            "mandatory-home",
            "mandatory-spdx",
            "mandatory-version",
            "mandatory-architect",
            "unsorted-named-attributes",
            "shadowed-attribute",
            "non-kebab-name",
            "reserved-name",
            "invalid-name-notation"
        );
        return Stream.concat(
            rules.stream(),
            rules.stream().map(rule -> String.format("%s/S", rule))
        ).collect(Collectors.toSet());
    }
}
