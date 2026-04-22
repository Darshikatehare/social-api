package com.social.api.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
@Component
@SuppressWarnings("null")
public class CronSweeper {

    private static final Logger log = LoggerFactory.getLogger(CronSweeper.class);
    private final RedisTemplate<String, String> redisTemplate;

    @Autowired
    @SuppressWarnings("unchecked")
    public CronSweeper(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = (RedisTemplate<String, String>) (RedisTemplate<?, ?>) redisTemplate;
    }

    @Scheduled(fixedRate = 300000)
    public void sweepPendingNotifications() {
        try {
            Set<String> keys = redisTemplate.keys("user:*:pending_notifs");
            if (keys != null) {
                for (String key : keys) {
                    List<String> messages = redisTemplate.opsForList().range(key, 0, -1);
                    
                    if (messages != null && !messages.isEmpty()) {
                        int total = messages.size();
                        log.info("Summarized Push Notification: Bot X and {} others interacted with your posts.", Math.max(0, total - 1));
                        redisTemplate.delete(key);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error sweeping pending notifications", e);
        }
    }
}
