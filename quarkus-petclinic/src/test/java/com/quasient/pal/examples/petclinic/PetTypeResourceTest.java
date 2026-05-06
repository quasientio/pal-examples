package com.quasient.pal.examples.petclinic;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class PetTypeResourceTest {

    @Test
    public void testListPetTypes() {
        given()
            .when().get("/api/pettypes")
            .then()
                .statusCode(200)
                .body("$.size()", is(6));
    }

    @Test
    public void testGetPetType() {
        given()
            .when().get("/api/pettypes/1")
            .then()
                .statusCode(200)
                .body("name", is("cat"));
    }

    @Test
    public void testGetPetTypeNotFound() {
        given()
            .when().get("/api/pettypes/999")
            .then()
                .statusCode(404);
    }
}
