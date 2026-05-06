# CafeFlow

A coffee shop point-of-sale and order management system built to demonstrate PAL's deterministic WAL-Replay capability.

## Overview

CafeFlow is a JavaFX application that simulates a cafe order pipeline. Users create orders from a menu and progress them through stages: **New -> Preparing -> Ready -> Completed**. The app tracks revenue and displays live statistics.

The key demo feature: after a session, you can **replay the WAL** and watch the entire UI reconstruct itself from the log -- orders appear, cards move through the pipeline, stats update -- all without any user input.

### Architecture

```
User clicks button
       |
       v (JavaFX event -- NOT in WAL)
  Lambda calls
       |
       v (ENTRY POINT -- captured in WAL)
  CafeFlowController.addItem(LATTE)
       |
       +-> currentItems.add(...)              <- domain logic
       +-> app.refreshCurrentOrder(...)       <- UI update
       |      +-> Platform.runLater(...)      <- FX-safe
       +-> app.addActivityEntry(...)          <- visual trace
              +-> Platform.runLater(...)      <- FX-safe
```

Every user action flows through `CafeFlowController`, which is the WAL entry point. During replay, these methods re-execute, calling the UI-update methods, producing identical visual output.

### Domain Classes

| Class | Responsibility |
|-------|---------------|
| `MenuItem` | Menu item enum: name, price, icon, category |
| `OrderStatus` | Order lifecycle: NEW -> PREPARING -> READY -> COMPLETED |
| `Order` | Collection of items, status, computed total |
| `OrderService` | Order lifecycle management (in-memory) |
| `RevenueTracker` | Statistics: completed orders, revenue, top sellers |
| `CafeFlowController` | Bridge between UI events and domain logic |
| `CafeFlowApp` | JavaFX UI: layout, rendering, animations |

## Building

### Prerequisites

- Java 17+
- PAL installed and on `PATH`

### Build Without PAL Weaving

```bash
./mvnw clean package
```

### Build With PAL Weaving

```bash
./mvnw clean package -Pweave
```

## Running

### Development Mode (No PAL)

```bash
./mvnw javafx:run
```

Or run the JAR directly:

```bash
java -jar target/cafeflow-0.1.0.jar
```

### Recording a Session (With PAL)

Build with weaving enabled, then:

```bash
pal run --fx-thread --wal file:/tmp/cafeflow-wal -jar target/cafeflow-0.1.0.jar
```

Interact with the app: add items, place orders, advance them through the pipeline. Close the window when done.

### Inspecting the WAL

```bash
pal log index file:/tmp/cafeflow-wal
pal log print file:/tmp/cafeflow-wal --tree
```

### Replaying a Session

```bash
pal replay --fx-thread --delay 20 \
  --shield-io --shield-fx \
  --wal file:/tmp/cafeflow-wal \
  -jar target/cafeflow-0.1.0.jar
```

* `--delay 20` — 20 ms pause between operations so the UI is visible
* `--shield-io` — stubs I/O and time calls to avoid divergence during replay
* `--shield-fx` — prevents duplicate JavaFX toolkit initialization

The window opens empty, then every action replays: items appear in the current-order panel, order cards materialize in the pipeline, cards advance through columns, stats tick up, the activity log fills in.

## Demo Script

| Step | Action | What the audience sees |
|------|--------|------------------------|
| 1 | Click **Espresso**, click **Croissant** | Current Order panel shows items |
| 2 | Click **Place Order** | Card #001 fades in to NEW column |
| 3 | Click **Latte**, **Latte**, **Muffin** | Current Order: "Latte x2, Muffin" |
| 4 | Click **Place Order** | Card #002 appears in NEW |
| 5 | Click **Next >** on #001 | Card slides from NEW to PREPARING |
| 6 | Click **Cappuccino**, **Sandwich**, **Place Order** | Card #003 in NEW |
| 7 | Click **Next >** on #002 | #002 -> PREPARING |
| 8 | Click **Next >** on #001 | #001 -> READY |
| 9 | Click **Espresso**, **Place Order** | Card #004 in NEW |
| 10 | Click **Next >** on #001 | #001 -> COMPLETED. Stats update |
| 11 | Advance remaining orders | Pipeline fills visually |
| 12 | Close window | |
| 13 | **Run `pal replay`** | App opens empty, then replays everything |

## Testing

```bash
./mvnw test
```

Runs unit tests for domain classes: `MenuItem`, `OrderStatus`, `Order`, `OrderService`, `RevenueTracker`.

## Project Structure

```
src/main/java/com/quasient/pal/examples/cafeflow/
  App.java                  - Launcher (non-Application class)
  MenuItem.java             - Menu item enum
  OrderStatus.java          - Order lifecycle enum
  Order.java                - Order entity
  OrderService.java         - Order management
  RevenueTracker.java       - Statistics tracking
  CafeFlowController.java   - WAL entry points
  CafeFlowApp.java          - JavaFX UI

src/main/resources/com/quasient/pal/examples/cafeflow/
  styles.css                - Dark theme styling

src/test/java/com/quasient/pal/examples/cafeflow/
  MenuItemTest.java
  OrderStatusTest.java
  OrderTest.java
  OrderServiceTest.java
  RevenueTrackerTest.java
```

## Design Notes

- **No database**: All state is in-memory. The WAL is the persistence layer.
- **No text input**: Menu uses click-to-add tiles, avoiding the "typing not captured" issue.
- **Platform.runLater()**: All UI updates use this for thread safety during both recording and replay.
- **Activity log**: Provides visual narration of every action, making replay more engaging.
