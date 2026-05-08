package com.watchbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling  // enables the @Scheduled CRON job in NotificationScheduler
public class WatchbotApplication {

    public static void main(String[] args) {
        SpringApplication.run(WatchbotApplication.class, args);
    }
}