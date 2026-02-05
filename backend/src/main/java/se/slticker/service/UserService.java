package se.slticker.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import se.slticker.entity.User;

@ApplicationScoped
public class UserService {

    private static final int MIN_PASSWORD_LENGTH = 3;

    @Transactional
    public User register(String username, String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }

        if (User.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User();
        user.username = username;
        user.passwordHash = BcryptUtil.bcryptHash(password);
        user.persist();

        return user;
    }

    public User authenticate(String username, String password) {
        User user = User.findByUsername(username);
        if (user == null) {
            return null;
        }

        if (BcryptUtil.matches(password, user.passwordHash)) {
            return user;
        }

        return null;
    }
}
