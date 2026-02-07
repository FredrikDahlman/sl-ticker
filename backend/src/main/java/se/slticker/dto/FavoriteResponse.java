package se.slticker.dto;

import se.slticker.entity.Favorite;

public record FavoriteResponse(
    Long id,
    Integer siteId,
    String siteName,
    String lineDesignation,
    String direction,
    Long groupId
) {
    public static FavoriteResponse from(Favorite favorite) {
        return new FavoriteResponse(
            favorite.id,
            favorite.siteId,
            favorite.siteName,
            favorite.lineDesignation,
            favorite.direction,
            favorite.group != null ? favorite.group.id : null
        );
    }
}
