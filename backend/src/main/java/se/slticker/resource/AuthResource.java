package se.slticker.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import se.slticker.dto.AuthRequest;
import se.slticker.dto.UserResponse;
import se.slticker.entity.User;
import se.slticker.service.UserService;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    public static final String SESSION_COOKIE = "SLTICKER_SESSION";

    // Simple in-memory session store (for development - use Redis/DB in production)
    private static final Map<String, Long> sessions = new ConcurrentHashMap<>();

    @Inject
    UserService userService;

    @POST
    @Path("/register")
    public Response register(AuthRequest authRequest) {
        try {
            User user = userService.register(authRequest.username(), authRequest.password());
            return createSessionResponse(user);
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        }
    }

    @POST
    @Path("/login")
    public Response login(AuthRequest authRequest) {
        User user = userService.authenticate(authRequest.username(), authRequest.password());
        if (user == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new ErrorResponse("Invalid credentials"))
                    .build();
        }
        return createSessionResponse(user);
    }

    @POST
    @Path("/logout")
    public Response logout(@CookieParam(SESSION_COOKIE) String sessionId) {
        if (sessionId != null) {
            sessions.remove(sessionId);
        }
        NewCookie expiredCookie = new NewCookie.Builder(SESSION_COOKIE)
                .value("")
                .path("/")
                .maxAge(0)
                .build();
        return Response.ok().cookie(expiredCookie).build();
    }

    private Response createSessionResponse(User user) {
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, user.id);

        NewCookie sessionCookie = new NewCookie.Builder(SESSION_COOKIE)
                .value(sessionId)
                .path("/")
                .maxAge(86400) // 24 hours
                .httpOnly(true)
                .build();

        return Response.ok(UserResponse.from(user))
                .cookie(sessionCookie)
                .build();
    }

    public static Long getUserIdFromSession(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        return sessions.get(sessionId);
    }

    public record ErrorResponse(String message) {}
}
