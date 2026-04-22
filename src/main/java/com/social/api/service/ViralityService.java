package com.social.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class ViralityService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public ViralityService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Long incrementViralityScore(Long postId, String interactionType) {
        String key = "post:" + postId + ":virality_score";
        long incrementValue = 0;

        switch (interactionType) {
            case "BOT_REPLY":
                incrementValue = 1;
                break;
            case "HUMAN_LIKE":
                incrementValue = 20;
                break;
            case "HUMAN_COMMENT":
                incrementValue = 50;
                break;
            default:
                incrementValue = 0;
        }

        return redisTemplate.opsForValue().increment(key, incrementValue);
    }

    public Long getViralityScore(Long postId) {
        String key = "post:" + postId + ":virality_score";
        Object result = redisTemplate.opsForValue().get(key);
        if (result == null) {
            return 0L;
        }
        return Long.parseLong(result.toString());
    }
}
