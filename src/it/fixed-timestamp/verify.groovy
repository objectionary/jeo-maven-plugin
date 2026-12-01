/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */
import java.util.Arrays
import javax.xml.parsers.DocumentBuilderFactory

String path = 'org/eolang/jeo/clock/Example.xmir'
File first = new File(basedir, "target/first/${path}")
File second = new File(basedir, "target/second/${path}")
assert first.isFile() && second.isFile() : 'Both disassembly runs must produce XMIR'
assert DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(first)
    .documentElement.getAttribute('time') == '2026-01-01T00:00:00Z'
assert Arrays.equals(first.bytes, second.bytes) : 'XMIR must be byte-identical between runs'
true
