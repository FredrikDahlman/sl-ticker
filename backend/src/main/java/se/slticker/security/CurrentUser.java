package se.slticker.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.HttpHeaders;
import se.slticker.entity.User;
import se.slticker.resource.AuthResource;

@RequestScoped
public class CurrentUser {

    @Context
    HttpHeaders headers;

    public User get() {
        Long userId = getUserId();
        if (userId == null) {
            return null;
        }
        return User.findById(userId);
    }

    public Long getUserId() {
        Cookie sessionCookie = headers.getCookies().get(AuthResource.SESSION_COOKIE);
        if (sessionCookie == null) {
            return null;
        }
        return AuthResource.getUserIdFromSession(sessionCookie.getValue());
    }
}
