# Hello People

A step up from [Hello World](../hello-world/): inheritance, interfaces, field
access, and i18n — all of which PAL quantizes into messages.

## What This Demonstrates

Plain Java code — no PAL imports, no annotations. Under PAL, every operation
becomes a message:

- **Constructors**: `new HelloPeople("FR")` → constructor message
- **Interface dispatch**: `greeter.greet(name)` via `Greeter` → method message
- **Inherited methods**: `greeter.setLocale("ES")` from `Polyglot` → method message
- **Field access**: `instanceGreetingCount++`, `totalGreetings++` → field-write messages

This same code — unchanged — runs locally, records to a WAL, replays
deterministically, serves RPC calls, and has its methods intercepted at runtime.

## Prerequisites

* Java 17+
* PAL installed and on `PATH` (`pal help` works)
* Docker (for [distributed](#distributed) sections — see [`infra/`](../infra/))

## Build

```bash
./gradlew build
```

## Build and Run

### Plain `java` (no quantization)

#### Build
```bash
./gradlew classes
```

#### Run
```bash
java -cp 'build/classes/java/main:build/resources/main' com.quasient.pal.examples.HelloPeople Tom Jerry
```

### With `pal run` (quantization enabled)

#### Build
```bash
./gradlew build
```

#### Run
```bash
pal run -jar build/libs/hello-people-*.jar Tom Jerry
```

Output is identical — under the hood, every operation is now a message.

## Write-Ahead Log

### Record

```bash
pal run --wal file:hello-people.wal -jar build/libs/hello-people-*.jar Tom Jerry
```

### Print the log

```bash
pal log print file:hello-people.wal --tree

# as json
pal log print file:hello-people.wal --json
```

Every constructor, method call, and field write appears as a message.
Use `--tree` for a nested view, or `--full` for complete details.

### Replay

```bash
pal replay --wal file:hello-people.wal -jar build/libs/hello-people-*.jar Tom Jerry
```

Same output, reconstructed entirely from the log. Replay re-executes
`main()` with the same arguments — the WAL verifies every operation
and supplies return values, but control flow is driven by the live code.

## Distributed

Source env variables (saves us from typing `-d localhost:2379` in next commands)
```bash
source ../.env.pal
```

Start etcd:

```bash
../infra/start.sh etcd
```

### RPC

No service layer, no API code — PAL makes every method remotely callable.

**Terminal 1** — start the peer:

```bash
pal run --as-service --name hello-people \
  --json-rpc 5567 --rpc-default-action ALLOW \
  -jar build/libs/hello-people-*.jar
```

**Terminal 2** — call `main` on the running peer:

```bash
pal peer call hello-people com.quasient.pal.examples.HelloPeople Alice Bob
```

The greetings appear in Terminal 1.

### Intercepts

Register a callback on `greet` — without touching the application code.

**Terminal 1** — start the peer (interceptable):

```bash
pal run --as-service --name hello-people \
  --json-rpc 5567 --interceptable --rpc-default-action ALLOW \
  -jar build/libs/hello-people-*.jar
```

**Terminal 2** — start the callback peer:

```bash
pal run --name monitor --zmq-rpc auto -cp build/classes/java/main
```

**Terminal 3** — register the intercept and trigger it:

```bash
pal intercept apply intercepts.yaml

pal peer call hello-people com.quasient.pal.examples.HelloPeople Alice
```

Terminal 1 prints the greeting; Terminal 2 prints `[intercepted] greet → Alice`.

When done:

```bash
../infra/stop.sh etcd
```

## Expected output

```
Hello Tom!
Hello Jerry!
Hola Tom!
Hola Jerry!
Bonjour Tom!
Bonjour Jerry!

HelloPeople{language='es', instanceGreetingCount=4}
HelloPeople{language='fr', instanceGreetingCount=2}
Total greetings (all instances): 6
```
