package se.slticker.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import se.slticker.entity.Favorite;
import se.slticker.entity.FavoriteGroup;
import se.slticker.entity.User;

import java.util.List;

@ApplicationScoped
public class FavoriteService {

    @Transactional
    public Favorite addFavorite(Long userId, Integer siteId, String siteName, String lineDesignation, String direction, Long groupId) {
        User user = User.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        FavoriteGroup group = null;
        if (groupId != null) {
            group = FavoriteGroup.findByIdAndUser(groupId, user);
            if (group == null) {
                throw new IllegalArgumentException("Group not found or not owned by user");
            }
        }

        Favorite existing = Favorite.findDuplicate(user, siteId, lineDesignation, direction);
        if (existing != null) {
            throw new IllegalArgumentException("This favorite already exists");
        }

        Favorite favorite = new Favorite();
        favorite.user = user;
        favorite.siteId = siteId;
        favorite.siteName = siteName;
        favorite.lineDesignation = lineDesignation;
        favorite.direction = direction;
        favorite.group = group;
        favorite.persist();

        return favorite;
    }

    public List<Favorite> getFavorites(Long userId) {
        User user = User.findById(userId);
        if (user == null) {
            return List.of();
        }
        return Favorite.findByUser(user);
    }

    public List<Favorite> getFavoritesByGroup(Long userId, Long groupId) {
        User user = User.findById(userId);
        if (user == null) {
            return List.of();
        }

        if (groupId == null) {
            // Default group (null group_id)
            return Favorite.findByUserAndGroup(user, null);
        }

        FavoriteGroup group = FavoriteGroup.findByIdAndUser(groupId, user);
        if (group == null) {
            return List.of();
        }
        return Favorite.findByUserAndGroup(user, group);
    }

    @Transactional
    public boolean deleteFavorite(Long userId, Long favoriteId) {
        Favorite favorite = Favorite.findById(favoriteId);
        if (favorite == null) {
            return false;
        }

        if (!favorite.user.id.equals(userId)) {
            return false;
        }

        favorite.delete();
        return true;
    }
}
