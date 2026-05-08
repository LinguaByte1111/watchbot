package com.watchbot.dto;

import lombok.Data;

@Data
public class CreatePostRequest {

    // who is creating the post
    private Long authorId;

    // USER or BOT
    private String authorType;

    private String content;
}
