# FraudWatch CLI

CLI companion to [FraudWatch](../fraudwatch/) that bulk-imports transactions
into a running FraudWatch peer via PAL's RpcChain DSL.

## What This Demonstrates

FraudWatch CLI is a plain Java program (no weaving, no PAL runtime). It uses
PAL's **pal-client** library to:

1. Connect to the PAL directory (etcd) and discover the `fraudwatch` peer
2. Open a JSON-RPC channel to the peer via `ThinPeer`
3. Send a chain of RPC calls using `RpcChain` — a fluent DSL for multi-step
   remote invocations

Each transaction is submitted by calling
`DashboardController.getInstance()` → `.submitManualTransaction(...)` on the
remote peer.  The dashboard updates in real time as transactions arrive.

## Prerequisites

* Java 17+
* PAL installed and on `PATH` (`pal help` works)
* Docker (for etcd)

## Build

```bash
./mvnw clean package
```

## Run

Start etcd:

```bash
../infra/start.sh
```

Start a FraudWatch peer in distributed mode (see
[Run with Interception](../fraudwatch/README.md#run-with-interception-distributed-mode)
in the FraudWatch README for details):

```bash
cd ../fraudwatch
pal run --fx-thread \
  -d localhost:2379 \
  --name fraudwatch \
  --json-rpc 5567 \
  --interceptable \
  --rpc-default-action ALLOW \
  -jar target/fraudwatch-0.1.0.jar
```

In a second terminal, run the CLI to import transactions:

```bash
cd ../fraudwatch-cli
./mvnw exec:java
```

The CLI loads `transactions-bulk.csv` from its resources and submits each
transaction via RPC.  Progress and risk assessments print to the console.

When done, stop etcd:

```bash
../infra/stop.sh
```
