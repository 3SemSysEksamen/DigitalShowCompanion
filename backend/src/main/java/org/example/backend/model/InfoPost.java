package org.example.backend.model;

import jakarta.persistence.*;
import org.example.backend.model.enums.InfoPostCategory;
import org.example.backend.model.show.ShowDay;

import java.time.LocalDateTime;

@Entity
public class InfoPost {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "info_post_id")
    private int id;
    private String title;
    @Column(length = 2000)
    private String body;
    private String imageUrl;
    private LocalDateTime publishedAt;
    // Gemmes som tekst ("PRACTICAL"), så rækkefølgen i enum'en kan ændres uden at data går i stykker
    @Enumerated(EnumType.STRING)
    private InfoPostCategory category = InfoPostCategory.GENERAL;
    @ManyToOne
    @JoinColumn(name = "show_day_id")
    private ShowDay showDay;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public InfoPostCategory getCategory() {
        return category;
    }

    public void setCategory(InfoPostCategory category) {
        this.category = category;
    }

    public ShowDay getShowDay() {
        return showDay;
    }

    public void setShowDay(ShowDay showDay) {
        this.showDay = showDay;
    }
}
