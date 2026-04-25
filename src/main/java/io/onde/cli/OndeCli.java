/*
 * Copyright the Onde authors.
 * Licensed under the Apache License, Version 2.0.
 */
package io.onde.cli;

import io.onde.cli.spi.OndeSubcommand;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Spec;

import java.util.ServiceLoader;

@Command(
        name = "onde",
        mixinStandardHelpOptions = true,
        versionProvider = OndeCli.VersionProvider.class,
        description = "Onde operator CLI — tag, trust, migrate, lifecycle, witness."
)
public final class OndeCli implements Runnable {

    static final String VERSION = "onde-cli v0.1.0 — no commands implemented yet";

    @Spec
    CommandSpec spec;

    @Override
    public void run() {
        spec.commandLine().usage(spec.commandLine().getOut());
    }

    public static void main(String[] args) {
        System.exit(buildCommandLine().execute(args));
    }

    static CommandLine buildCommandLine() {
        CommandLine cmd = new CommandLine(new OndeCli());
        ServiceLoader.load(OndeSubcommand.class)
                .forEach(sub -> cmd.addSubcommand(sub.command()));
        return cmd;
    }

    static final class VersionProvider implements CommandLine.IVersionProvider {
        @Override
        public String[] getVersion() {
            return new String[] { VERSION };
        }
    }
}
