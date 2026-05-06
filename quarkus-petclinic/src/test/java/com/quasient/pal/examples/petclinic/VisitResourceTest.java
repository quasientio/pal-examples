package com.quasient.pal.examples.petclinic;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class VisitResourceTest {

    @Test
    public void testListVisits() {
        // Owner 6, Pet 7 (Samantha) has 2 visits in seed data
        given()
            .when().get("/api/owners/6/pets/7/visits")
            .then()
                .statusCode(200)
                .body("$.size()", is(2));
    }

    @Test
    public void testCreateVisit() {
        given()
            .contentType("application/json")
            .body("""
                {
                    "visitDate": "2024-06-01",
                    "description": "annual checkup"
                }
                """)
            .when().post("/api/owners/1/pets/1/visits")
            .then()
                .statusCode(201)
                .body("description", is("annual checkup"));
    }

    @Test
    public void testCreateVisitValidationFailure() {
        given()
            .contentType("application/json")
            .body("""
                {
                    "visitDate": "2024-06-01"
                }
                """)
            .when().post("/api/owners/1/pets/1/visits")
            .then()
                .statusCode(400);
    }

    @Test
    public void testVisitsForNonexistentPet() {
        given()
            .when().get("/api/owners/1/pets/999/visits")
            .then()
                .statusCode(404);
    }
}
