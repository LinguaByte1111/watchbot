package com.watchbot.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.watchbot.dto.CreateCommentRequest;
import com.watchbot.dto.CreatePostRequest;
import com.watchbot.dto.LikeRequest;
import com.watchbot.entity.Comment;
import com.watchbot.entity.Post;
import com.watchbot.service.PostService;

@RestController
@RequestMapping("/api")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // ─── CREATE POST ──────────────────────────────────────────
    // POST /api/posts
    @PostMapping("/posts")
    public ResponseEntity<Post> createPost(@RequestBody CreatePostRequest request) {
        Post post = postService.createPost(request);
        return ResponseEntity.ok(post);
    }

    // ─── ADD COMMENT ──────────────────────────────────────────
    // POST /api/posts/{postId}/comments
    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long postId,
            @RequestBody CreateCommentRequest request) {
        Comment comment = postService.addComment(postId, request);
        return ResponseEntity.ok(comment);
    }

    // ─── LIKE POST ────────────────────────────────────────────
    // POST /api/posts/{postId}/like
    @PostMapping("/posts/{postId}/like")
    public ResponseEntity<String> likePost(
            @PathVariable Long postId,
            @RequestBody LikeRequest request) {
        postService.likePost(postId, request.getUserId());
        return ResponseEntity.ok("Post liked successfully!");
    }
}