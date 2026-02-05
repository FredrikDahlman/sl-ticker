package se.slticker.dto;

import se.slticker.entity.SiteCache;

public record SiteResponse(Integer siteId, String name) {
    public static SiteResponse from(SiteCache site) {
        return new SiteResponse(site.siteId, site.name);
    }
}
