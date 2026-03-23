package com.mariposa.worker.adapter.out.redis;

import com.mariposa.worker.application.port.out.DeadLetterPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Outbound adapter: dead-letter tracking using Redis INCR.
 * Key pattern: {@code dlq:order:{orderId}}
 */
@Component
public class RedisDeadLetterAdapter implements DeadLetterPort {

    private static final String KEY_PREFIX = "dlq:order:";

    private final ReactiveStringRedisTemplate redisTemplate;
    private final int maxAttempts;

    public RedisDeadLetterAdapter(ReactiveStringRedisTemplate redisTemplate,
                                  @Value("${worker.dlq.max-attempts:5}") int maxAttempts) {
        this.redisTemplate = redisTemplate;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public Mono<Long> recordFailure(String orderId) {
        return redisTemplate.opsForValue().increment(KEY_PREFIX + orderId);
    }

    @Override
    public Mono<Integer> getAttempts(String orderId) {
        return redisTemplate.opsForValue()
                .get(KEY_PREFIX + orderId)
                .map(Integer::parseInt)
                .defaultIfEmpty(0);
    }

    @Override
    public Mono<Boolean> isExhausted(String orderId) {
        return getAttempts(orderId).map(attempts -> attempts >= maxAttempts);
    }

    @Override
    public Mono<Void> clear(String orderId) {
        return redisTemplate.delete(KEY_PREFIX + orderId).then();
    }
}
