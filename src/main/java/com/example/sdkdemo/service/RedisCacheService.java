package com.example.sdkdemo.service;

import com.example.sdkdemo.dto.CreateUserRequest;
import com.example.sdkdemo.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class RedisCacheService {

    // Cache key patterns for user-related data
    private static final String CACHE_KEY_ALL_USERS = "users:all";
    private static final String CACHE_KEY_USER_ID = "user:id:";
    private static final String CACHE_KEY_USER_EMAIL = "user:email:";

    /**
     * Cache all users - useful for read-heavy scenarios
     */
    @Cacheable(value = "users", key = CACHE_KEY_ALL_USERS, unless = "#result.size() == 0")
    public Iterable<User> cacheAllUsers() {
        log.debug("Caching all users");
        return null; // Will be populated by service layer
    }

    /**
     * Cache a single user by ID
     *
     * @param id the user ID
     * @return the cached user
     */
    @Cacheable(value = "user", key = CACHE_KEY_USER_ID + "#id")
    public User cacheUserById(Long id) {
        log.debug("Caching user by ID: {}", id);
        return null; // Will be populated by service layer
    }

    /**
     * Cache a user by email
     *
     * @param email the user email
     * @return the cached user
     */
    @Cacheable(value = "user", key = CACHE_KEY_USER_EMAIL + "#email")
    public User cacheUserByEmail(String email) {
        log.debug("Caching user by email: {}", email);
        return null; // Will be populated by service layer
    }

    /**
     * Update cached user when user is modified
     *
     * @param id the user ID
     * @param user the updated user
     * @return the updated cached user
     */
    @CachePut(value = "user", key = CACHE_KEY_USER_ID + "#id")
    public User updateCachedUser(Long id, User user) {
        log.debug("Updating cached user: {}", id);
        return user;
    }

    /**
     * Evict cached user when user is deleted
     *
     * @param id the user ID
     */
    @CacheEvict(value = "user", key = CACHE_KEY_USER_ID + "#id")
    public void evictCachedUser(Long id) {
        log.debug("Evicting cached user: {}", id);
    }

    /**
     * Evict all cached users
     */
    @CacheEvict(value = "users", allEntries = true)
    public void evictAllCachedUsers() {
        log.debug("Evicting all cached users");
    }
}