package se.slticker.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.GenericType;
import se.slticker.dto.SLDeparture;
import se.slticker.dto.SLSite;

import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class SLTransportClient {

    private static final String BASE_URL = "https://transport.integration.sl.se/v1";

    private final Client client;

    public SLTransportClient() {
        this.client = ClientBuilder.newClient();
    }

    public List<SLSite> fetchAllSites() {
        try {
            List<SLSiteResponse> response = client.target(BASE_URL + "/sites")
                    .queryParam("expand", "true")
                    .request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<>() {});

            return response.stream()
                    .map(s -> new SLSite(s.id(), s.name()))
                    .toList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<SLDeparture> fetchDepartures(Integer siteId) {
        try {
            DeparturesResponse response = client.target(BASE_URL + "/sites/{siteId}/departures")
                    .resolveTemplate("siteId", siteId)
                    .request(MediaType.APPLICATION_JSON)
                    .get(DeparturesResponse.class);

            return response.departures() != null ? response.departures() : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SLSiteResponse(
        @JsonProperty("id") Integer id,
        @JsonProperty("name") String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record DeparturesResponse(
        @JsonProperty("departures") List<SLDeparture> departures
    ) {}
}
