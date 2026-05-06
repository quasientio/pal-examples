package com.quasient.pal.examples.petclinic;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class OwnerResourceTest {

    @Test
    public void testListOwners() {
        given()
            .when().get("/api/owners")
            .then()
                .statusCode(200)
                .body("$.size()", greaterThan(0));
    }

    @Test
    public void testGetOwner() {
        given()
            .when().get("/api/owners/1")
            .then()
                .statusCode(200)
                .body("firstName", is("George"))
                .body("lastName", is("Franklin"));
    }

    @Test
    public void testGetOwnerNotFound() {
        given()
            .when().get("/api/owners/999")
            .then()
                .statusCode(404);
    }

    @Test
    public void testSearchByLastName() {
        given()
            .queryParam("lastName", "Davis")
            .when().get("/api/owners")
            .then()
                .statusCode(200)
                .body("$.size()", is(2))
                .body("lastName", everyItem(is("Davis")));
    }

    @Test
    public void testSearchByLastNameNotFound() {
        given()
            .queryParam("lastName", "Nonexistent")
            .when().get("/api/owners")
            .then()
                .statusCode(200)
                .body("$.size()", is(0));
    }

    @Test
    public void testCreateOwner() {
        given()
            .contentType("application/json")
            .body("""
                {
                    "firstName": "Sam",
                    "lastName": "Schultz",
                    "address": "4, Evans Street",
                    "city": "Wollongong",
                    "telephone": "4444444444"
                }
                """)
            .when().post("/api/owners")
            .then()
                .statusCode(201)
                .body("firstName", is("Sam"));
    }

    @Test
    public void testCreateOwnerValidationFailure() {
        given()
            .contentType("application/json")
            .body("{}")
            .when().post("/api/owners")
            .then()
                .statusCode(400);
    }

    @Test
    public void testUpdateOwner() {
        given()
            .contentType("application/json")
            .body("""
                {
                    "firstName": "George",
                    "lastName": "Franklin",
                    "address": "999 New Address",
                    "city": "Madison",
                    "telephone": "6085551023"
                }
                """)
            .when().put("/api/owners/1")
            .then()
                .statusCode(200)
                .body("address", is("999 New Address"));
    }
}
