package se.slticker.service;

import io.quarkus.arc.Arc;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import se.slticker.client.SLTransportClient;
import se.slticker.dto.SLSite;
import se.slticker.entity.SiteCache;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@ApplicationScoped
public class SiteCacheService {

    private static final int CACHE_EXPIRY_HOURS = 24;
    private static final ReentrantLock refreshLock = new ReentrantLock();
    private static volatile boolean refreshInProgress = false;

    @Inject
    SLTransportClient slTransportClient;

    // Get proxy instance for self-invocation to trigger @Transactional
    private SiteCacheService self() {
        return Arc.container().instance(SiteCacheService.class).get();
    }

    public List<SiteCache> search(String query) {
        if (self().isCacheStale() && !refreshInProgress) {
            tryRefreshCache();
        }
        return self().doSearch(query);
    }

    @Transactional
    public List<SiteCache> doSearch(String query) {
        return SiteCache.searchByName(query);
    }

    @Transactional
    public boolean isCacheStale() {
        Instant lastUpdate = SiteCache.getLastUpdateTime();
        if (lastUpdate == null) {
            return true;
        }
        return lastUpdate.isBefore(Instant.now().minus(CACHE_EXPIRY_HOURS, ChronoUnit.HOURS));
    }

    private void tryRefreshCache() {
        if (refreshLock.tryLock()) {
            try {
                // Double-check after acquiring lock
                if (self().isCacheStale()) {
                    refreshInProgress = true;
                    self().doRefreshCache();
                }
            } finally {
                refreshInProgress = false;
                refreshLock.unlock();
            }
        }
        // If we can't get the lock, another thread is refreshing - just return
    }

    @Transactional
    public void doRefreshCache() {
        List<SLSite> sites = slTransportClient.fetchAllSites();
        Instant now = Instant.now();

        for (SLSite site : sites) {
            SiteCache cached = SiteCache.findBySiteId(site.id());
            if (cached == null) {
                cached = new SiteCache();
                cached.siteId = site.id();
            }
            cached.name = site.name();
            cached.lastUpdated = now;
            cached.persist();
        }
    }
}
