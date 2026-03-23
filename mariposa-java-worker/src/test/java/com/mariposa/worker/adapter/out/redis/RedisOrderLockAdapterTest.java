package com.mariposa.worker.adapter.out.redis;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisOrderLockAdapterTest {

    @Mock private ReactiveStringRedisTemplate redisTemplate;
    @Mock private ReactiveValueOperations<String, String> valueOps;

    @InjectMocks
    private RedisOrderLockAdapter adapter;

    @Test
    void acquire_whenLockFree_returnsTrue() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(eq("lock:order:order-1"), eq("1"), any(Duration.class)))
                .thenReturn(Mono.just(true));

        StepVerifier.create(adapter.acquire("order-1"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void acquire_whenLockHeld_returnsFalse() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(eq("lock:order:order-1"), eq("1"), any(Duration.class)))
                .thenReturn(Mono.just(false));

        StepVerifier.create(adapter.acquire("order-1"))
                .expectNext(false)
                .verifyComplete();
    }
}
