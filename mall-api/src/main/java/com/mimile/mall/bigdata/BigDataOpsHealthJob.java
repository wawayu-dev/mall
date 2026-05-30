package com.mimile.mall.bigdata;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BigDataOpsHealthJob {

    private static final Logger log = LoggerFactory.getLogger(BigDataOpsHealthJob.class);

    @Autowired(required = false)
    private RedisConnectionFactory redisConnectionFactory;

    @Scheduled(cron = "0 */5 * * * ?")
    public void healthCheck() {
        if (redisConnectionFactory == null) return;
        try (RedisConnection conn = redisConnectionFactory.getConnection()) {
            String pong = conn.ping();
            if (pong == null || pong.isBlank()) {
                log.warn("BigData healthcheck: redis ping empty");
            }
        } catch (Exception e) {
            log.warn("BigData healthcheck: redis ping failed: {}", e.getMessage());
        }
    }
}

