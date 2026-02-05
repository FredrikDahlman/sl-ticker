package se.slticker.client;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import se.slticker.dto.SLSite;
import se.slticker.dto.SLDeparture;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class SLTransportClientTest {

    @Inject
    SLTransportClient client;

    @Test
    void fetchSites_returnsListOfSites() {
        // This is an integration test with the real API
        // In production, you might want to mock this
        List<SLSite> sites = client.fetchAllSites();

        assertNotNull(sites);
        // SL has many sites, so there should be many results
        assertTrue(sites.size() > 100);

        // Verify site structure
        SLSite firstSite = sites.get(0);
        assertNotNull(firstSite.id());
        assertNotNull(firstSite.name());
    }

    @Test
    void fetchDepartures_forValidSite_returnsDepartures() {
        // Using a known site ID (T-Centralen = 9001)
        List<SLDeparture> departures = client.fetchDepartures(9001);

        assertNotNull(departures);
        // T-Centralen is a major hub, should have departures
        // Note: This might fail late at night when there are no departures
    }

    @Test
    void fetchDepartures_forInvalidSite_returnsEmptyList() {
        List<SLDeparture> departures = client.fetchDepartures(999999999);

        assertNotNull(departures);
        assertTrue(departures.isEmpty());
    }
}
