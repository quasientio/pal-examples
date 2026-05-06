# Quarkus Petclinic (PAL Example)

A REST API implementation of the classic Petclinic application using Quarkus, demonstrating PAL integration with a modern Java framework and Gradle build.

## What this demonstrates

- **CDI** — dependency injection via Quarkus ArC
- **RESTEasy Reactive** — JSON REST endpoints with Jackson serialization
- **Hibernate ORM with Panache** — Active Record persistence pattern (no repository boilerplate)
- **Bean Validation** — request body validation with Jakarta Validation
- **H2 database** — in-memory dev database with seed data
- **Quarkus profiles** — `%postgres` profile for PostgreSQL
- **Gradle Kotlin DSL** — build configuration (contrast with Maven-based `spring-petclinic`)
- **PAL weaving** — AspectJ compile-time weaving integrated into the Gradle build

## Prerequisites

- Java 17+
- PAL installed and on `PATH` (`pal help` works)

## Build

```bash
# Build with PAL weaving (default)
./gradlew build

# Build without weaving
./gradlew build -x weaveClasses
```

The build produces an uber-jar at `build/quarkus-petclinic-0.1.0-runner.jar`.

## Run

### Without PAL (build with `-x weaveClasses`)

```bash
java -jar build/quarkus-petclinic-0.1.0-runner.jar
```

### With PAL (local WAL recording)

```bash
pal run --service-thread "executor-thread-.*" \
  --wal file:/tmp/quarkus-petclinic-wal \
  -jar build/quarkus-petclinic-0.1.0-runner.jar
```

### With PAL (distributed mode)

Requires etcd running:

```bash
pal run --name quarkus-petclinic --as-service \
  --service-thread "executor-thread-.*" \
  -jar build/quarkus-petclinic-0.1.0-runner.jar
```

The application starts on **http://localhost:8080**.

## API Endpoints

### Owners

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/owners` | List all owners |
| `GET` | `/api/owners?lastName=Davis` | Search owners by last name |
| `GET` | `/api/owners/{id}` | Get owner by ID |
| `POST` | `/api/owners` | Create owner |
| `PUT` | `/api/owners/{id}` | Update owner |
| `DELETE` | `/api/owners/{id}` | Delete owner |

### Pets

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/owners/{ownerId}/pets` | List pets for owner |
| `GET` | `/api/owners/{ownerId}/pets/{petId}` | Get pet |
| `POST` | `/api/owners/{ownerId}/pets` | Add pet to owner |
| `PUT` | `/api/owners/{ownerId}/pets/{petId}` | Update pet |
| `DELETE` | `/api/owners/{ownerId}/pets/{petId}` | Delete pet |

### Visits

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/owners/{ownerId}/pets/{petId}/visits` | List visits |
| `POST` | `/api/owners/{ownerId}/pets/{petId}/visits` | Record visit |

### Pet Types

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/pettypes` | List all pet types |
| `GET` | `/api/pettypes/{id}` | Get pet type by ID |

## Demo: Record and Exercise

This walkthrough records a session to the WAL while exercising the REST API.

### 1. Build

```bash
./gradlew build
```

### 2. Start recording

```bash
pal run --service-thread "executor-thread-.*" \
  --wal file:/tmp/quarkus-petclinic-wal \
  -jar build/quarkus-petclinic-0.1.0-runner.jar
```

### 3. Exercise the API

In a separate terminal. To run the full sequence in one go, use
`bin/demo-session.sh` (pass `0` for no pacing). The manual walkthrough
below is equivalent.

```bash
BASE=http://localhost:8080/api
```

**List existing owners** (seed data):

```bash
curl -s "$BASE/owners" | python3 -m json.tool
```

**Search by last name:**

```bash
curl -s "$BASE/owners?lastName=Davis" | python3 -m json.tool
```

**Register a new owner — Alice Wonderland:**

```bash
curl -s -X POST "$BASE/owners" \
  -H 'Content-Type: application/json' \
  -d '{
    "firstName": "Alice",
    "lastName": "Wonderland",
    "address": "1 Rabbit Hole Lane",
    "city": "Oxford",
    "telephone": "5551234567"
  }' | python3 -m json.tool
```

Note the `id` in the response (e.g. `11`). Use it in place of `$ALICE_ID` below.

**Look up available pet types:**

```bash
curl -s "$BASE/pettypes" | python3 -m json.tool
```

**Add a cat named Cheshire to Alice:**

```bash
curl -s -X POST "$BASE/owners/$ALICE_ID/pets" \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "Cheshire",
    "birthDate": "2023-03-15",
    "type": { "id": 1 }
  }' | python3 -m json.tool
```

**Add a lizard named Bill to Alice:**

```bash
curl -s -X POST "$BASE/owners/$ALICE_ID/pets" \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "Bill",
    "birthDate": "2026-07-01",
    "type": { "id": 3 }
  }' | python3 -m json.tool
```

Note the pet IDs from the responses (e.g. `$CHESHIRE_ID`, `$BILL_ID`).

**Record visits:**

```bash
# Annual checkup for Cheshire
curl -s -X POST "$BASE/owners/$ALICE_ID/pets/$CHESHIRE_ID/visits" \
  -H 'Content-Type: application/json' \
  -d '{"visitDate": "2026-04-05", "description": "annual checkup"}' \
  | python3 -m json.tool

# Vaccination for Cheshire
curl -s -X POST "$BASE/owners/$ALICE_ID/pets/$CHESHIRE_ID/visits" \
  -H 'Content-Type: application/json' \
  -d '{"visitDate": "2026-04-05", "description": "rabies vaccination"}' \
  | python3 -m json.tool

# New patient exam for Bill
curl -s -X POST "$BASE/owners/$ALICE_ID/pets/$BILL_ID/visits" \
  -H 'Content-Type: application/json' \
  -d '{"visitDate": "2026-04-05", "description": "new patient exam"}' \
  | python3 -m json.tool
```

**Update Alice's address:**

```bash
curl -s -X PUT "$BASE/owners/$ALICE_ID" \
  -H 'Content-Type: application/json' \
  -d '{
    "firstName": "Alice",
    "lastName": "Wonderland",
    "address": "42 Looking Glass Ave",
    "city": "Oxford",
    "telephone": "5551234567"
  }' | python3 -m json.tool
```

**View Alice's full record** (owner + pets + visits):

```bash
curl -s "$BASE/owners/$ALICE_ID" | python3 -m json.tool
```

### 4. Inspect the WAL

```bash
pal log index file:/tmp/quarkus-petclinic-wal
pal log print file:/tmp/quarkus-petclinic-wal --tree
```

Every CDI bean method, Hibernate operation, and request-handling call appears
as a message.

### 5. Stop the app

Press `Ctrl+C` in the terminal running `pal run`.

## PostgreSQL Profile

To run against PostgreSQL instead of H2:

```bash
java -Dquarkus.profile=postgres -jar build/quarkus-petclinic-0.1.0-runner.jar
```

Configure the connection in `application.properties` under the `%postgres.` prefix.

## Comparison with spring-petclinic

| | spring-petclinic | quarkus-petclinic |
|---|---|---|
| Framework | Spring Boot 3.2 | Quarkus 3.17 |
| Build tool | Maven | Gradle (Kotlin DSL) |
| API style | Thymeleaf templates | REST/JSON |
| Persistence | Spring Data JPA | Panache Active Record |
| DI | Spring IoC | CDI (ArC) |
| Packaging | Spring Boot fat jar | Quarkus uber-jar |
