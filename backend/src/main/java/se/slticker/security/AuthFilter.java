package se.slticker.security;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import se.slticker.resource.AuthResource;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {

    @Override
    public void filter(ContainerRequestContext requestContext) {
        // Allow CORS preflight requests
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            return;
        }

        String path = requestContext.getUriInfo().getPath();
        // Normalize path - remove leading slash if present
        if (path.startsWith("/")) {
            path = path.substring(1);
        }

        // Allow auth endpoints without authentication
        if (path.startsWith("api/auth")) {
            return;
        }

        // Check for valid session on all other /api/* endpoints
        if (path.startsWith("api/")) {
            Cookie sessionCookie = requestContext.getCookies().get(AuthResource.SESSION_COOKIE);
            String sessionId = sessionCookie != null ? sessionCookie.getValue() : null;
            Long userId = AuthResource.getUserIdFromSession(sessionId);

            if (userId == null) {
                requestContext.abortWith(
                    Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"message\": \"Authentication required\"}")
                        .build()
                );
                return;
            }

            // Store userId in request context for later use
            requestContext.setProperty("userId", userId);
        }
    }
}
