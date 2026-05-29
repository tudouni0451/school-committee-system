package com.example.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.TimeUnit;

/**
 * 缓存配置
 * 当前使用 Caffeine 嵌入式缓存（本地开发）
 * 生产切换到 Redis 只需改配置：spring.cache.type=redis
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    @Primary
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)   // 写入后 10 分钟过期
                .maximumSize(100)                          // 最多缓存 100 个 key
                .recordStats()                              // 开启统计（方便监控命中率）
        );
        return manager;
    }

    /**
     * 专门用于首页数据的缓存（更长过期时间 + 更大容量）
     */
    @Bean
    public CacheManager homepageCacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                "carousel",         // 轮播图
                "recommendTasks",   // 推荐任务
                "ongoingTasks",     // 进行中任务
                "newTasks"          // 最新上架任务
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(30, TimeUnit.MINUTES)   // 首页数据变化不频繁
                .maximumSize(50)
                .recordStats()
        );
        return manager;
    }
}
