package se.slticker.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.slticker.client.SLTransportClient;
import se.slticker.dto.SLDeparture;

import java.util.List;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;

@QuarkusTest
public class DepartureResourceTest {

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
    void getDepartures_withValidSiteId_returnsDepartures() {
        when(slTransportClient.fetchDepartures(1234)).thenReturn(List.of(
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "5 min", "10:00", "10:05"),
            new SLDeparture(new SLDeparture.SLLine("4", "TRAM"), "Södra station", "3 min", "10:02", "10:03")
        ));

        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/sites/1234/departures")
        .then()
            .statusCode(200)
            .body("$", hasSize(2))
            .body("[0].lineDesignation", equalTo("176"))
            .body("[0].destination", equalTo("Ropsten"));
    }

    @Test
    void getDepartures_withoutAuth_returnsUnauthorized() {
        given()
        .when()
            .get("/api/sites/1234/departures")
        .then()
            .statusCode(401);
    }

    @Test
    void getDepartures_withNoResults_returnsEmptyList() {
        when(slTransportClient.fetchDepartures(9999)).thenReturn(List.of());

        given()
            .cookie("SLTICKER_SESSION", sessionCookie)
        .when()
            .get("/api/sites/9999/departures")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }
}
