package ro.remedia;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name="categories")
class CategoryEntity {
    @Id String id;
    String name;
    @Column(name="display_order") int displayOrder;

    protected CategoryEntity() {}
    CategoryEntity(String id, String name, int order) {
        this.id = id;
        this.name = name;
        this.displayOrder = order;
    }
}

@Entity @Table(name="images")
class ImageEntity {
    @Id String id;
    @Column(name="media_type") String mediaType;
    @Lob @Column(columnDefinition="MEDIUMBLOB") byte[] bytes;
    @Column(name="created_at") Instant createdAt;
    protected ImageEntity() {}
    ImageEntity(String type, byte[] bytes) {
        this.id = UUID.randomUUID().toString();
        this.mediaType = type;
        this.bytes = bytes;
        this.createdAt = Instant.now();
    }
}

@Entity @Table(name="articles")
class ArticleEntity {
    @Id String id;
    String slug;
    String title;
    @Lob String body;
    String excerpt;
    @Column(name="image_id") String imageId;
    String alt;
    String author;
    @Column(name="article_date") LocalDate articleDate;
    String status;
    @ManyToMany
    @JoinTable(name="article_categories", joinColumns=@JoinColumn(name="article_id"),
        inverseJoinColumns=@JoinColumn(name="category_id"))
    Set<CategoryEntity> categories = new LinkedHashSet<>();
    protected ArticleEntity() {}
}

@Entity @Table(name="analytics_events")
class AnalyticsEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(name="event_day") LocalDate eventDay;
    @Column(name="occurred_at") Instant occurredAt;
    @Column(name="event_type") String eventType;
    String visitor;
    String pharmacy;
    protected AnalyticsEntity() {}
}

@Entity @Table(name="contact_messages")
class ContactEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    String name;
    String email;
    String message;
    @Column(name="received_at") Instant receivedAt;
    protected ContactEntity() {}
}

@Entity @Table(name="content_imports")
class ImportEntity {
    @Id String id;
    @Column(name="imported_at") Instant importedAt;
    protected ImportEntity() {}
    ImportEntity(String id) { this.id = id; this.importedAt = Instant.now(); }
}
