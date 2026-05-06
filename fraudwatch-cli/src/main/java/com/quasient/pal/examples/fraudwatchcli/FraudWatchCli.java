package com.quasient.pal.examples.fraudwatchcli;

import io.quasient.pal.cxn.ThinPeer;
import io.quasient.pal.cxn.directory.DirectoryConnectionProvider;
import io.quasient.pal.cxn.directory.PalDirectory;
import io.quasient.pal.common.directory.nodes.PeerInfo;
import io.quasient.pal.messages.types.RpcType;
import io.quasient.pal.dsl.jsonrpc.RpcChain;
import io.quasient.pal.dsl.jsonrpc.RpcChainResult;

import static io.quasient.pal.dsl.jsonrpc.RpcChain.args;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FraudWatchCli {

    record CsvTransaction(double amount, String merchant, String category) {}

    public static void main(String[] cliArgs) throws Exception {

        // Connect to the PAL directory and find the fraudwatch peer
        String palDirectoryUrl = System.getenv().getOrDefault("PAL_DIRECTORY", "localhost:2379");
        DirectoryConnectionProvider directory = new DirectoryConnectionProvider(palDirectoryUrl);
        PalDirectory palDirectory = directory.get().orElseThrow();

        PeerInfo peer = palDirectory.listPeers().stream()
                .filter(p -> "fraudwatch".equals(p.getName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Peer 'fraudwatch' not found"));

        ThinPeer thinPeer = new ThinPeer()
                .withUuid(UUID.randomUUID())
                .withDirectoryProvider(directory)
                .withInitialPeer(peer)
                .withOutboundRpcType(RpcType.JSON_RPC)
                .init();

        // Load transactions from CSV
        List<CsvTransaction> transactions = loadTransactions("/transactions-bulk.csv");
        System.out.printf("Loaded %d transactions%n", transactions.size());

        try {
            int processed = 0;
            int errors = 0;

            for (int i = 0; i < transactions.size(); i++) {
                CsvTransaction csv = transactions.get(i);
                String txId = String.format("IMP-%04d", i + 1);

                try {
                    RpcChain chain = new RpcChain(thinPeer);

                    chain
                        .callStatic(
                                "com.quasient.pal.examples.fraudwatch.controller.DashboardController",
                                "getInstance", "ctrl")
                        .with("ctrl")
                        .onFxThread()
                        .call("submitManualTransaction", "result",
                                args(String.valueOf(csv.amount()),
                                     csv.merchant(), csv.category()))
                        .send();

                    RpcChainResult result = chain.getChainResult();
                    processed++;

                    Object assessment = result.getValue("result");
                    if (assessment != null) {
                        System.out.printf("  [%s] %7.2f %-25s %-15s -> %s%n",
                                txId, csv.amount(), csv.merchant(),
                                csv.category(), assessment);
                    }

                    if ((i + 1) % 100 == 0) {
                        System.out.printf("  --- Processed %d / %d ---%n",
                                i + 1, transactions.size());
                    }
                } catch (Exception e) {
                    errors++;
                    System.err.printf("  Error processing %s: %s%n",
                            txId, e.getMessage());
                }
            }

            System.out.printf("%nDone. Processed: %d, Errors: %d%n", processed, errors);
        } finally {
            thinPeer.close();
            palDirectory.close();
        }

        // Vert.x watchdog/event-loop and jetcd pool threads are non-daemon and
        // can keep the JVM alive for ~15s under exec:java. The CLI's job is
        // done — exit cleanly so the demo doesn't show shutdown noise.
        System.exit(0);
    }

    private static List<CsvTransaction> loadTransactions(String resourcePath) throws Exception {
        List<CsvTransaction> transactions = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        FraudWatchCli.class.getResourceAsStream(resourcePath)))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", 3);
                if (parts.length < 3) continue;
                double amount = Double.parseDouble(parts[0].trim());
                String merchant = parts[1].trim();
                String category = parts[2].trim();
                transactions.add(new CsvTransaction(amount, merchant, category));
            }
        }
        return transactions;
    }
}
