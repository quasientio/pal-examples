package com.quasient.pal.examples.petclinic;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class PetResourceTest {

    @Test
    public void testListPetsForOwner() {
        given()
            .when().get("/api/owners/6/pets")
            .then()
                .statusCode(200)
                .body("$.size()", is(2));
    }

    @Test
    public void testListPetsForNonexistentOwner() {
        given()
            .when().get("/api/owners/999/pets")
            .then()
                .statusCode(404);
    }

    @Test
    public void testGetPet() {
        given()
            .when().get("/api/owners/1/pets/1")
            .then()
                .statusCode(200)
                .body("name", is("Leo"));
    }

    @Test
    public void testCreatePet() {
        given()
            .contentType("application/json")
            .body("""
                {
                    "name": "Buddy",
                    "birthDate": "2020-05-15",
                    "type": { "id": 2 }
                }
                """)
            .when().post("/api/owners/1/pets")
            .then()
                .statusCode(201)
                .body("name", is("Buddy"));
    }

    @Test
    public void testCreatePetValidationFailure() {
        given()
            .contentType("application/json")
            .body("""
                {
                    "birthDate": "2020-05-15"
                }
                """)
            .when().post("/api/owners/1/pets")
            .then()
                .statusCode(400);
    }
}
