package com.construction.config.cache;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.CachingUserDetailsService;
import org.springframework.security.core.userdetails.UserCache;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.cache.SpringCacheBasedUserCache;

import java.util.Objects;

@Configuration
public class UserCacheConfig {

    @Bean("cmpUserCache")
    public UserCache userCache(CacheManager cacheManager) {
        return new SpringCacheBasedUserCache(
                Objects.requireNonNull(cacheManager.getCache("users"))
        );
    }

    @Bean
    public UserDetailsService userDetailsService(
            @Qualifier("cmpUserDetailsService") UserDetailsService delegate,
            @Qualifier("cmpUserCache") UserCache userCache) {

        CachingUserDetailsService cachingService = new CachingUserDetailsService(delegate);

        cachingService.setUserCache(userCache);

        return cachingService;
    }
}
