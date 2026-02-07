package se.slticker.resource;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import se.slticker.entity.Favorite;
import se.slticker.entity.FavoriteGroup;
import se.slticker.entity.User;

import java.util.List;

@Path("/api/groups")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GroupResource {

    @GET
    public List<GroupResponse> getGroups(@CookieParam(AuthResource.SESSION_COOKIE) String sessionId) {
        Long userId = AuthResource.getUserIdFromSession(sessionId);
        User user = User.findById(userId);
        return FavoriteGroup.findByUser(user).stream()
                .map(GroupResponse::from)
                .toList();
    }

    @POST
    @Transactional
    public Response createGroup(
            @CookieParam(AuthResource.SESSION_COOKIE) String sessionId,
            GroupRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Group name is required"))
                    .build();
        }

        Long userId = AuthResource.getUserIdFromSession(sessionId);
        User user = User.findById(userId);

        FavoriteGroup group = new FavoriteGroup();
        group.user = user;
        group.name = request.name().trim();
        group.persist();

        return Response.ok(GroupResponse.from(group)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response updateGroup(
            @CookieParam(AuthResource.SESSION_COOKIE) String sessionId,
            @PathParam("id") Long id,
            GroupRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Group name is required"))
                    .build();
        }

        Long userId = AuthResource.getUserIdFromSession(sessionId);
        User user = User.findById(userId);
        FavoriteGroup group = FavoriteGroup.findByIdAndUser(id, user);

        if (group == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("Group not found"))
                    .build();
        }

        group.name = request.name().trim();
        return Response.ok(GroupResponse.from(group)).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deleteGroup(
            @CookieParam(AuthResource.SESSION_COOKIE) String sessionId,
            @PathParam("id") Long id) {
        Long userId = AuthResource.getUserIdFromSession(sessionId);
        User user = User.findById(userId);
        FavoriteGroup group = FavoriteGroup.findByIdAndUser(id, user);

        if (group == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("Group not found"))
                    .build();
        }

        // Move favorites to default group (null)
        Favorite.clearGroupForAll(group);
        group.delete();

        return Response.noContent().build();
    }

    public record GroupRequest(String name) {}
    public record GroupResponse(Long id, String name) {
        public static GroupResponse from(FavoriteGroup group) {
            return new GroupResponse(group.id, group.name);
        }
    }
    public record ErrorResponse(String message) {}
}
