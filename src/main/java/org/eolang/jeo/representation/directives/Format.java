/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
package org.eolang.jeo.representation.directives;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Output format of the XMIR representation.
 *
 * @since 0.14.0
 */
@SuppressWarnings("PMD.DataClass")
public final class Format {

    /**
     * Should method modifiers be included in the output.
     * Expected to be a boolean value.
     */
    public static final String COMMENTS = "comments";

    /**
     * Should method modifiers be included in the output.
     * Expected to be a boolean value.
     */
    public static final String MODIFIERS = "modifiers";

    /**
     * Bytecode listing.
     * Expected to be a string value.
     */
    public static final String LISTING = "listing";

    /**
     * Bytecode listing.
     * Expected to be a string value.
     */
    public static final String WITH_LISTING = "with_listing";

    /**
     * Pretty print the output.
     * Expected to be a boolean value.
     */
    public static final String PRETTY = "pretty";

    /**
     * Disassemble mode.
     * Expected to be a string value.
     */
    public static final String MODE = "mode";

    /**
     * Fixed timestamp for reproducible XMIR output.
     */
    public static final String TIMESTAMP = "timestamp";

    /**
     * All properties of the format.
     */
    private final Map<String, Object> properties;

    /**
     * Prepare pairs of properties.
     *
     * @param pairs Pairs of properties, each pair consists of a name and a value
     */
    public Format(final Object... pairs) {
        this(Format.pairs(Format.defaults(), pairs));
    }

    /**
     * Prepare pairs of properties.
     *
     * @param format Existing format to extend
     * @param pairs Pairs of properties, each pair consists of a name and a value
     */
    public Format(final Format format, final Object... pairs) {
        this(Format.pairs(new HashMap<>(format.properties), pairs));
    }

    /**
     * Constructor.
     *
     * @param properties Properties of the format
     */
    private Format(final Map<String, Object> properties) {
        this.properties = new ConcurrentHashMap<>(properties);
    }

    /**
     * Should method modifiers be included in the output.
     *
     * @return True if modifiers are included, false otherwise
     */
    public boolean modifiers() {
        return this.bool(Format.MODIFIERS);
    }

    /**
     * Should comments be included in the output.
     *
     * @return True if comments are included, false otherwise
     */
    public boolean comments() {
        return this.bool(Format.COMMENTS);
    }

    /**
     * Should the output be pretty printed.
     *
     * @return True if pretty printing is enabled, false otherwise
     */
    public boolean pretty() {
        return this.bool(Format.PRETTY);
    }

    /**
     * Get the listing property.
     *
     * @return Listing value of the property
     */
    public String listing() {
        return this.string(Format.LISTING);
    }

    /**
     * Should listing be included in the output.
     *
     * @return True if listing is included, false otherwise
     */
    public boolean withListing() {
        return this.bool(Format.WITH_LISTING);
    }

    /**
     * Get the mode property.
     *
     * @return Mode value of the property
     */
    public String mode() {
        return this.string(Format.MODE);
    }

    /**
     * Configured ISO-8601 timestamp, or the empty string for wall-clock time.
     *
     * @return Timestamp option
     */
    public String timestamp() {
        return this.string(Format.TIMESTAMP);
    }

    @Override
    public String toString() {
        return String.format("Format(properties=%s)", this.properties);
    }

    private boolean bool(final String name) {
        final boolean result;
        if (this.properties.containsKey(name)) {
            final Object value = this.properties.get(name);
            if (value instanceof Boolean) {
                result = (Boolean) value;
            } else {
                throw new IllegalArgumentException(
                    String.format("Property '%s' is not a boolean", name)
                );
            }
        } else {
            result = false;
        }
        return result;
    }

    private String string(final String name) {
        final String result;
        if (this.properties.containsKey(name)) {
            final Object value = this.properties.get(name);
            if (value instanceof String) {
                result = (String) value;
            } else {
                throw new IllegalArgumentException(
                    String.format("Property '%s' is not a string", name)
                );
            }
        } else {
            result = "";
        }
        return result;
    }

    private static Map<String, Object> pairs(
        final Map<String, Object> map, final Object... properties
    ) {
        if (properties.length % 2 != 0) {
            throw new IllegalArgumentException(
                "Properties must be in pairs: name and value"
            );
        }
        for (int index = 0; index < properties.length; index += 2) {
            if (!(properties[index] instanceof String)) {
                throw new IllegalArgumentException(
                    String.format("Property name '%s' is not a string", properties[index])
                );
            }
            final String name = (String) properties[index];
            Object value = properties[index + 1];
            if (Format.TIMESTAMP.equals(name) && value instanceof String && !"".equals(value)) {
                value = Format.parseTimestamp((String) value).toString();
            }
            map.put(name, value);
        }
        return Collections.unmodifiableMap(map);
    }

    private static Instant parseTimestamp(final String text) {
        final Instant instant;
        if (text.endsWith("Z") || text.endsWith("z")) {
            instant = Instant.parse(text);
        } else {
            instant = OffsetDateTime.parse(text).toInstant();
        }
        return instant;
    }

    private static Map<String, Object> defaults() {
        final Map<String, Object> props = new HashMap<>(2);
        props.put(Format.COMMENTS, true);
        props.put(Format.MODIFIERS, false);
        props.put(Format.LISTING, "");
        props.put(Format.WITH_LISTING, false);
        props.put(Format.PRETTY, true);
        props.put(Format.MODE, "debug");
        return props;
    }
}
