# CafeFlow Offers

Intercept callback companion to [CafeFlow](../cafeflow/) that applies a
temporary "Happy Hour" promotion -- 50% off all menu items -- via PAL's
dynamic interception.

## What This Demonstrates

CafeFlow Offers is a plain Java callback handler (no weaving, no main class).
It runs as a PAL peer in service mode and provides:

1. An AROUND intercept on `MenuItem.getPrice()` that halves the return value
2. A YAML bundle (`happy-hour.yaml`) with a 1-hour TTL

Because `getPrice()` is the single source of truth for all price calculations
in CafeFlow (sidebar total, order total, order cards, revenue stats), one
intercept propagates the discount through the entire application -- without
modifying CafeFlow's source code.

The callback class is 10 lines of logic:

```java
public static InterceptCallbackResponse halfPrice(InterceptContext ctx) throws Exception {
    ProceedResult result = ctx.proceed();
    double originalPrice = (double) result.getReturnValue();
    ctx.setReturnValue(originalPrice / 2.0);
    return new InterceptCallbackResponse();
}
```

## Prerequisites

* Java 17+
* PAL installed and on `PATH` (`pal help` works)
* Docker (for etcd)

## Build

```bash
./mvnw clean compile
```

## Run

Start etcd:

```bash
../infra/start.sh
```

Start CafeFlow in distributed mode with interception enabled (see
[CafeFlow README](../cafeflow/README.md) for details):

```bash
cd ../cafeflow
pal run --fx-thread \
  -d localhost:2379 \
  --name cafeflow \
  --interceptable \
  --wal file:/tmp/cafeflow-wal \
  -jar target/cafeflow-0.1.0.jar
```

Start the offers peer (no main class -- runs in service mode).  It needs
`--zmq-rpc` to receive callback invocations from the intercepted CafeFlow
peer:

```bash
cd ../cafeflow-offers
pal run -d localhost:2379 --name offers --zmq-rpc auto -cp target/classes
```

Both peers must be registered before applying the bundle (the apply command
verifies that the callback peer exists):

```bash
pal intercept apply -d localhost:2379 happy-hour.yaml
```

All menu item prices in CafeFlow are now halved.  Place an order to see the
discount reflected in the sidebar, order cards, and revenue stats.

Remove the intercept to restore normal prices:

```bash
pal intercept rm -d localhost:2379 --bundle happy-hour
```

When done, stop etcd:

```bash
../infra/stop.sh
```

## Project Structure

```
cafeflow-offers/
  pom.xml                  Depends on pal-api only
  happy-hour.yaml          Intercept bundle (AROUND MenuItem.getPrice, 1h TTL)
  src/main/java/.../
    HappyHourCallback.java Callback handler: halfPrice()
```

## Design Notes

- **Separate peer**: The callback runs on its own peer, not inside CafeFlow.
  This keeps CafeFlow's source free of PAL imports and avoids self-intercept
  deadlocks.
- **Single intercept point**: `MenuItem.getPrice()` is called everywhere
  prices are computed, so one intercept is sufficient.
- **TTL**: The bundle defaults to a 1-hour TTL.  The intercept auto-expires
  in etcd after that period without manual cleanup.
