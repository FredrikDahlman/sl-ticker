package se.slticker.dto;

public record FavoriteRequest(
    Integer siteId,
    String siteName,
    String lineDesignation,
    String direction,
    Long groupId
) {}
