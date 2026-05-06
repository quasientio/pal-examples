# FraudWatch — Transaction Risk Monitor

## What Is This?

FraudWatch is a real-time transaction risk scoring dashboard, the kind of
tool a **fraud analyst at a bank or payment processor** uses to monitor a
customer's card activity.

The data flowing through the dashboard represents **credit- and debit-card
transactions for a single account holder** — grocery runs, coffee shops,
online subscriptions, ATM withdrawals, and wire transfers.  Every
transaction is evaluated by a rule engine that assigns a composite risk
score (0–1) based on:

| Rule | What It Detects |
|------|----------------|
| **Amount Threshold** | Unusually large purchases or withdrawals |
| **Category Risk** | Inherently risky merchant types (ATM, wire transfer) |
| **High Frequency** | Elevated transaction volume on the account |

Each transaction is classified as **APPROVE**, **REVIEW**, or **FLAG** and
colour-coded (green / yellow / red / purple) so the analyst can spot
anomalies instantly.

## Why PAL Makes This Interesting

FraudWatch stores **nothing on disk** — no database, no files.  All state
lives in memory.  The only durable record is PAL's Write-Ahead Log (WAL),
which captures every domain operation and its return value.

This means:

* **The WAL is your database.**  Replay the WAL and the dashboard
  reconstructs itself from scratch — every transaction, every risk score,
  every chart bar.
* **The WAL is your audit trail.**  Every scoring decision is recorded with
  full context.
* **The WAL is your debugger.**  Attach a debugger during replay and
  step through the exact sequence that produced a suspicious score.

## Quick Start

### Prerequisites

* Java 17+
* PAL installed and on `PATH` (`pal help` works)

### Build

```bash
# Without PAL weaving (run standalone with ./mvnw javafx:run)
./mvnw clean compile

# With PAL weaving — builds uber jar for pal run / pal replay
./mvnw clean package -Pweave -DskipTests
```

### Run Standalone (no PAL)

```bash
./mvnw javafx:run
```

### Record a Session with PAL

```bash
pal run --fx-thread --wal file:/tmp/fraudwatch-wal \
  -jar target/fraudwatch-0.1.0.jar
```

1. Click **Load Sample Data** — a preview pane appears with 20 transactions.
2. Click **Confirm Import** — the dashboard populates.
3. Click **+ Add Transaction** — the manual entry form appears.
4. Enter `5000`, `Suspicious ATM`, `ATM` and click **Submit**.
5. Enter `-10`, `Bad`, `GROCERY` and click **Submit** — see the validation
   error.
6. Correct to `10`, `Corner Store`, `GROCERY` and click **Submit**.
7. Close the window (or press ESC to close the form).

### Replay the Session

```bash
pal replay --fx-thread --delay 30 \
  --shield-io --shield-fx \
  --wal file:/tmp/fraudwatch-wal \
  -jar target/fraudwatch-0.1.0.jar
```

* `--delay 30` — 30 ms pause between operations so the UI is visible
* `--shield-io` — stubs I/O and time calls to avoid divergence during replay
* `--shield-fx` — prevents duplicate JavaFX toolkit initialization

Watch the dashboard reconstruct itself: the import preview flashes, all 20
transactions appear in the feed, charts draw, metrics tick — then the
manual entries replay one by one, including the validation error.  Every
state change is driven from the WAL, not from user input.

### Inspect the WAL

```bash
# Summary
pal log index file:/tmp/fraudwatch-wal

# Full operation tree
pal log print file:/tmp/fraudwatch-wal --tree

# Single operation with return value
pal log print file:/tmp/fraudwatch-wal -o 42 --with-return --full
```

### Run with Interception (Distributed Mode)

To enable dynamic interception (e.g., from [fraudwatch-cli](../fraudwatch-cli/)),
you need etcd running and the `--interceptable` flag.

Start etcd:

```bash
../infra/start.sh
```

Then run:

```bash
pal run --fx-thread \
  -d localhost:2379 \
  --name fraudwatch \
  --json-rpc 5567 \
  --interceptable \
  --rpc-default-action ALLOW \
  -jar target/fraudwatch-0.1.0.jar
```

This registers the peer as `fraudwatch` in the PAL directory (etcd) and opens a
JSON-RPC port for remote calls.

When done, stop etcd:

```bash
../infra/stop.sh
```

## Project Structure

```
src/main/java/com/quasient/pal/examples/fraudwatch/
├── FraudWatchApp.java              JavaFX Application
├── Launcher.java                   Non-Application entry point
├── model/
│   ├── Transaction.java            Value object
│   ├── RiskAssessment.java         Score + rules + decision
│   └── RiskLevel.java              LOW / MEDIUM / HIGH / CRITICAL
├── engine/
│   ├── FraudRule.java              Rule interface
│   ├── AmountThresholdRule.java    Flags large amounts
│   ├── CategoryRiskRule.java       Flags risky merchant types
│   ├── HighFrequencyRule.java      Flags elevated volume
│   └── RiskEngine.java             Composite scorer
├── service/
│   ├── TransactionService.java     Orchestrator
│   └── FileImportService.java      CSV parser
└── controller/
    └── DashboardController.java    UI ↔ domain bridge
```
