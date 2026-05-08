package com.watchbot.service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class RedisService {

    private final StringRedisTemplate redis;

    // Lua script for atomic bot count check
    // This runs as ONE step in Redis - no race conditions possible
    private static final String BOT_COUNT_SCRIPT =
        "local current = redis.call('INCR', KEYS[1]) " +
        "if current > 100 then " +
        "  redis.call('DECR', KEYS[1]) " +
        "  return 0 " +
        "end " +
        "return 1";

    public RedisService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    // ─── VIRALITY SCORE ───────────────────────────────────────

    // adds points to a post's virality score
    // bot reply = +1, human like = +20, human comment = +50
    public void incrementViralityScore(Long postId, int points) {
        String key = "post:" + postId + ":virality_score";
        redis.opsForValue().increment(key, points);
    }

    // ─── HORIZONTAL CAP (max 100 bot replies per post) ────────

    // atomically increments bot count
    // returns true if allowed (under 100)
    // returns false if limit reached (100+)
    public boolean incrementBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(BOT_COUNT_SCRIPT);
        script.setResultType(Long.class);
        Long result = redis.execute(script, Collections.singletonList(key));
        return result != null && result == 1L;
    }

    // ─── VERTICAL CAP (max 20 depth levels) ───────────────────

    // returns true if depth is within limit
    public boolean isDepthAllowed(int depthLevel) {
        return depthLevel <= 20;
    }

    // ─── COOLDOWN CAP (bot can't interact with same human within 10 mins) ──

    // returns true if bot is NOT in cooldown (interaction allowed)
    public boolean isBotCooldownClear(Long botId, Long humanId) {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;
        return Boolean.FALSE.equals(redis.hasKey(key));
    }

    // sets cooldown key with 10 minute TTL
    public void setBotCooldown(Long botId, Long humanId) {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;
        redis.opsForValue().set(key, "1", Duration.ofMinutes(10));
    }

    // ─── NOTIFICATION THROTTLE ────────────────────────────────

    // returns true if user has NOT received a notification in last 15 mins
    public boolean isNotifCooldownClear(Long userId) {
        String key = "notif_cooldown:user_" + userId;
        return Boolean.FALSE.equals(redis.hasKey(key));
    }

    // sets 15 minute notification cooldown for user
    public void setNotifCooldown(Long userId) {
        String key = "notif_cooldown:user_" + userId;
        redis.opsForValue().set(key, "1", Duration.ofMinutes(15));
    }

    // pushes a notification message to user's pending list
    public void pushPendingNotif(Long userId, String message) {
        String key = "user:" + userId + ":pending_notifs";
        redis.opsForList().rightPush(key, message);
    }

    // gets all users who have pending notifications
    public Set<String> getAllPendingNotifKeys() {
        return redis.keys("user:*:pending_notifs");
    }

    // pops all pending notifications for a user
    public List<String> popAllPendingNotifs(Long userId) {
        String key = "user:" + userId + ":pending_notifs";
        List<String> messages = redis.opsForList().range(key, 0, -1);
        redis.delete(key);
        return messages;
    }
}