# Hello World

The simplest app.

### Prerequisites

* Java 17+
* PAL installed and on `PATH` (`pal help` works)

### Build and run options

#### Running HelloWorld with plain `java`:
* build: `./mvnw compile`
* run: `java -cp target/classes/ com.quasient.pal.examples.HelloWorld`

#### with `pal run` - quantization enabled (triggered in `package` phase):
* build: `./mvnw package`
* run -cp: `pal run -cp target/classes/ com.quasient.pal.examples.HelloWorld`
*  OR run -jar: `pal run -jar target/HelloWorld*.jar`

#### with `pal run` - WAL-enabled:
```bash
pal run --wal file:hello-world.wal -cp target/classes/ com.quasient.pal.examples.HelloWorld

# see what happened
pal log print file:hello-world.wal --json
```
