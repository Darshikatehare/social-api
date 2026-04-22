package com.social.api.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@SuppressWarnings("null")
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final RedisTemplate<String, String> redisTemplate;

    @Autowired
    @SuppressWarnings("unchecked")
    public NotificationService(RedisTemplate<String, Object> redisTemplate) {
        // Safe casting the template for string operations
        this.redisTemplate = (RedisTemplate<String, String>) (RedisTemplate<?, ?>) redisTemplate;
    }

    public void handleBotNotification(Long botId, Long humanId, Long postId) {
        String cooldownKey = "notif:cooldown:user_" + humanId;
        String pendingListKey = "user:" + humanId + ":pending_notifs";

        Boolean isAbsent = redisTemplate.opsForValue().setIfAbsent(cooldownKey, "COOLDOWN", Duration.ofSeconds(900));

        if (Boolean.FALSE.equals(isAbsent)) {
            // Exists => user was notified recently, append to list
            String message = String.format("Bot %d replied to your post %d", botId, postId);
            redisTemplate.opsForList().rightPush(pendingListKey, message);
        } else {
            // Did not exist => set and send
            log.info("Push Notification Sent to User {}", humanId);
        }
    }
}
