package se.slticker.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class FavoriteResourceTest {

    private String sessionCookie;

    @BeforeEach
    void setup() {
        // Use unique username to avoid conflicts between tests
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
    void getFavorites_whenEmpty_returnsEmptyList() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/favorites")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }

    @Test
    void addFavorite_withValidData_returnsFavorite() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {
                    "siteId": 1234,
                    "siteName": "Slussen",
                    "lineDesignation": "176",
                    "direction": "Ropsten"
                }
                """)
        .when()
            .post("/api/favorites")
        .then()
            .statusCode(200)
            .body("id", notNullValue())
            .body("siteId", equalTo(1234))
            .body("siteName", equalTo("Slussen"))
            .body("lineDesignation", equalTo("176"))
            .body("direction", equalTo("Ropsten"));
    }

    @Test
    void addFavorite_duplicate_returnsBadRequest() {
        String body = """
            {
                "siteId": 1234,
                "siteName": "Slussen",
                "lineDesignation": "176",
                "direction": "Ropsten"
            }
            """;

        // Add first time
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post("/api/favorites");

        // Add duplicate
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post("/api/favorites")
        .then()
            .statusCode(400);
    }

    @Test
    void getFavorites_afterAdding_returnsFavorites() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {
                    "siteId": 1234,
                    "siteName": "Slussen",
                    "lineDesignation": "176",
                    "direction": "Ropsten"
                }
                """)
        .when()
            .post("/api/favorites");

        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/favorites")
        .then()
            .statusCode(200)
            .body("$", hasSize(1))
            .body("[0].siteName", equalTo("Slussen"));
    }

    @Test
    void deleteFavorite_existing_returnsNoContent() {
        // Add a favorite first
        Long favoriteId = given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {
                    "siteId": 1234,
                    "siteName": "Slussen",
                    "lineDesignation": "176",
                    "direction": "Ropsten"
                }
                """)
        .when()
            .post("/api/favorites")
        .then()
            .extract()
            .jsonPath()
            .getLong("id");

        // Delete it
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .delete("/api/favorites/" + favoriteId)
        .then()
            .statusCode(204);

        // Verify it's gone
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/favorites")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }

    @Test
    void deleteFavorite_nonexistent_returnsNotFound() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .delete("/api/favorites/99999")
        .then()
            .statusCode(404);
    }

    @Test
    void getFavorites_withoutAuth_returnsUnauthorized() {
        given()
        .when()
            .get("/api/favorites")
        .then()
            .statusCode(401);
    }

    @Test
    void addFavorite_withGroup_returnsFavoriteWithGroupId() {
        // Create a group first
        Long groupId = given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Home"}
                """)
        .when()
            .post("/api/groups")
        .then()
            .extract()
            .jsonPath().getLong("id");

        // Add favorite with group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body(String.format("""
                {
                    "siteId": 1234,
                    "siteName": "Slussen",
                    "lineDesignation": "176",
                    "direction": "Ropsten",
                    "groupId": %d
                }
                """, groupId))
        .when()
            .post("/api/favorites")
        .then()
            .statusCode(200)
            .body("groupId", equalTo(groupId.intValue()));
    }

    @Test
    void addFavorite_withInvalidGroup_returnsBadRequest() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {
                    "siteId": 1234,
                    "siteName": "Slussen",
                    "lineDesignation": "176",
                    "direction": "Ropsten",
                    "groupId": 99999
                }
                """)
        .when()
            .post("/api/favorites")
        .then()
            .statusCode(400);
    }

    @Test
    void getFavorites_filterByGroup_returnsOnlyGroupFavorites() {
        // Create a group
        Long groupId = given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Home"}
                """)
        .when()
            .post("/api/groups")
        .then()
            .extract()
            .jsonPath().getLong("id");

        // Add favorite with group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body(String.format("""
                {
                    "siteId": 1234,
                    "siteName": "Slussen",
                    "lineDesignation": "176",
                    "direction": "Ropsten",
                    "groupId": %d
                }
                """, groupId))
        .when()
            .post("/api/favorites");

        // Add favorite without group (default)
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {
                    "siteId": 5678,
                    "siteName": "T-Centralen",
                    "lineDesignation": "14",
                    "direction": "Mörby"
                }
                """)
        .when()
            .post("/api/favorites");

        // Get all favorites
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/favorites")
        .then()
            .statusCode(200)
            .body("$", hasSize(2));

        // Get favorites for specific group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/favorites?groupId=" + groupId)
        .then()
            .statusCode(200)
            .body("$", hasSize(1))
            .body("[0].siteName", equalTo("Slussen"));

        // Get favorites for default group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/favorites?groupId=default")
        .then()
            .statusCode(200)
            .body("$", hasSize(1))
            .body("[0].siteName", equalTo("T-Centralen"));
    }

    @Test
    void deleteGroup_movesFavoritesToDefault() {
        // Create a group
        Long groupId = given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body("""
                {"name": "Home"}
                """)
        .when()
            .post("/api/groups")
        .then()
            .extract()
            .jsonPath().getLong("id");

        // Add favorite with group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .contentType(ContentType.JSON)
            .body(String.format("""
                {
                    "siteId": 1234,
                    "siteName": "Slussen",
                    "lineDesignation": "176",
                    "direction": "Ropsten",
                    "groupId": %d
                }
                """, groupId))
        .when()
            .post("/api/favorites");

        // Delete the group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .delete("/api/groups/" + groupId)
        .then()
            .statusCode(204);

        // Favorite should now be in default group
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/favorites?groupId=default")
        .then()
            .statusCode(200)
            .body("$", hasSize(1))
            .body("[0].siteName", equalTo("Slussen"))
            .body("[0].groupId", nullValue());
    }
}
