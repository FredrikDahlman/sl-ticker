package se.slticker.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import se.slticker.dto.DepartureResponse;
import se.slticker.dto.SiteResponse;
import se.slticker.service.DepartureService;
import se.slticker.service.SiteCacheService;

import java.util.Collections;
import java.util.List;

@Path("/api/sites")
@Produces(MediaType.APPLICATION_JSON)
public class SiteResource {

    @Inject
    SiteCacheService siteCacheService;

    @Inject
    DepartureService departureService;

    @GET
    public List<SiteResponse> search(@QueryParam("query") String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        return siteCacheService.search(query).stream()
                .map(SiteResponse::from)
                .toList();
    }

    @GET
    @Path("/{siteId}/departures")
    public List<DepartureResponse> getDepartures(@PathParam("siteId") Integer siteId) {
        return departureService.getDepartures(siteId);
    }
}
