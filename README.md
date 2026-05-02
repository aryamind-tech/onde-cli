# onde-cli


## Status

v1 launch. Apache 2.0 (open). Operator CLI.

The operator command-line interface for [Onde](https://github.com/onde/onde) —
the cryptographic event store.

`onde-cli` ships under **Apache 2.0** so operators can freely embed and
automate it inside their own pipelines (the commercial Onde core is BUSL
1.1 — this repository is deliberately a separate distribution).

This 0.1.0 scaffold contains the picocli framework and the SPI hook for
auto-discovered subcommands. Subcommands themselves (`tag`, `trust`,
`migrate`, `lifecycle`, witness wrapper) are added incrementally in
follow-up commits.

## Build

Requirements:

- JDK 21 (Temurin or any OpenJDK 21+)
- Maven 3.9+

```sh
mvn clean package
./target/onde --version
./target/onde --help
```

`mvn package` produces a single executable file at `target/onde`: a fat
jar with a small POSIX shell stub prepended so it runs directly on Linux
and macOS. On Windows, run it as `java -jar target/onde`.

The binary name is set in one place — the `<onde.binary.name>` property
in `pom.xml`. Change it there and the shade plugin and launcher
assembly both pick it up.

## Planned subcommands

These are sketched in the Onde technical spec (T33 §22.3 and T27 §18.2)
and will be added one at a time. The signatures below are the target
shape, not yet implemented:

```sh
# Tagging — name a position in a log so it can be cited later
onde tag create   --log=payments --at=a3f9c2d --name=2026-Q1-close
onde tag list     --log=payments

# Trust — out-of-band cross-organisation contact cards (T27)
onde trust add    payment-processor.onde
onde trust list
onde trust revoke acme

# Migrate — move a producer's authoritative shard between nodes
onde migrate      --producer=payment-service --to=node-3

# Lifecycle — operator control of the local node
onde start        --data-dir=/var/onde --port=7000
onde join         --backup=node2:7001
onde status
onde snapshot     --id=snap-001
onde replay       --log=payments --from=a3f9c2d

# Witness wrapper — produce / verify offline cryptographic proofs
onde witness      --log=payments --from=2026-01-01 --output=proof.owp
onde verify       --proof=proof.owp
onde contract     verify --trigger=... --obligation=... --within=PT24H \
                         --output=p.owp

# Key rotation
onde rotate-key   --producer=payment-service --new-key=new.pem
```

## Adding a subcommand

Subcommands are discovered at runtime via `ServiceLoader`. To add one:

1. Create a picocli `@Command`-annotated class, e.g. `TagCommand`.
2. Implement `io.onde.cli.spi.OndeSubcommand` in a small adapter that
   returns a new `TagCommand` from `command()`.
3. Register the adapter's fully-qualified class name in
   `src/main/resources/META-INF/services/io.onde.cli.spi.OndeSubcommand`.

The shade plugin's `ServicesResourceTransformer` merges service files
across modules, so subcommands packaged as separate jars compose
cleanly.

## License

Apache License 2.0 — see [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).
