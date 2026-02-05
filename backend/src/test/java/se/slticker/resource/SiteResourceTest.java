package se.slticker.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.slticker.client.SLTransportClient;
import se.slticker.dto.SLSite;

import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;

@QuarkusTest
public class SiteResourceTest {

    @InjectMock
    SLTransportClient slTransportClient;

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
    void search_withValidQuery_returnsSites() {
        when(slTransportClient.fetchAllSites()).thenReturn(List.of(
            new SLSite(1, "T-Centralen"),
            new SLSite(2, "Slussen")
        ));

        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .queryParam("query", "Slussen")
        .when()
            .get("/api/sites")
        .then()
            .statusCode(200)
            .body("$", hasSize(greaterThanOrEqualTo(1)))
            .body("name", hasItem("Slussen"));
    }

    @Test
    void search_withoutAuth_returnsUnauthorized() {
        given()
            .queryParam("query", "Slussen")
        .when()
            .get("/api/sites")
        .then()
            .statusCode(401);
    }

    @Test
    void search_withEmptyQuery_returnsEmptyList() {
        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
            .queryParam("query", "")
        .when()
            .get("/api/sites")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }
}
