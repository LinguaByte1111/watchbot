package com.watchbot.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // which post this comment belongs to
    private Long postId;

    // who wrote this comment
    private Long authorId;

    // "USER" or "BOT"
    private String authorType;

    private String content;

    // how deep is this comment in the thread
    // top level comment = 1
    // reply to a comment = 2
    // reply to that reply = 3... and so on
    // max allowed = 20 (assignment rule)
    private int depthLevel;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}