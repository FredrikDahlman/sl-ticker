package se.slticker.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.slticker.entity.User;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class AuthResourceTest {

    @BeforeEach
    @Transactional
    void setup() {
        User.deleteAll();
    }

    @Test
    void register_withValidCredentials_returnsSuccess() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "testuser", "password": "password123"}
                """)
        .when()
            .post("/api/auth/register")
        .then()
            .statusCode(200)
            .body("username", equalTo("testuser"))
            .body("id", notNullValue());
    }

    @Test
    void register_withExistingUsername_returnsBadRequest() {
        // First registration
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "testuser", "password": "password123"}
                """)
        .when()
            .post("/api/auth/register");

        // Second registration with same username
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "testuser", "password": "different"}
                """)
        .when()
            .post("/api/auth/register")
        .then()
            .statusCode(400);
    }

    @Test
    void register_withShortPassword_returnsBadRequest() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "testuser", "password": "ab"}
                """)
        .when()
            .post("/api/auth/register")
        .then()
            .statusCode(400);
    }

    @Test
    void login_withValidCredentials_returnsSuccess() {
        // Register first
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "testuser", "password": "password123"}
                """)
        .when()
            .post("/api/auth/register");

        // Login
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "testuser", "password": "password123"}
                """)
        .when()
            .post("/api/auth/login")
        .then()
            .statusCode(200)
            .body("username", equalTo("testuser"));
    }

    @Test
    void login_withInvalidPassword_returnsUnauthorized() {
        // Register first
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "testuser", "password": "password123"}
                """)
        .when()
            .post("/api/auth/register");

        // Login with wrong password
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "testuser", "password": "wrongpassword"}
                """)
        .when()
            .post("/api/auth/login")
        .then()
            .statusCode(401);
    }

    @Test
    void login_withNonexistentUser_returnsUnauthorized() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {"username": "nonexistent", "password": "password123"}
                """)
        .when()
            .post("/api/auth/login")
        .then()
            .statusCode(401);
    }

    @Test
    void logout_returnsSuccess() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .post("/api/auth/logout")
        .then()
            .statusCode(200);
    }
}
