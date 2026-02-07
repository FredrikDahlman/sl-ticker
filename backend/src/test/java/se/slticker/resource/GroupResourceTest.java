package se.slticker.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.slticker.entity.FavoriteGroup;
import se.slticker.entity.User;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class GroupResourceTest {

    private String sessionCookie;

    @BeforeEach
    @Transactional
    void setup() {
        String username = "testuser_" + UUID.randomUUID().toString().substring(0, 8);

        sessionCookie = given()
            .contentType(ContentType.JSON)
            .body(String.format("""
                {"username": "%s", "password": "password123"}
                """, username))
        .when()
            .post("/api/auth/register")
        .then()
            .statusCode(200)
            .extract()
            .cookie("SLTICKER_SESSION");
    }

    @Test
    void getGroups_returnsEmptyListInitially() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/groups")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }

    @Test
    void createGroup_withValidName_returnsGroup() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Home"}
                """)
        .when()
            .post("/api/groups")
        .then()
            .statusCode(200)
            .body("id", notNullValue())
            .body("name", equalTo("Home"));
    }

    @Test
    void createGroup_withEmptyName_returnsBadRequest() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": ""}
                """)
        .when()
            .post("/api/groups")
        .then()
            .statusCode(400);
    }

    @Test
    void createGroup_withoutAuth_returnsUnauthorized() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Home"}
                """)
        .when()
            .post("/api/groups")
        .then()
            .statusCode(401);
    }

    @Test
    void updateGroup_withValidName_returnsUpdatedGroup() {
        // Create group
        Long groupId = given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Home"}
                """)
        .when()
            .post("/api/groups")
        .then()
            .statusCode(200)
            .extract()
            .jsonPath().getLong("id");

        // Update group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Work"}
                """)
        .when()
            .put("/api/groups/" + groupId)
        .then()
            .statusCode(200)
            .body("name", equalTo("Work"));
    }

    @Test
    void updateGroup_notOwned_returnsNotFound() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Work"}
                """)
        .when()
            .put("/api/groups/99999")
        .then()
            .statusCode(404);
    }

    @Test
    void deleteGroup_owned_returnsNoContent() {
        // Create group
        Long groupId = given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Home"}
                """)
        .when()
            .post("/api/groups")
        .then()
            .statusCode(200)
            .extract()
            .jsonPath().getLong("id");

        // Delete group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .delete("/api/groups/" + groupId)
        .then()
            .statusCode(204);

        // Verify deleted
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/groups")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }

    @Test
    void deleteGroup_notOwned_returnsNotFound() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .delete("/api/groups/99999")
        .then()
            .statusCode(404);
    }

    @Test
    void getGroups_returnsOnlyOwnGroups() {
        // Create a group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Home"}
                """)
        .when()
            .post("/api/groups");

        // Register another user
        String otherSession = given()
            .contentType(ContentType.JSON)
            .body(String.format("""
                {"username": "other_%s", "password": "password123"}
                """, UUID.randomUUID().toString().substring(0, 8)))
        .when()
            .post("/api/auth/register")
        .then()
            .extract()
            .cookie("SLTICKER_SESSION");

        // Other user should see no groups
        given()
            .cookie("SLTICKER_SESSION", otherSession)
        .when()
            .get("/api/groups")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }
}
