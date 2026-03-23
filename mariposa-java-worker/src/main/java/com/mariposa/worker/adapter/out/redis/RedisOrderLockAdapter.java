package com.mariposa.worker.adapter.out.redis;

import com.mariposa.worker.application.port.out.OrderLockPort;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Outbound adapter: distributed lock using Redis SET NX EX.
 * Key pattern: {@code lock:order:{orderId}}
 */
@Component
public class RedisOrderLockAdapter implements OrderLockPort {

    private static final String KEY_PREFIX = "lock:order:";
    private static final Duration LOCK_TTL = Duration.ofSeconds(30);

    private final ReactiveStringRedisTemplate redisTemplate;

    public RedisOrderLockAdapter(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Mono<Boolean> acquire(String orderId) {
        return redisTemplate.opsForValue()
                .setIfAbsent(KEY_PREFIX + orderId, "1", LOCK_TTL);
    }

    @Override
    public Mono<Void> release(String orderId) {
        return redisTemplate.delete(KEY_PREFIX + orderId).then();
    }
}
