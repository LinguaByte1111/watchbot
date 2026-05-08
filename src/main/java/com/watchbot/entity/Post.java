package com.watchbot.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // who created this post
    private Long authorId;

    // was it a USER or a BOT who created this post
    private String authorType;

    private String content;

    // automatically set when post is created
    private LocalDateTime createdAt;

    // runs automatically before saving to DB
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}