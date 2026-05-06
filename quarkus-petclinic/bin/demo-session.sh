#!/bin/bash
set -e

BASE=${BASE:-http://localhost:8080/api}
DELAY=${1:-1}

label() { echo; echo "=== $1 ==="; }
pretty() { python3 -m json.tool; }
get_id() { python3 -c 'import sys, json; print(json.load(sys.stdin)["id"])'; }

label "List existing owners (seed data)"
curl -s "$BASE/owners" | pretty
sleep "$DELAY"

label "Search owners by last name: Davis"
curl -s "$BASE/owners?lastName=Davis" | pretty
sleep "$DELAY"

label "List pet types"
curl -s "$BASE/pettypes" | pretty
sleep "$DELAY"

label "Register new owner: Alice Wonderland"
ALICE=$(curl -s -X POST "$BASE/owners" \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Alice","lastName":"Wonderland","address":"1 Rabbit Hole Lane","city":"Oxford","telephone":"5551234567"}')
echo "$ALICE" | pretty
ALICE_ID=$(echo "$ALICE" | get_id)
echo "ALICE_ID=$ALICE_ID"
sleep "$DELAY"

label "Add pet: Cheshire (cat) to Alice"
CHESHIRE=$(curl -s -X POST "$BASE/owners/$ALICE_ID/pets" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Cheshire","birthDate":"2023-03-15","type":{"id":1}}')
echo "$CHESHIRE" | pretty
CHESHIRE_ID=$(echo "$CHESHIRE" | get_id)
echo "CHESHIRE_ID=$CHESHIRE_ID"
sleep "$DELAY"

label "Add pet: Bill (lizard) to Alice"
BILL=$(curl -s -X POST "$BASE/owners/$ALICE_ID/pets" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Bill","birthDate":"2026-07-01","type":{"id":3}}')
echo "$BILL" | pretty
BILL_ID=$(echo "$BILL" | get_id)
echo "BILL_ID=$BILL_ID"
sleep "$DELAY"

label "Visit: annual checkup for Cheshire"
curl -s -X POST "$BASE/owners/$ALICE_ID/pets/$CHESHIRE_ID/visits" \
  -H 'Content-Type: application/json' \
  -d '{"visitDate":"2026-04-05","description":"annual checkup"}' | pretty
sleep "$DELAY"

label "Visit: rabies vaccination for Cheshire"
curl -s -X POST "$BASE/owners/$ALICE_ID/pets/$CHESHIRE_ID/visits" \
  -H 'Content-Type: application/json' \
  -d '{"visitDate":"2026-04-05","description":"rabies vaccination"}' | pretty
sleep "$DELAY"

label "Visit: new patient exam for Bill"
curl -s -X POST "$BASE/owners/$ALICE_ID/pets/$BILL_ID/visits" \
  -H 'Content-Type: application/json' \
  -d '{"visitDate":"2026-04-05","description":"new patient exam"}' | pretty
sleep "$DELAY"

label "Update Alice's address"
curl -s -X PUT "$BASE/owners/$ALICE_ID" \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Alice","lastName":"Wonderland","address":"42 Looking Glass Ave","city":"Oxford","telephone":"5551234567"}' | pretty
sleep "$DELAY"

label "Alice's full record (owner + pets + visits)"
curl -s "$BASE/owners/$ALICE_ID" | pretty
