package se.slticker.service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.slticker.entity.Favorite;
import se.slticker.entity.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class FavoriteServiceTest {

    @Inject
    FavoriteService favoriteService;

    @Inject
    UserService userService;

    private User user1;
    private User user2;

    @BeforeEach
    @Transactional
    void setup() {
        Favorite.deleteAll();
        User.deleteAll();

        user1 = userService.register("user1", "password123");
        user2 = userService.register("user2", "password123");
    }

    @Test
    @Transactional
    void addFavorite_createsNewFavorite() {
        Favorite favorite = favoriteService.addFavorite(user1.id, 1234, "Slussen", "176", "Ropsten", null);

        assertNotNull(favorite);
        assertNotNull(favorite.id);
        assertEquals(1234, favorite.siteId);
        assertEquals("Slussen", favorite.siteName);
        assertEquals("176", favorite.lineDesignation);
        assertEquals("Ropsten", favorite.direction);
    }

    @Test
    @Transactional
    void addFavorite_withDuplicate_throwsException() {
        favoriteService.addFavorite(user1.id, 1234, "Slussen", "176", "Ropsten", null);

        assertThrows(IllegalArgumentException.class, () -> {
            favoriteService.addFavorite(user1.id, 1234, "Slussen", "176", "Ropsten", null);
        });
    }

    @Test
    @Transactional
    void addFavorite_sameStopDifferentLine_succeeds() {
        favoriteService.addFavorite(user1.id, 1234, "Slussen", "176", "Ropsten", null);
        Favorite favorite2 = favoriteService.addFavorite(user1.id, 1234, "Slussen", "4", "Södra station", null);

        assertNotNull(favorite2);
        assertEquals("4", favorite2.lineDesignation);
    }

    @Test
    @Transactional
    void getFavorites_returnsOnlyUsersFavorites() {
        favoriteService.addFavorite(user1.id, 1234, "Slussen", "176", "Ropsten", null);
        favoriteService.addFavorite(user1.id, 5678, "T-Centralen", "14", "Mörby", null);
        favoriteService.addFavorite(user2.id, 9999, "Odenplan", "4", "Södra", null);

        List<Favorite> user1Favorites = favoriteService.getFavorites(user1.id);
        List<Favorite> user2Favorites = favoriteService.getFavorites(user2.id);

        assertEquals(2, user1Favorites.size());
        assertEquals(1, user2Favorites.size());
    }

    @Test
    @Transactional
    void deleteFavorite_removesFromDatabase() {
        Favorite favorite = favoriteService.addFavorite(user1.id, 1234, "Slussen", "176", "Ropsten", null);

        boolean deleted = favoriteService.deleteFavorite(user1.id, favorite.id);

        assertTrue(deleted);
        assertEquals(0, favoriteService.getFavorites(user1.id).size());
    }

    @Test
    @Transactional
    void deleteFavorite_otherUsersFavorite_returnsFalse() {
        Favorite favorite = favoriteService.addFavorite(user1.id, 1234, "Slussen", "176", "Ropsten", null);

        boolean deleted = favoriteService.deleteFavorite(user2.id, favorite.id);

        assertFalse(deleted);
        assertEquals(1, favoriteService.getFavorites(user1.id).size());
    }

    @Test
    @Transactional
    void deleteFavorite_nonexistent_returnsFalse() {
        boolean deleted = favoriteService.deleteFavorite(user1.id, 99999L);

        assertFalse(deleted);
    }
}
