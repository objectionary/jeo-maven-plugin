# jeo-maven-plugin

[![logo](https://www.objectionary.com/cactus-100.svg)](https://www.objectionary.com)

[![mvn](https://github.com/objectionary/jeo-maven-plugin/actions/workflows/maven.test.yml/badge.svg)](https://github.com/objectionary/jeo-maven-plugin/actions/workflows/maven.test.yml)
[![Maven Central](https://img.shields.io/maven-central/v/org.eolang/jeo-maven-plugin.svg)](https://maven-badges.herokuapp.com/maven-central/org.eolang/jeo-maven-plugin)
[![Javadoc](https://www.javadoc.io/badge/org.eolang/jeo-maven-plugin.svg)](https://www.javadoc.io/doc/org.eolang/jeo-maven-plugin)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE.txt)
[![Hits-of-Code](https://hitsofcode.com/github/objectionary/jeo-maven-plugin?branch=master&label=Hits-of-Code)](https://hitsofcode.com/github/objectionary/jeo-maven-plugin/view?branch=master&label=Hits-of-Code)
![Lines of code](https://sloc.xyz/github/objectionary/jeo-maven-plugin)
[![codecov](https://codecov.io/gh/objectionary/jeo-maven-plugin/branch/master/graph/badge.svg)](https://codecov.io/gh/objectionary/jeo-maven-plugin)

**jeo-maven-plugin** is a Maven plugin dedicated to disassembling Java bytecode.
The process involves translating the Java bytecode into
the [EO](https://github.com/objectionary/eo)
programming language.
The plugin also provides the ability to assemble EO back into Java bytecode.

## How to use

You need at least **Maven 3.1+** and **Java 21+** to run the plugin.
(Actually, the plugin requires **Java 8+**, but since its dependencies
[eo](https://github.com/objectionary/eo) and
[lints](https://github.com/objectionary/lints) require **Java 17** and
**Java 21** respectively (the OpenNLP models used by lints are compiled
for Java 21), we are obligated to use Java 21 as well.)

The plugin can convert compiled `.class` files into EO by using
the `disassemble` goal.
The `assemble` goal can convert EO back into bytecode.
The default phase for the plugin
is [process-classes](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html#default-lifecycle).

To optimize Java bytecode, you need to use both goals in the following order:

* `disassemble` creates EO files in the `target/generated-sources`
  directory.
* Apply your optimizations to the EO files
  in the `target/generated-sources` directory.
* `assemble` scans the `target/generated-sources` directory for EO
  files and converts them back to Java bytecode.

More details about plugin usage can be found in our
[Maven site](https://objectionary.github.io/jeo-maven-plugin).

## Invoke the plugin from the command line

If your project's `pom.xml` declares `org.eolang:jeo-maven-plugin` (or your
Maven `settings.xml` defines `<pluginGroup>org.eolang</pluginGroup>`), you
can run the plugin directly with the `jeo` prefix:

```bash
mvn jeo:disassemble
```

or

```bash
mvn jeo:assemble
```

Without either setting, Maven cannot resolve the `jeo` prefix on its own; use
the full `groupId:artifactId:version:goal` coordinates instead (see also
[Run Without a POM File](#run-without-a-pom-file)):

```bash
mvn org.eolang:jeo-maven-plugin:0.16.0:disassemble
```

or

```bash
mvn org.eolang:jeo-maven-plugin:0.16.0:assemble
```

## Invoke the plugin from the Maven lifecycle

You can run the plugin from the Maven lifecycle by adding the following
configuration to your `pom.xml` file:

```xml

<build>
  <plugins>
    <plugin>
      <groupId>org.eolang</groupId>
      <artifactId>jeo-maven-plugin</artifactId>
      <version>0.16.0</version>
      <executions>
        <execution>
          <id>bytecode-to-eo</id>
          <phase>process-classes</phase>
          <goals>
            <goal>disassemble</goal>
          </goals>
        </execution>
        <execution>
          <id>eo-to-bytecode</id>
          <phase>process-classes</phase>
          <goals>
            <goal>assemble</goal>
          </goals>
        </execution>
      </executions>
    </plugin>
  </plugins>
</build>
```

### Exclude debug information

In order to exclude debug information in the generated EO files, you can set
the `short` option.

```xml

<configuration>
  <mode>short</mode>
</configuration>
```

This option will exclude line numbers and local variable names,
together with their corresponding labels. The default mode is `debug`.

### Tune the generated XMIR

The `disassemble` goal accepts several parameters that change the
generated XMIR:

* `mode` (`debug` by default) — `short` excludes debug
  information (line numbers, local variable names, and labels),
  `debug` keeps it.
* `omitListings` (`true` by default) — when set to `false`, the
  generated XMIR contains a `<listing>` element with the textual
  representation of the bytecode.
* `omitComments` (`true` by default) — when set to `false`, the
  generated XMIR contains explanatory comments.
* `timestamp` fixes the XMIR creation time to an ISO-8601 instant, such as
  `2026-01-01T00:00:00Z`. Set it with `-Djeo.disassemble.timestamp=...`.
  When omitted, each new document records its creation time in UTC.
* `prettyXmir` (`true` by default) — when set to `false`, the
  generated XMIR is not pretty-printed.
* `modifiers` (`false` by default) — when set to `true`, class and
  method modifiers are emitted as explicit objects in the XMIR.
* `includes` / `excludes` — glob patterns that filter the class
  files to disassemble.
* `threads` (`0` by default) — the number of threads for parallel
  disassembling. `0` means automatic (the number of available
  processors); a positive value uses exactly that many threads; a
  negative value fails the build.
* `disabled` (`false` by default) — when set to `true`, the goal
  does nothing.

For example, to keep listings and comments in the generated XMIR:

```xml

<configuration>
  <omitListings>false</omitListings>
  <omitComments>false</omitComments>
</configuration>
```

### Disable bytecode verification

Each time the plugin converts EO back to bytecode, it verifies it. If the
verification fails, the build also fails. You can disable this verification by
setting the `skipVerification` parameter to `true`:

```xml

<configuration>
  <skipVerification>true</skipVerification>
</configuration>
```

At times, it might be beneficial to generate intentionally flawed bytecode.

### Enable XMIR Verification

After generating XMIR or before the `assemble` goal,
you might need to check its correctness.
We do it by using [objectionary/lints](https://github.com/objectionary/lints)
repository.
By default, the plugin does not run lints.
To enable them, you need to set `xmirVerification` to `true`:

```xml

<configuration>
  <xmirVerification>true</xmirVerification>
</configuration>
```

### Extend Logging Output

You can extend the logging output of the plugin by setting the `debug` parameter
to `true`:

```xml

<configuration>
  <debug>true</debug>
</configuration>
```

This will enable more detailed logging output, which can be useful for debugging
purposes.

Without the `debug` parameter:

```txt
1/3 WithoutPackage.xmir (9Kb) disassembled in 1s
```

With the `debug` parameter:

```txt
1/3 .../WithoutPackage.class disassembled to .../WithoutPackage.xmir (9Kb) in 1s
```

## Run Without a POM File

You can run the plugin in a project that does not contain a `pom.xml` file.
For example, to disassemble compiled classes, use:

```bash
mvn org.eolang:jeo-maven-plugin:0.16.0:disassemble \
  -Djeo.disassemble.sourcesDir=input \
  -Djeo.disassemble.outputDir=xmir
```

The full list of available parameters is documented
in [DisassembleMojo.java](src/main/java/org/eolang/jeo/DisassembleMojo.java).

Similarly, you can run the `assemble` goal:

```bash
mvn org.eolang:jeo-maven-plugin:0.16.0:assemble \
    -Djeo.assemble.sourcesDir=xmir \
    -Djeo.assemble.outputDir=output
```

(Again, the full list of available parameters is documented
in [AssembleMojo.java](src/main/java/org/eolang/jeo/AssembleMojo.java).)
Note that the parameters for assembling use the `jeo.assemble` prefix,
while the parameters for disassembling use the `jeo.disassemble` prefix.

## Notation

`jeo-maven-plugin` relies on
the [formal notation](https://arxiv.org/abs/2111.13384)
when producing XMIR files and parsing them back into bytecode.

## Ordering

All the components in the generated XMIR files are sorted according to the JVM
[specification](https://docs.oracle.com/javase/specs/jvms/se25/html/index.html).
It means that classes, fields, methods, and attributes have the same order in
EO, PHI notation, and XMIR files as in the JVM specification.

### Method bodies in XMIR

The assembler reads bytecode entries in document order from the first method
child whose name contains `body`. A method without that sequence has no
instructions. Keep instructions inside the sequence when transforming XMIR.
Moving an instruction next to the body removes it from the assembled code.

For example, the body of a void method containing a single `return`
instruction has the following shape:

```xml
<o name="body">
  <o base="Φ.jeo.seq.of1" name="φ"/>
  <o name="i0">
    <o base="Φ.jeo.opcode.return" name="φ"/>
  </o>
</o>
```

The first `o` child is the delegate named `φ`. Its `base` identifies the
sequence or entry. Keep the delegate first. For an instruction, the assembler
looks up the final component of its base in the opcode dictionary. An unknown
mnemonic causes assembly to fail. All subsequent `o` children of an instruction
are operands in JVM argument order. Sorting operands by name can change what
the instruction does. Labels, frames and line numbers use their own JEO bases
and stay in order alongside instructions.

A transformation can evaluate these XPath 1.0 expressions as booleans with
the body element as the context node. They check the generated sequence
delegate, the presence of a delegate on each entry, and the absence of operands
on `return`, respectively.

```xpath
o[1][@name = 'φ' and starts-with(@base, 'Φ.jeo.seq.of')]
not(o[position() > 1][not(o[1][@name = 'φ' and @base])])
not(o[o[1][@base = 'Φ.jeo.opcode.return']][o[position() > 1]])
```

The readers for these forms are
[XmlMethod](src/main/java/org/eolang/jeo/representation/xmir/XmlMethod.java) and
[XmlInstruction](src/main/java/org/eolang/jeo/representation/xmir/XmlInstruction.java).

## Disassembling Example

The plugin can transform Java bytecode into EO and back. Usually, the plugin
transforms each bytecode class file into a separate EO file, maintaining a
one-to-one relationship. If the Java class has the name `Application.class`, the
EO
file will have the name `Application.xmir`.

For example, consider the following Java class:

```java
package org.eolang.jeo;

public class Application {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}
```

with the following bytecode representation:

```bytecode
{
  public org.eolang.jeo.Application();
    descriptor: ()V
    flags: (0x0001) ACC_PUBLIC
    Code:
      stack=1, locals=1, args_size=1
         0: aload_0
         1: invokespecial #1                  // Method java/lang/Object."<init>":()V
         4: return
      LineNumberTable:
        line 3: 0
      LocalVariableTable:
        Start  Length  Slot  Name   Signature
            0       5     0  this   Lorg/eolang/jeo/Application;

  public static void main(java.lang.String[]);
    descriptor: ([Ljava/lang/String;)V
    flags: (0x0009) ACC_PUBLIC, ACC_STATIC
    Code:
      stack=2, locals=1, args_size=1
         0: getstatic     #7                  // Field java/lang/System.out:Ljava/io/PrintStream;
         3: ldc           #13                 // String Hello, World!
         5: invokevirtual #15                 // Method java/io/PrintStream.println:(Ljava/lang/String;)V
         8: return
      LineNumberTable:
        line 5: 0
        line 6: 8
      LocalVariableTable:
        Start  Length  Slot  Name   Signature
            0       9     0  args   [Ljava/lang/String;
}
```

After running the `jeo:disassemble` goal, the plugin will generate the
following EO:

```eo
+home https://github.com/objectionary/jeo-maven-plugin
+package j$org.j$eolang.j$jeo
+spdx SPDX-License-Identifier: MIT
+version 1.0-SNAPSHOT

# No comments.
[] > j$Application
  Φ.jeo.class > @
  52 > version
  33 > access
  "org/eolang/jeo/Application" > name
  "java/lang/Object" > supername
  # No comments.
  [] > interfaces
    Φ.jeo.seq.of0 > @
  # No comments.
  [] > jm$object@init@
    Φ.jeo.method > @
    1 > access
    "<init>" > name
    "()V" > descriptor
    "" > signature
    # No comments.
    [] > exceptions
      Φ.jeo.seq.of0 > @
    # No comments.
    [] > maxs
      Φ.jeo.maxs > @
      1 > m1
      1 > m2
    # No comments.
    [] > params
      Φ.jeo.params > @
    # No comments.
    [] > annotations
      Φ.jeo.seq.of0 > @
    # No comments.
    [] > body
      Φ.jeo.seq.of6 > @
      # No comments.
      [] > l0
        Φ.jeo.label > @
        "L629380274" > v0
      # No comments.
      [] > ln1
        Φ.jeo.line-number > @
        7 > number
        # No comments.
        [] > l0
          Φ.jeo.label > @
          "L629380274" > v0
      # No comments.
      [] > i2
        Φ.jeo.opcode.aload > @
        0 > v0
      # No comments.
      [] > i3
        Φ.jeo.opcode.invokespecial > @
        "java/lang/Object" > v0
        "<init>" > v1
        "()V" > v2
        false > v3
      # No comments.
      [] > i4
        Φ.jeo.opcode.return > @
      # No comments.
      [] > l5
        Φ.jeo.label > @
        "L2060339391" > v0
    # No comments.
    [] > trycatchblocks
      Φ.jeo.seq.of0 > @
    # No comments.
    [] > local-variable-table
      Φ.jeo.seq.of1 > @
      # No comments.
      [] > a0
        Φ.jeo.local-variable > @
        # No comments.
        [] > l0
          Φ.jeo.label > @
          "L629380274" > v0
        # No comments.
        [] > l1
          Φ.jeo.label > @
          "L2060339391" > v0
        "this" > name
        "Lorg/eolang/jeo/Application;" > descr
        0 > index
        "" > signature
  # No comments.
  [] > jm$main
    Φ.jeo.method > @
    9 > access
    "main" > name
    "([Ljava/lang/String;)V" > descriptor
    "" > signature
    # No comments.
    [] > exceptions
      Φ.jeo.seq.of0 > @
    # No comments.
    [] > maxs
      Φ.jeo.maxs > @
      2 > m1
      1 > m2
    # No comments.
    [] > params
      Φ.jeo.params > @
    # No comments.
    [] > annotations
      Φ.jeo.seq.of0 > @
    # No comments.
    [] > body
      Φ.jeo.seq.of9 > @
      # No comments.
      [] > l0
        Φ.jeo.label > @
        "L1370568011" > v0
      # No comments.
      [] > ln1
        Φ.jeo.line-number > @
        9 > number
        # No comments.
        [] > l0
          Φ.jeo.label > @
          "L1370568011" > v0
      # No comments.
      [] > i2
        Φ.jeo.opcode.getstatic > @
        "java/lang/System" > v0
        "out" > v1
        "Ljava/io/PrintStream;" > v2
      # No comments.
      [] > i3
        Φ.jeo.opcode.ldc > @
        "Hello, World!" > v0
      # No comments.
      [] > i4
        Φ.jeo.opcode.invokevirtual > @
        "java/io/PrintStream" > v0
        "println" > v1
        "(Ljava/lang/String;)V" > v2
        false > v3
      # No comments.
      [] > l5
        Φ.jeo.label > @
        "L1388035270" > v0
      # No comments.
      [] > ln6
        Φ.jeo.line-number > @
        10 > number
        # No comments.
        [] > l0
          Φ.jeo.label > @
          "L1388035270" > v0
      # No comments.
      [] > i7
        Φ.jeo.opcode.return > @
      # No comments.
      [] > l8
        Φ.jeo.label > @
        "L1795299323" > v0
    # No comments.
    [] > trycatchblocks
      Φ.jeo.seq.of0 > @
    # No comments.
    [] > local-variable-table
      Φ.jeo.seq.of1 > @
      # No comments.
      [] > a0
        Φ.jeo.local-variable > @
        # No comments.
        [] > l0
          Φ.jeo.label > @
          "L1370568011" > v0
        # No comments.
        [] > l1
          Φ.jeo.label > @
          "L1795299323" > v0
        "args" > name
        "[Ljava/lang/String;" > descr
        0 > index
        "" > signature
  "" > signature
  # No comments.
  [] > annotations
    Φ.jeo.seq.of0 > @
  # No comments.
  [] > attributes
    Φ.jeo.seq.of1 > @
    # No comments.
    [] > source-file
      Φ.jeo.source-file > @
      "Application.java" > source
      # No comments.
      [] > debug
        Φ.jeo.nullable > @
        -- > n0
```

As you can see, there are many EO objects that represent the Java bytecode
primitives, like `jeo.opcode`, `jeo.int`, `jeo.method`, etc.

## Full List of Jeo Objects

During disassembly, the `jeo-maven-plugin` creates a set of objects
representing bytecode primitives.
These objects provide a way to handle various aspects of Java bytecode.
Below is the full list of these objects, grouped by category:

---

### Bytecode Instructions

* **`jeo.opcode.*`**
  Represents a single bytecode instruction like `aload_0`, `iconst_0`, etc.

### Classes, Methods, and Fields

* **`jeo.class`**
  Represents a Java class.
* **`jeo.method`**
  Represents a Java method.
* **`jeo.field`**
  Represents a Java field.
* **`jeo.params`**
  Represents method parameters.
* **`jeo.param`**
  Represents a single method parameter.
* **`jeo.maxs`**
  Represents the maximum stack and local variable sizes.

### Primitive Values

* **`jeo.bool`** - Represents a boolean value.
* **`jeo.char`** - Represents a char value.
* **`jeo.byte`** - Represents a byte value.
* **`jeo.short`** - Represents a short value.
* **`jeo.number`** - Represents an integer value.
* **`jeo.long`** - Represents a long value.
* **`jeo.float`** - Represents a float value.
* **`jeo.double`** - Represents a double value.
* **`jeo.string`** - Represents a string value.
* **`jeo.bytes`** - Represents a byte array.

### Collections and Complex Types

* **`jeo.nullable`**
  Represents an object that can be `null`.
* **`jeo.type`**
  Represents a Java type.
* **`jeo.seq.*`**
  Represents a sequence of objects with a specific size,
  like `jeo.seq.of0`, `jeo.seq.of1`, etc.

### Annotations and Metadata

* **`jeo.annotation`**
  Represents a Java annotation.
* **`jeo.annotation-property`**
  Represents a single annotation element.
* **`jeo.annotation-default-value`**
  Represents a default value of a Java interface method or annotation property.
* **`jeo.inner-class`**
  Represents a Java inner class annotation property.

### Local Variables and Control Flow

* **`jeo.local-variable`**
  Represents a local variable entry.
* **`jeo.trycatch`**
  Represents a try-catch block.

### Labels, Handles, Frames

* **`jeo.label`**
  Represents a Java label.
* **`jeo.handle`**
  Represents a Java method handle.
* **`jeo.frame`**
  Represents a stack frame.
* **`jeo.line-number`**
  Represents a source line number.

### Class Attributes

* **`jeo.source-file`**
  Represents the source file name of a class.
* **`jeo.enclosing-method`**
  Represents the enclosing method of a local or anonymous class.
* **`jeo.nest-host`**
  Represents the nest host of a class.
* **`jeo.nest-members`**
  Represents the nest members of a class.
* **`jeo.permitted-subclasses`**
  Represents the permitted subclasses of a sealed class.
* **`jeo.record-component`**
  Represents a single record component.
* **`jeo.record-components`**
  Represents the list of record components.
* **`jeo.unknown-attribute`**
  Represents an attribute the plugin does not understand.

### Modules

* **`jeo.module`**
  Represents a Java module (from a `module-info` class).
* **`jeo.required`**
  Represents a required module.
* **`jeo.exported`**
  Represents an exported package.
* **`jeo.opened`**
  Represents an opened package.
* **`jeo.provided`**
  Represents a provided service.

## How to Build the Plugin

To build the plugin from the source code, you need to clone the repository and
run the following command:

```bash
mvn clean install -Pqulice,long
```

Pay attention to the `qulice` profile, which activates the static analysis
tools. The `long` profile is optional and runs the full test suite, including
long-running integration tests.

## How to Run Benchmarks

To run the benchmarks, you need to execute the following command:

```bash
mvn clean verify -Pbenchmark
```

Before running the benchmarks, make sure you have the `.env` file in the root
directory of the project. The file should contain the following environment
variables:

```bash
PROFILER=/path/to/async-profiler/profiler.sh
```

## How to Contribute

Fork the repository, make changes, then send us
a [pull request](https://www.yegor256.com/2014/04/15/github-guidelines.html).
We will review your changes and apply them to the `master` branch shortly,
provided they don't violate our quality standards. To avoid frustration,
before sending us your pull request, please run the full Maven build:

```bash
mvn clean install -Pqulice
```

Also, if you want to check the generated XMIR, you can run:

```bash
mvn clean install -Pverify
```

This command will check all generated XMIR using
[objectionary/lints](https://github.com/objectionary/lints).
It might take significantly more time to build,
but it will ensure that all transformations are correct and aligned with
the XMIR specification.

You will need [Maven 3.3+](https://maven.apache.org) and Java 21+ installed.
