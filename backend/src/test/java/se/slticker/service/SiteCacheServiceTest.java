package se.slticker.service;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.slticker.client.SLTransportClient;
import se.slticker.dto.SLSite;
import se.slticker.entity.SiteCache;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@QuarkusTest
public class SiteCacheServiceTest {

    @Inject
    SiteCacheService siteCacheService;

    @InjectMock
    SLTransportClient slTransportClient;

    @BeforeEach
    @Transactional
    void setup() {
        SiteCache.deleteAll();
    }

    @Test
    @Transactional
    void search_whenCacheEmpty_fetchesFromAPI() {
        when(slTransportClient.fetchAllSites()).thenReturn(List.of(
            new SLSite(1, "T-Centralen"),
            new SLSite(2, "Slussen"),
            new SLSite(3, "Odenplan")
        ));

        List<SiteCache> results = siteCacheService.search("Slussen");

        verify(slTransportClient).fetchAllSites();
        assertEquals(1, results.size());
        assertEquals("Slussen", results.get(0).name);
    }

    @Test
    @Transactional
    void search_whenCacheFresh_usesCache() {
        // Pre-populate cache
        SiteCache site = new SiteCache();
        site.siteId = 1;
        site.name = "T-Centralen";
        site.lastUpdated = Instant.now();
        site.persist();

        List<SiteCache> results = siteCacheService.search("Centralen");

        verify(slTransportClient, never()).fetchAllSites();
        assertEquals(1, results.size());
    }

    @Test
    @Transactional
    void search_whenCacheStale_refreshesFromAPI() {
        // Pre-populate with stale cache (25 hours old)
        SiteCache site = new SiteCache();
        site.siteId = 1;
        site.name = "T-Centralen";
        site.lastUpdated = Instant.now().minus(25, ChronoUnit.HOURS);
        site.persist();

        when(slTransportClient.fetchAllSites()).thenReturn(List.of(
            new SLSite(1, "T-Centralen Updated"),
            new SLSite(2, "Slussen")
        ));

        List<SiteCache> results = siteCacheService.search("Centralen");

        verify(slTransportClient).fetchAllSites();
        assertEquals(1, results.size());
        assertEquals("T-Centralen Updated", results.get(0).name);
    }

    @Test
    @Transactional
    void search_withPartialMatch_returnsMultipleResults() {
        when(slTransportClient.fetchAllSites()).thenReturn(List.of(
            new SLSite(1, "Stockholms Centralstation"),
            new SLSite(2, "T-Centralen"),
            new SLSite(3, "Odenplan")
        ));

        List<SiteCache> results = siteCacheService.search("central");

        assertEquals(2, results.size());
    }

    @Test
    @Transactional
    void search_withNoMatch_returnsEmptyList() {
        when(slTransportClient.fetchAllSites()).thenReturn(List.of(
            new SLSite(1, "T-Centralen")
        ));

        List<SiteCache> results = siteCacheService.search("Nowhere");

        assertTrue(results.isEmpty());
    }

    @Test
    @Transactional
    void isCacheStale_whenCacheEmpty_returnsTrue() {
        assertTrue(siteCacheService.isCacheStale());
    }

    @Test
    @Transactional
    void isCacheStale_whenCacheFresh_returnsFalse() {
        SiteCache site = new SiteCache();
        site.siteId = 1;
        site.name = "Test";
        site.lastUpdated = Instant.now();
        site.persist();

        assertFalse(siteCacheService.isCacheStale());
    }
}
