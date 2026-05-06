# Demo Script for PAL

(optional: source ../.env.pal)

1. `./gradlew clean build`
2. Terminal 1 — start app with WAL recording:
   ```bash
   pal run --service-thread "executor-thread-.*" \
     --wal file:/tmp/quarkus-petclinic-wal \
     -jar build/quarkus-petclinic-0.1.0-runner.jar
   ```
3. Terminal 2 — exercise the API:
   ```bash
   bin/demo-session.sh
   ```
4. Inspect application state:
   ```bash
   curl -s http://localhost:8080/api/owners | python3 -m json.tool
   ```
5. Stop the app (Ctrl-C in terminal 1).

The demo script pauses 1 second between requests by default (pass 0 for fast: `bin/demo-session.sh 0`). Each step prints a label and the JSON response so the audience can follow along.
