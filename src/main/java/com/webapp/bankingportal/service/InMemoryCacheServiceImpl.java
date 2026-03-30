package com.webapp.bankingportal.service;

import com.webapp.bankingportal.type.CacheKeyType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * In-memory implementation of CacheService for development/testing without Redis.
 */
@Slf4j
@Service
@Primary
@Profile("dev")
public class InMemoryCacheServiceImpl implements CacheService {

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Override
    public boolean exists(CacheKeyType cacheKeyType, String... keyArguments) {
        return get(cacheKeyType, keyArguments).isPresent();
    }

    @Override
    public Optional<String> get(CacheKeyType cacheKeyType, String... keyArguments) {
        String key = acquireKey(cacheKeyType, keyArguments);
        CacheEntry entry = cache.get(key);
        
        if (entry == null || entry.isExpired()) {
            if (entry != null) {
                cache.remove(key);
            }
            return Optional.empty();
        }
        
        return Optional.ofNullable(entry.getValue()).map(Object::toString);
    }

    @Override
    public <T> Optional<T> get(CacheKeyType cacheKeyType, Class<T> clazz, String... keyArguments) {
        String key = acquireKey(cacheKeyType, keyArguments);
        CacheEntry entry = cache.get(key);
        
        if (entry == null || entry.isExpired()) {
            if (entry != null) {
                cache.remove(key);
            }
            return Optional.empty();
        }
        
        Object value = entry.getValue();
        if (value == null) {
            return Optional.empty();
        }
        
        if (clazz.isInstance(value)) {
            return Optional.of(clazz.cast(value));
        }
        
        log.warn("Value type mismatch. Expected: {}, Actual: {}", clazz.getSimpleName(), value.getClass().getSimpleName());
        return Optional.empty();
    }

    @Override
    public void put(CacheKeyType cacheKeyType, Object value, String... keyArguments) {
        put(cacheKeyType, value, cacheKeyType.getTtlSeconds(), keyArguments);
    }

    @Override
    public void put(CacheKeyType cacheKeyType, Object value, long ttlSeconds, String... keyArguments) {
        String key = acquireKey(cacheKeyType, keyArguments);
        long expirationTime = System.currentTimeMillis() + (ttlSeconds * 1000);
        cache.put(key, new CacheEntry(value, expirationTime));
        
        // Schedule removal
        scheduler.schedule(() -> {
            CacheEntry entry = cache.get(key);
            if (entry != null && entry.isExpired()) {
                cache.remove(key);
            }
        }, ttlSeconds, TimeUnit.SECONDS);
        
        log.debug("Cache stored: key={}", key);
    }

    @Override
    public void delete(CacheKeyType cacheKeyType, String... keyArguments) {
        String key = acquireKey(cacheKeyType, keyArguments);
        cache.remove(key);
        log.debug("Cache deleted: key={}", key);
    }

    private String acquireKey(CacheKeyType cacheKeyType, String... keyArguments) {
        return keyArguments.length > 0 
            ? cacheKeyType.generateKey(keyArguments) 
            : cacheKeyType.generateKey();
    }

    private static class CacheEntry {
        private final Object value;
        private final long expirationTime;

        CacheEntry(Object value, long expirationTime) {
            this.value = value;
            this.expirationTime = expirationTime;
        }

        Object getValue() {
            return value;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }
    }
}
