# Watchbot

A Spring Boot backend project built as an assignment.
The idea is to build an API system that controls how bots interact 
with posts and users, with strict guardrails to prevent spam.

## Tech Stack
- Java 17, Spring Boot 3.5
- PostgreSQL (main database)
- Redis (for counters, cooldowns and notifications)
- Docker (to run postgres and redis locally)

## How to Run

1. Make sure Docker is running
2. Run `docker-compose up -d` to start postgres and redis
3. Run `mvn spring-boot:run` to start the app
4. App runs on port 8081

## API Endpoints

- POST /api/posts - create a new post
- POST /api/posts/{postId}/comments - add a comment to a post
- POST /api/posts/{postId}/like - like a post

## How Thread Safety Works

For the bot count limit (max 100 bot replies per post), i used a 
Lua script in Redis. The reason is simple - if 200 bots hit the API 
at the same time, normal read and write operations can overlap and 
you can end up with 150 or 200 comments instead of 100.

Lua script runs as a single atomic step in Redis, meaning no two 
requests can interfere with each other. It increments the counter 
and checks if its above 100, if yes it rolls back and rejects the request.

For cooldowns i used Redis TTL keys. When a bot interacts with a user,
a key is created that auto deletes after 10 minutes. No extra code needed
for cleanup, Redis handles it automatically.

## Notification System

Bots can spam users with notifications so i added a throttle.
If a user was notified in last 15 minutes, the notification goes 
into a Redis queue instead of being sent immediately.
A background job runs every 5 minutes and sends a summarized 
notification like "Bot X and 3 others interacted with your posts."