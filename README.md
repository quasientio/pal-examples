# PAL Examples

Example projects demonstrating [PAL](https://github.com/quasientio/pal).

## Examples

| Project | Description | Build | Showcases |
|---------|-------------|-------|-----------|
| [hello-world](hello-world/) | Minimal single-class app | Maven | WAL |
| [hello-people](hello-people/) | Inheritance, interfaces, and field access | Gradle | WAL, replay, RPC, intercepts |
| [fraudwatch](fraudwatch/) | JavaFX transaction risk scoring dashboard | Maven | JavaFX, WAL as database, replay |
| [fraudwatch-cli](fraudwatch-cli/) | Bulk-import transactions via RPC | Maven | RPC client (ThinPeer, RpcChain) |
| [cafeflow](cafeflow/) | JavaFX cafe point-of-sale | Maven | JavaFX, WAL, deterministic replay |
| [cafeflow-offers](cafeflow-offers/) | Happy Hour discount via interception | Maven | Intercept callback, AROUND, TTL |
| [spring-petclinic](spring-petclinic/) | Spring Boot web app (fork of upstream) | Maven | Spring Boot, weaving |
| [quarkus-petclinic](quarkus-petclinic/) | Quarkus REST API with Hibernate/Panache | Gradle | Quarkus, weaving, WAL |

## Prerequisites

- Java 17+
- PAL installed and on `PATH` ([installation guide](https://quasientio.github.io/pal/getting-started/))
- Docker (optional; needed for etcd/Kafka-based examples — see [`infra/`](infra/))

## Getting Started

Each project has its own README with build and run instructions. The simplest starting point:

```bash
cd hello-world
./mvnw package
pal run -cp target/classes/ com.quasient.pal.examples.HelloWorld
```

To run with a Write-Ahead Log:

```bash
pal run --wal file:/tmp/hello.wal -cp target/classes/ com.quasient.pal.examples.HelloWorld
```

## Scaffolding a New Project

Use `pal init` to create a new PAL-enabled project, or instrument an existing one:

```bash
# create new java project 'my-app' with support for PAL
pal init my-app

# OR, set up PAL in an existing project
cd my-app/
pal init
```

See `pal init --help` for options (weaving phase, build tool, etc.).

## Documentation

- **User docs:** [quasientio.github.io/pal](https://quasientio.github.io/pal/)
- **CLI reference:** [quasientio.github.io/pal/cli-reference](https://quasientio.github.io/pal/cli-reference/)
- **API Javadoc:** [javadoc.io/doc/io.quasient.pal](https://javadoc.io/doc/io.quasient.pal)

## License

Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
