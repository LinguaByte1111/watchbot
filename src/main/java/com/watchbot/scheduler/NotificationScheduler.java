package com.watchbot.scheduler;

import java.util.List;
import java.util.Set;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.watchbot.service.RedisService;

@Component
public class NotificationScheduler {

    private final RedisService redisService;

    public NotificationScheduler(RedisService redisService) {
        this.redisService = redisService;
    }

    // runs every 5 minutes automatically
    // cron format = seconds, minutes, hours, day, month, weekday
    // "0 */5 * * * *" = at 0 seconds, every 5 minutes
    @Scheduled(cron = "0 */5 * * * *")
    public void sweepPendingNotifications() {

        System.out.println("--- Notification Sweeper Running ---");

        // get all users who have pending notifications
        Set<String> keys = redisService.getAllPendingNotifKeys();

        if (keys == null || keys.isEmpty()) {
            System.out.println("No pending notifications found.");
            return;
        }

        // loop through each user
        for (String key : keys) {

            // extract userId from key "user:5:pending_notifs" → 5
            String userId = key.split(":")[1];

            // get all pending notifications for this user
            List<String> messages = redisService.popAllPendingNotifs(Long.parseLong(userId));

            if (messages == null || messages.isEmpty()) continue;

            int count = messages.size();
            String firstMessage = messages.get(0);

            // log summarized notification
            if (count == 1) {
                System.out.println("Summarized Push Notification to User "
                        + userId + ": " + firstMessage);
            } else {
                System.out.println("Summarized Push Notification to User "
                        + userId + ": " + firstMessage
                        + " and " + (count - 1) + " others interacted with your posts.");
            }
        }

        System.out.println("--- Sweeper Done ---");
    }
}