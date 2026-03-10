package org.apache.roller.refactored.domain.services;

import org.apache.roller.refactored.domain.model.weblog.Weblog;
import org.apache.roller.refactored.domain.model.weblog.WeblogEntry;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Domain Service for comment validation.
 * 
 * REFACTORING: Extracts complex business logic from WeblogEntry.
 * 
 * BEFORE (in WeblogEntry.java):
 * - 30+ line method getCommentsStillAllowed()
 * - Nested conditionals
 * - Multiple dependencies (WebloggerRuntimeConfig)
 * - Hard to test
 * 
 * AFTER:
 * - Clean domain service
 * - Single responsibility
 * - Easy to test
 * - Can inject configuration
 */
public class CommentValidationService {
    
    private final CommentConfiguration config;
    
    public CommentValidationService(CommentConfiguration config) {
        this.config = config;
    }
    
    /**
     * Determine if comments are allowed on an entry.
     * 
     * Business rules:
     * 1. Global config must allow comments
     * 2. Weblog must allow comments
     * 3. Entry must allow comments
     * 4. Entry must be within comment days window (if set)
     */
    public boolean areCommentsAllowed(WeblogEntry entry, Weblog weblog) {
        // Rule 1: Global configuration
        if (!config.isCommentsEnabledGlobally()) {
            return false;
        }
        
        // Rule 2: Weblog allows comments
        if (!weblog.getSettings().isAllowComments()) {
            return false;
        }
        
        // Rule 3: Entry allows comments
        if (!entry.getSettings().isAllowComments()) {
            return false;
        }
        
        // Rule 4: Within comment window
        return isWithinCommentWindow(entry);
    }
    
    /**
     * Check if entry is within its comment acceptance window.
     */
    private boolean isWithinCommentWindow(WeblogEntry entry) {
        Integer commentDays = entry.getSettings().getCommentDays();
        
        // Null or 0 means unlimited
        if (commentDays == null || commentDays == 0) {
            return true;
        }
        
        // Use publish time, or creation time if not published
        LocalDateTime referenceTime = entry.getPublishedAt() != null ?
                                      entry.getPublishedAt() :
                                      entry.getCreatedAt();
        
        LocalDateTime expiryTime = referenceTime.plusDays(commentDays);
        LocalDateTime now = LocalDateTime.now();
        
        return now.isBefore(expiryTime);
    }
    
    /**
     * Calculate days remaining in comment window.
     */
    public long getDaysRemainingForComments(WeblogEntry entry) {
        if (!entry.getSettings().isAllowComments()) {
            return 0;
        }
        
        Integer commentDays = entry.getSettings().getCommentDays();
        if (commentDays == null || commentDays == 0) {
            return Long.MAX_VALUE; // Unlimited
        }
        
        LocalDateTime referenceTime = entry.getPublishedAt() != null ?
                                      entry.getPublishedAt() :
                                      entry.getCreatedAt();
        
        LocalDateTime expiryTime = referenceTime.plusDays(commentDays);
        LocalDateTime now = LocalDateTime.now();
        
        return ChronoUnit.DAYS.between(now, expiryTime);
    }
}

/**
 * Configuration interface for comment settings.
 * Can be implemented by reading from WebloggerConfig.
 */
interface CommentConfiguration {
    boolean isCommentsEnabledGlobally();
    boolean isModerationRequiredGlobally();
}
