package com.watchbot.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.watchbot.dto.CreateCommentRequest;
import com.watchbot.dto.CreatePostRequest;
import com.watchbot.entity.Comment;
import com.watchbot.entity.Post;
import com.watchbot.repository.CommentRepository;
import com.watchbot.repository.PostRepository;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final RedisService redisService;
    private final NotificationService notificationService;

    public PostService(PostRepository postRepository,
                       CommentRepository commentRepository,
                       RedisService redisService,
                       NotificationService notificationService) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.redisService = redisService;
        this.notificationService = notificationService;
    }

    // ─── CREATE POST ──────────────────────────────────────────

    public Post createPost(CreatePostRequest request) {
        Post post = new Post();
        post.setAuthorId(request.getAuthorId());
        post.setAuthorType(request.getAuthorType());
        post.setContent(request.getContent());
        return postRepository.save(post);
    }

    // ─── ADD COMMENT ──────────────────────────────────────────

    public Comment addComment(Long postId, CreateCommentRequest request) {

        // check if post exists
        postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));

        // if author is a BOT, check all 3 guardrails
        if ("BOT".equals(request.getAuthorType())) {

            // 1. VERTICAL CAP - check depth level (max 20)
            if (!redisService.isDepthAllowed(request.getDepthLevel())) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Comment thread too deep. Max depth is 20.");
            }

            // 2. COOLDOWN CAP - check if bot already interacted with this human recently
            if (!redisService.isBotCooldownClear(request.getAuthorId(), request.getPostOwnerId())) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Bot is in cooldown. Cannot interact with same user within 10 minutes.");
            }

            // 3. HORIZONTAL CAP - check if post already has 100 bot replies
            if (!redisService.incrementBotCount(postId)) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Post has reached maximum bot replies (100).");
            }

            // all checks passed - set cooldown for this bot + human pair
            redisService.setBotCooldown(request.getAuthorId(), request.getPostOwnerId());

            // update virality score (+1 for bot reply)
            redisService.incrementViralityScore(postId, 1);

            // handle notification for post owner
            notificationService.handleBotInteraction(
                    request.getAuthorId(),
                    request.getPostOwnerId(),
                    "Bot " + request.getAuthorId() + " replied to your post"
            );
        }

        // save comment to PostgreSQL
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(request.getAuthorId());
        comment.setAuthorType(request.getAuthorType());
        comment.setContent(request.getContent());
        comment.setDepthLevel(request.getDepthLevel());
        return commentRepository.save(comment);
    }

    // ─── LIKE POST ────────────────────────────────────────────

    public void likePost(Long postId, Long userId) {

        // check if post exists
        postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));

        // human like = +20 virality points
        redisService.incrementViralityScore(postId, 20);

        System.out.println("User " + userId + " liked post " + postId +
                " | Virality +20");
    }
}