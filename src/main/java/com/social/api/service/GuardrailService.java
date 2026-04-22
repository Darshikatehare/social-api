package com.social.api.service;

import com.social.api.exception.GuardrailException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

@Service
@SuppressWarnings("null")
public class GuardrailService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisScript<Long> checkAndIncrementScript;

    @Autowired
    public GuardrailService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        
        String luaScript = "local current = redis.call('GET', KEYS[1])\n" +
                "if current and tonumber(current) >= tonumber(ARGV[1]) then\n" +
                "  return -1\n" +
                "else\n" +
                "  return redis.call('INCR', KEYS[1])\n" +
                "end";
        
        this.checkAndIncrementScript = new DefaultRedisScript<>(luaScript, Long.class);
    }

    public void checkAndIncrementBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        Long result = redisTemplate.execute(
                checkAndIncrementScript,
                (List<String>) Collections.singletonList(key),
                "100" // ARGV[1]
        );

        if (result != null && result == -1L) {
            throw new GuardrailException("Bot horizontal cap limit reached (100)", "Horizontal Cap");
        }
    }

    public void checkDepthLevel(Integer depthLevel) {
        if (depthLevel > 20) {
            throw new GuardrailException("Comment depth level exceeds maximum limit (20)", "Vertical Cap");
        }
    }

    public void checkCooldown(Long botId, Long humanId) {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;
        
        Boolean isAbsent = redisTemplate.opsForValue().setIfAbsent(key, "COOLDOWN", Duration.ofMinutes(10));
        
        if (Boolean.FALSE.equals(isAbsent)) {
            throw new GuardrailException("Bot is on cooldown for this user", "Cooldown Cap");
        }
    }
}
