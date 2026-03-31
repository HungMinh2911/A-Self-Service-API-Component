package com.Self_Service.Self_Service.service;

import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * In-memory blacklist for invalidated JWT token IDs (jti).
 * When a user logs out, their token's jti is added here so it cannot be reused.
 * Note: In a production environment, replace with a Redis-backed store to support
 * multi-instance deployments.
 */
@Service
public class TokenBlacklistService {

    private final Set<String> blacklistedJtis =
            Collections.synchronizedSet(new HashSet<>());

    /**
     * Adds a jti to the blacklist.
     */
    public void blacklist(String jti) {
        blacklistedJtis.add(jti);
    }

    /**
     * Returns true if the jti has been blacklisted (i.e. the token was logged out).
     */
    public boolean isBlacklisted(String jti) {
        return blacklistedJtis.contains(jti);
    }
}
