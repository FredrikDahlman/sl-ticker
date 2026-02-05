package se.slticker.service;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import se.slticker.client.SLTransportClient;
import se.slticker.dto.DepartureResponse;
import se.slticker.dto.SLDeparture;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@QuarkusTest
public class DepartureServiceTest {

    @Inject
    DepartureService departureService;

    @InjectMock
    SLTransportClient slTransportClient;

    @Test
    void getDepartures_returnsAllDepartures() {
        when(slTransportClient.fetchDepartures(1)).thenReturn(List.of(
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "5 min", "10:00", "10:05"),
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "15 min", "10:10", "10:15"),
            new SLDeparture(new SLDeparture.SLLine("4", "TRAM"), "Södra station", "3 min", "10:02", "10:03")
        ));

        List<DepartureResponse> results = departureService.getDepartures(1);

        assertEquals(3, results.size());
    }

    @Test
    void getDeparturesFiltered_returnsMatchingDepartures() {
        when(slTransportClient.fetchDepartures(1)).thenReturn(List.of(
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "5 min", "10:00", "10:05"),
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "15 min", "10:10", "10:15"),
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "25 min", "10:20", "10:25"),
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "35 min", "10:30", "10:35"),
            new SLDeparture(new SLDeparture.SLLine("4", "TRAM"), "Södra station", "3 min", "10:02", "10:03")
        ));

        List<DepartureResponse> results = departureService.getDeparturesFiltered(1, "176", "Ropsten");

        assertEquals(3, results.size()); // Limited to 3
        assertTrue(results.stream().allMatch(d -> d.lineDesignation().equals("176")));
        assertTrue(results.stream().allMatch(d -> d.destination().equals("Ropsten")));
    }

    @Test
    void getDeparturesFiltered_withNoMatch_returnsEmptyList() {
        when(slTransportClient.fetchDepartures(1)).thenReturn(List.of(
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "5 min", "10:00", "10:05")
        ));

        List<DepartureResponse> results = departureService.getDeparturesFiltered(1, "999", "Nowhere");

        assertTrue(results.isEmpty());
    }

    @Test
    void getDeparturesFiltered_limitsToThreeDepartures() {
        when(slTransportClient.fetchDepartures(1)).thenReturn(List.of(
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "5 min", "10:00", "10:05"),
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "15 min", "10:10", "10:15"),
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "25 min", "10:20", "10:25"),
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "35 min", "10:30", "10:35"),
            new SLDeparture(new SLDeparture.SLLine("176", "BUS"), "Ropsten", "45 min", "10:40", "10:45")
        ));

        List<DepartureResponse> results = departureService.getDeparturesFiltered(1, "176", "Ropsten");

        assertEquals(3, results.size());
    }
}
