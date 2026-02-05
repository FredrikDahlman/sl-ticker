package se.slticker.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.JoinColumn;
import java.util.List;

@Entity
@Table(name = "favorites")
public class Favorite extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    public User user;

    @Column(name = "site_id", nullable = false)
    public Integer siteId;

    @Column(name = "site_name", nullable = false)
    public String siteName;

    @Column(name = "line_designation", nullable = false)
    public String lineDesignation;

    @Column(nullable = false)
    public String direction;

    public static List<Favorite> findByUser(User user) {
        return list("user", user);
    }

    public static Favorite findDuplicate(User user, Integer siteId, String lineDesignation, String direction) {
        return find("user = ?1 and siteId = ?2 and lineDesignation = ?3 and direction = ?4",
                user, siteId, lineDesignation, direction).firstResult();
    }
}
