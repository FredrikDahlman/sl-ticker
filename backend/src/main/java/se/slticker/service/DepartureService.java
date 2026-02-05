package se.slticker.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import se.slticker.client.SLTransportClient;
import se.slticker.dto.DepartureResponse;
import se.slticker.dto.SLDeparture;

import java.util.List;

@ApplicationScoped
public class DepartureService {

    private static final int MAX_DEPARTURES_PER_FILTER = 3;

    @Inject
    SLTransportClient slTransportClient;

    public List<DepartureResponse> getDepartures(Integer siteId) {
        return slTransportClient.fetchDepartures(siteId).stream()
                .map(DepartureResponse::from)
                .toList();
    }

    public List<DepartureResponse> getDeparturesFiltered(Integer siteId, String lineDesignation, String direction) {
        List<SLDeparture> departures = slTransportClient.fetchDepartures(siteId);

        return departures.stream()
                .filter(d -> d.line() != null && lineDesignation.equals(d.line().designation()))
                .filter(d -> direction.equals(d.destination()))
                .limit(MAX_DEPARTURES_PER_FILTER)
                .map(DepartureResponse::from)
                .toList();
    }
}
