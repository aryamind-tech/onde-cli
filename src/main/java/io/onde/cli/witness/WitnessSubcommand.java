/*
 * Copyright the Onde authors.
 * Licensed under the Apache License, Version 2.0.
 */
package io.onde.cli.witness;

import io.onde.cli.spi.OndeSubcommand;

/**
 * ServiceLoader entry point for the {@code witness} subcommand. Registered in {@code
 * META-INF/services/io.onde.cli.spi.OndeSubcommand}.
 */
public final class WitnessSubcommand implements OndeSubcommand {

    @Override
    public Object command() {
        return new WitnessCommand();
    }
}
