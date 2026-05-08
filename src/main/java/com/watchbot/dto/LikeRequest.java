package com.watchbot.dto;

import lombok.Data;

@Data
public class LikeRequest {

    // the human who is liking the post
    private Long userId;
}