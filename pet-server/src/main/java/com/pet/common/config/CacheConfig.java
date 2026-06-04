package com.pet.common.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Collection;

@Slf4j
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * 主 CacheManager：优先使用 Redis，Redis 不可用时自动降级为本地内存缓存。
     * 通过 CachingConfigSelector 全局替换，@Cacheable 不再因 Redis 挂掉而 500。
     */
    @Bean
    @Primary
    public CacheManager cacheManager(org.springframework.data.redis.connection.RedisConnectionFactory factory) {
        CacheManager redisCacheManager = buildRedisCacheManager(factory);
        return new FallbackCacheManager(redisCacheManager);
    }

    private CacheManager buildRedisCacheManager(org.springframework.data.redis.connection.RedisConnectionFactory factory) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.activateDefaultTyping(
                BasicPolymorphicTypeValidator.builder().allowIfBaseType(Object.class).build(),
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY);
        mapper.findAndRegisterModules();

        GenericJackson2JsonRedisSerializer serializer = new GenericJackson2JsonRedisSerializer(mapper);

        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer))
                .disableCachingNullValues();

        return RedisCacheManager.builder(factory)
                .cacheDefaults(config)
                .build();
    }

    /**
     * 包装层：Redis 缓存操作失败时降级为 ConcurrentMapCache，不阻塞业务。
     */
    static class FallbackCacheManager implements CacheManager {
        private final CacheManager redisDelegate;
        private final CacheManager fallback = new ConcurrentMapCacheManager();
        private volatile boolean redisDown = false;

        FallbackCacheManager(CacheManager redisDelegate) {
            this.redisDelegate = redisDelegate;
        }

        @Override
        public Cache getCache(String name) {
            if (redisDown) {
                return fallback.getCache(name);
            }
            try {
                Cache cache = redisDelegate.getCache(name);
                if (cache == null) return fallback.getCache(name);
                return new FallbackCache(cache, this);
            } catch (Exception e) {
                log.warn("Redis CacheManager 不可用，降级为本地缓存: {}", e.getMessage());
                redisDown = true;
                return fallback.getCache(name);
            }
        }

        @Override
        public Collection<String> getCacheNames() {
            return redisDown ? fallback.getCacheNames() : redisDelegate.getCacheNames();
        }

        void markRedisDown() {
            this.redisDown = true;
        }
    }

    /**
     * 包装单个 Cache：get/put/evict 操作失败时降级返回 null（不影响业务逻辑）。
     */
    static class FallbackCache implements Cache {
        private final Cache delegate;
        private final FallbackCacheManager manager;

        FallbackCache(Cache delegate, FallbackCacheManager manager) {
            this.delegate = delegate;
            this.manager = manager;
        }

        @Override
        public String getName() { return delegate.getName(); }

        @Override
        public Object getNativeCache() { return delegate.getNativeCache(); }

        @Override
        public ValueWrapper get(Object key) {
            try {
                return delegate.get(key);
            } catch (Exception e) {
                log.warn("缓存读取失败，降级跳过: cache={}, key={}, err={}", delegate.getName(), key, e.getMessage());
                manager.markRedisDown();
                return null;
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T get(Object key, Class<T> type) {
            try {
                return delegate.get(key, type);
            } catch (Exception e) {
                log.warn("缓存读取失败，降级跳过: cache={}, key={}", delegate.getName(), key);
                manager.markRedisDown();
                return null;
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T get(Object key, java.util.concurrent.Callable<T> valueLoader) {
            try {
                return delegate.get(key, valueLoader);
            } catch (Exception e) {
                log.warn("缓存读取失败，降级跳过(cache-miss): cache={}, key={}", delegate.getName(), key);
                manager.markRedisDown();
                try { return valueLoader.call(); } catch (Exception ex) { throw new RuntimeException(ex); }
            }
        }

        @Override
        public void put(Object key, Object value) {
            try {
                delegate.put(key, value);
            } catch (Exception e) {
                log.warn("缓存写入失败，降级跳过: cache={}, key={}", delegate.getName(), key);
                manager.markRedisDown();
            }
        }

        @Override
        public void evict(Object key) {
            try {
                delegate.evict(key);
            } catch (Exception e) {
                log.warn("缓存清除失败，降级跳过: cache={}, key={}", delegate.getName(), key);
                manager.markRedisDown();
            }
        }

        @Override
        public void clear() {
            try {
                delegate.clear();
            } catch (Exception e) {
                log.warn("缓存清空失败，降级跳过: cache={}", delegate.getName());
                manager.markRedisDown();
            }
        }
    }
}
