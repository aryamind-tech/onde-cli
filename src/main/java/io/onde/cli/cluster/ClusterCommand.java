/*
 * Copyright (c) 2026 Aryamind SARL. All rights reserved.
 *
 * This file is part of Onde commercial software.
 * Use is governed by the proprietary license at the repository root
 * (see LICENSE file). Commercial license terms apply.
 *
 * Unauthorized copying, distribution, modification, or use of this
 * file, via any medium, is strictly prohibited.
 */
package io.onde.cli.cluster;

import java.io.PrintWriter;
import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

/**
 * {@code onde cluster join} — operator-side helper for adding a new node to an existing cluster per
 * D46.4 (prompt 09.10). v0.1.0 implements this as a guidance command rather than a network fetch:
 * the actual trust establishment happens at first mTLS handshake when both nodes have {@code
 * clusterJoinAllowed=true}; the operator pattern is to flip the flag, start the new node, verify
 * trust established, then flip the flag back.
 *
 * <p>Future versions (post-v0.1.0) may add a real RPC-driven log fetch + replay path. The substrate
 * is in place — {@link io.onde.store.internal.crypto.NodeTrustLog#appendExternal} accepts pre-built
 * events from peers — but the gRPC service surface for cluster-wide trust log replication is not in
 * v0.1.0 scope.
 */
@Command(
        name = "cluster",
        description = "Cluster-management commands.",
        mixinStandardHelpOptions = true,
        subcommands = {ClusterCommand.Join.class})
public final class ClusterCommand {

    @Command(
            name = "join",
            description =
                    "Print the operator runbook for joining this node to an existing cluster"
                            + " (D46.4).",
            mixinStandardHelpOptions = true)
    public static final class Join implements Callable<Integer> {

        @Spec CommandLine.Model.CommandSpec spec;

        @Option(
                names = "--bootstrap",
                required = true,
                description =
                        "host:port of an existing cluster node to bootstrap from (used in the"
                                + " printed runbook).")
        String bootstrap;

        @Override
        public Integer call() {
            PrintWriter out = spec.commandLine().getOut();
            out.println("Cluster join runbook (D46.4):");
            out.println();
            out.printf("  1. On the bootstrap node (%s):%n", bootstrap);
            out.println("       Set tlsConfig.clusterJoinAllowed=true and restart the node.");
            out.println();
            out.println("  2. On THIS node:");
            out.println(
                    "       Set tlsConfig.clusterJoinAllowed=true and start the node with"
                            + " tlsEnabled=true.");
            out.println(
                    "       Initiate any cluster RPC against the bootstrap node — the mTLS"
                            + " handshake establishes mutual trust on first contact (TOFC) and"
                            + " writes node.trust-established events to both nodes' trust"
                            + " chains.");
            out.println();
            out.println("  3. Verify trust on both sides:");
            out.println("       onde trust list-nodes --data-dir <data-dir>");
            out.println();
            out.println("  4. After trust is established on both sides:");
            out.println(
                    "       Flip tlsConfig.clusterJoinAllowed=false on BOTH nodes (closes the"
                            + " TOFC window — only previously-trusted peers connect from now"
                            + " on).");
            out.println();
            out.println(
                    "Note: v0.1.0 does not yet automate the join via a network RPC. The mTLS"
                            + " handshake itself is the join mechanism (D46.2 strategy +"
                            + " D46.4).");
            out.flush();
            return 0;
        }
    }
}
