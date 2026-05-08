package com.watchbot.dto;

import lombok.Data;

@Data
public class CreateCommentRequest {

    // who is writing the comment
    private Long authorId;

    // USER or BOT
    private String authorType;

    private String content;

    // how deep is this comment (1 = top level, 2 = reply, 3 = reply to reply...)
    private int depthLevel;

    // needed to check cooldown
    // if a BOT is commenting, whose post is it?
    private Long postOwnerId;
}