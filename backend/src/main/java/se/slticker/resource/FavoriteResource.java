package se.slticker.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import se.slticker.dto.FavoriteRequest;
import se.slticker.dto.FavoriteResponse;
import se.slticker.entity.Favorite;
import se.slticker.service.FavoriteService;

import java.util.List;

@Path("/api/favorites")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FavoriteResource {

    @Inject
    FavoriteService favoriteService;

    @GET
    public List<FavoriteResponse> getFavorites(
            @CookieParam(AuthResource.SESSION_COOKIE) String sessionId,
            @QueryParam("groupId") String groupIdParam) {
        Long userId = AuthResource.getUserIdFromSession(sessionId);

        if (groupIdParam == null) {
            // No filter - return all favorites
            return favoriteService.getFavorites(userId).stream()
                    .map(FavoriteResponse::from)
                    .toList();
        }

        // Handle "default" for null group_id
        Long groupId = "default".equals(groupIdParam) ? null : Long.parseLong(groupIdParam);
        return favoriteService.getFavoritesByGroup(userId, groupId).stream()
                .map(FavoriteResponse::from)
                .toList();
    }

    @POST
    public Response addFavorite(
            @CookieParam(AuthResource.SESSION_COOKIE) String sessionId,
            FavoriteRequest request) {
        Long userId = AuthResource.getUserIdFromSession(sessionId);
        try {
            Favorite favorite = favoriteService.addFavorite(
                userId,
                request.siteId(),
                request.siteName(),
                request.lineDesignation(),
                request.direction(),
                request.groupId()
            );
            return Response.ok(FavoriteResponse.from(favorite)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteFavorite(
            @CookieParam(AuthResource.SESSION_COOKIE) String sessionId,
            @PathParam("id") Long id) {
        Long userId = AuthResource.getUserIdFromSession(sessionId);
        boolean deleted = favoriteService.deleteFavorite(userId, id);
        if (deleted) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("Favorite not found"))
                .build();
    }

    public record ErrorResponse(String message) {}
}
