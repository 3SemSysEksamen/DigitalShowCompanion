package org.example.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class InfoPost {
    @Id
    @Column(name = "info_post_id")
    private int id;
    private String title;
    private String body;
    private String imageUrl;
    private LocalDateTime publishedAt;
    //TODO:

}
