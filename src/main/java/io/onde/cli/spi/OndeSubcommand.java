/*
 * Copyright the Onde authors.
 * Licensed under the Apache License, Version 2.0.
 */
package io.onde.cli.spi;

/**
 * Pluggable subcommand discovered at runtime via {@link java.util.ServiceLoader}.
 *
 * <p>Implementations register their FQCN in
 * {@code META-INF/services/io.onde.cli.spi.OndeSubcommand}. {@link #command()}
 * returns a picocli {@code @Command}-annotated object that the root
 * {@code onde} CLI attaches via {@code CommandLine#addSubcommand(Object)}.
 */
public interface OndeSubcommand {
    Object command();
}
