package se.slticker.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "sites_cache")
public class SiteCache extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "site_id", unique = true, nullable = false)
    public Integer siteId;

    @Column(nullable = false)
    public String name;

    @Column(name = "last_updated", nullable = false)
    public Instant lastUpdated;

    public static List<SiteCache> searchByName(String query) {
        return list("lower(name) like lower(?1)", "%" + query + "%");
    }

    public static SiteCache findBySiteId(Integer siteId) {
        return find("siteId", siteId).firstResult();
    }

    public static Instant getLastUpdateTime() {
        SiteCache latest = find("ORDER BY lastUpdated DESC").firstResult();
        return latest != null ? latest.lastUpdated : null;
    }
}
