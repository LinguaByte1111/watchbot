package com.watchbot.service;

import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final RedisService redisService;

    public NotificationService(RedisService redisService) {
        this.redisService = redisService;
    }

    // called every time a bot interacts with a user's post
    public void handleBotInteraction(Long botId, Long postOwnerId, String message) {

        // check if user already received a notification in last 15 mins
        if (redisService.isNotifCooldownClear(postOwnerId)) {

            // user has not been notified recently
            // send notification immediately and set 15 min cooldown
            System.out.println("Push Notification Sent to User " + postOwnerId +
                    ": " + message);
            redisService.setNotifCooldown(postOwnerId);

        } else {

            // user was notified recently
            // dont spam them, just queue the notification
            redisService.pushPendingNotif(postOwnerId, message);
            System.out.println("Notification queued for User " + postOwnerId);
        }
    }
}