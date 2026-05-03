/*
 * Copyright the Onde authors.
 * Licensed under the Apache License, Version 2.0.
 */
package io.onde.cli.compare;

import io.onde.cli.spi.OndeSubcommand;

/**
 * ServiceLoader entry point for the {@code compare} subcommand. Registered in {@code
 * META-INF/services/io.onde.cli.spi.OndeSubcommand}.
 */
public final class CompareSubcommand implements OndeSubcommand {

    @Override
    public Object command() {
        return new CompareCommand();
    }
}
