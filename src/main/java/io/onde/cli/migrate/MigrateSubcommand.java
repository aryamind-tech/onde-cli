/*
 * Copyright the Onde authors.
 * Licensed under the Apache License, Version 2.0.
 */
package io.onde.cli.migrate;

import io.onde.cli.spi.OndeSubcommand;

/**
 * ServiceLoader entry point for the {@code migrate} subcommand. Registered in {@code
 * META-INF/services/io.onde.cli.spi.OndeSubcommand}.
 */
public final class MigrateSubcommand implements OndeSubcommand {

    @Override
    public Object command() {
        return new MigrateCommand();
    }
}
