package se.slticker.dto;

import se.slticker.entity.User;

public record UserResponse(Long id, String username) {
    public static UserResponse from(User user) {
        return new UserResponse(user.id, user.username);
    }
}
