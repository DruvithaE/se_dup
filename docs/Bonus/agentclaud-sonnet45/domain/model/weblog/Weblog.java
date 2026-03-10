package org.apache.roller.refactored.domain.model.weblog;

import org.apache.roller.refactored.domain.valueobjects.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Clean Weblog Entity - Following Domain-Driven Design principles.
 * 
 * REFACTORING IMPROVEMENTS from original Weblog.java (926 lines):
 * 
 * BEFORE (Design Smells):
 * - God Class: 90+ methods, 50+ fields, multiple responsibilities
 * - Feature Envy: Calling managers directly (WebloggerFactory.getWeblogger()...)
 * - Service Locator Anti-pattern: Hidden dependencies
 * - Mixed concerns: Data + Business Logic + Service Coordination
 * - String IDs: No type safety
 * 
 * AFTER (Clean Design):
 * - Single Responsibility: Just weblog entity data and core domain logic
 * - No infrastructure dependencies: No managers, no service locator
 * - Type-safe IDs: WeblogId, OwnerId
 * - Immutable where possible
 * - Business logic ONLY related to weblog itself
 * - Query methods moved to Repository
 * - Statistics moved to separate service
 * 
 * Follows SOLID:
 * - SRP: Only weblog entity logic
 * - OCP: Can extend without modification
 * - LSP: Proper entity hierarchy
 * - ISP: Focused interface (implicit)
 * - DIP: No dependency on low-level modules
 */
public class Weblog {
    
    // Identity
    private final WeblogId id;
    private final WeblogHandle handle;  // Unique human-readable identifier
    
    // Basic Information
    private WeblogName name;
    private String tagline;
    private String description;
    
    // Ownership
    private final UserId ownerId;
    private final LocalDateTime createdAt;
    private LocalDateTime lastModified;
    
    // Configuration
    private WeblogSettings settings;
    
    // State
    private boolean active;
    private boolean visible;
    
    /**
     * Constructor for creating new weblog (called by factory or repository).
     */
    public Weblog(
        WeblogId id,
        WeblogHandle handle,
        WeblogName name,
        UserId ownerId,
        LocalDateTime createdAt
    ) {
        this.id = Objects.requireNonNull(id, "Weblog ID cannot be null");
        this.handle = Objects.requireNonNull(handle, "Weblog handle cannot be null");
        this.name = Objects.requireNonNull(name, "Weblog name cannot be null");
        this.ownerId = Objects.requireNonNull(ownerId, "Owner ID cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "Created date cannot be null");
        this.lastModified = createdAt;
        this.settings = WeblogSettings.defaults();
        this.active = true;
        this.visible = true;
    }
    
    // ========== DOMAIN LOGIC (Pure business rules) ==========
    
    /**
     * Update weblog information.
     * Domain logic: Validates and updates last modified timestamp.
     */
    public void updateInfo(WeblogName name, String tagline, String description) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.tagline = tagline;
        this.description = description;
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Deactivate the weblog.
     * Domain rule: Deactivated weblogs are not visible.
     */
    public void deactivate() {
        this.active = false;
        this.visible = false;
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Activate the weblog.
     */
    public void activate() {
        this.active = true;
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Hide weblog from public view.
     * Domain rule: Can be hidden even if active.
     */
    public void hide() {
        this.visible = false;
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Show weblog publicly.
     * Domain rule: Can only be shown if active.
     */
    public void show() {
        if (!active) {
            throw new IllegalStateException("Cannot show inactive weblog: " + id);
        }
        this.visible = true;
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Update weblog settings.
     */
    public void updateSettings(WeblogSettings settings) {
        this.settings = Objects.requireNonNull(settings, "Settings cannot be null");
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Check if weblog is owned by given user.
     */
    public boolean isOwnedBy(UserId userId) {
        return this.ownerId.equals(userId);
    }
    
    /**
     * Check if weblog is publicly accessible.
     * Domain rule: Must be both active AND visible.
     */
    public boolean isPubliclyAccessible() {
        return active && visible;
    }
    
    /**
     * Mark as modified (for when child entities change).
     */
    public void markModified() {
        this.lastModified = LocalDateTime.now();
    }
    
    // ========== GETTERS (Read-only access) ==========
    
    public WeblogId getId() {
        return id;
    }
    
    public WeblogHandle getHandle() {
        return handle;
    }
    
    public WeblogName getName() {
        return name;
    }
    
    public String getTagline() {
        return tagline;
    }
    
    public String getDescription() {
        return description;
    }
    
    public UserId getOwnerId() {
        return ownerId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getLastModified() {
        return lastModified;
    }
    
    public WeblogSettings getSettings() {
        return settings;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public boolean isVisible() {
        return visible;
    }
    
    // ========== EQUALITY & HASH CODE ==========
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Weblog)) return false;
        Weblog weblog = (Weblog) o;
        return id.equals(weblog.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Weblog{" +
               "id=" + id +
               ", handle=" + handle +
               ", name=" + name +
               ", active=" + active +
               ", visible=" + visible +
               '}';
    }
}

// ========== SUPPORTING VALUE OBJECTS ==========

/**
 * Value object for weblog handle (URL-friendly unique identifier).
 */
class WeblogHandle {
    private final String value;
    
    private WeblogHandle(String value) {
        Objects.requireNonNull(value, "Handle cannot be null");
        String trimmed = value.trim().toLowerCase();
        
        if (!trimmed.matches("^[a-z0-9-]+$")) {
            throw new IllegalArgumentException(
                "Handle must contain only lowercase letters, numbers, and hyphens: " + value
            );
        }
        
        if (trimmed.length() < 3 || trimmed.length() > 50) {
            throw new IllegalArgumentException(
                "Handle must be between 3 and 50 characters: " + trimmed.length()
            );
        }
        
        this.value = trimmed;
    }
    
    public static WeblogHandle of(String value) {
        return new WeblogHandle(value);
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WeblogHandle)) return false;
        WeblogHandle that = (WeblogHandle) o;
        return value.equals(that.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}

/**
 * Value object for weblog name.
 */
class WeblogName {
    private final String value;
    private static final int MAX_LENGTH = 255;
    
    private WeblogName(String value) {
        Objects.requireNonNull(value, "Weblog name cannot be null");
        String trimmed = value.trim();
        
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Weblog name cannot be empty");
        }
        
        if (trimmed.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                "Weblog name too long (" + trimmed.length() + " > " + MAX_LENGTH + ")"
            );
        }
        
        this.value = trimmed;
    }
    
    public static WeblogName of(String value) {
        return new WeblogName(value);
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WeblogName)) return false;
        WeblogName that = (WeblogName) o;
        return value.equals(that.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}

/**
 * Value object for weblog settings (extracted from 20+ primitive fields).
 */
class WeblogSettings {
    private final String locale;
    private final String timezone;
    private final boolean allowComments;
    private final boolean moderateComments;
    private final int defaultCommentDays;
    private final int entriesPerPage;
    
    public WeblogSettings(
        String locale,
        String timezone,
        boolean allowComments,
        boolean moderateComments,
        int defaultCommentDays,
        int entriesPerPage
    ) {
        this.locale = locale != null ? locale : "en_US";
        this.timezone = timezone != null ? timezone : "America/New_York";
        this.allowComments = allowComments;
        this.moderateComments = moderateComments;
        this.defaultCommentDays = Math.max(0, defaultCommentDays);
        this.entriesPerPage = Math.max(1, Math.min(entriesPerPage, 100));
    }
    
    public static WeblogSettings defaults() {
        return new WeblogSettings("en_US", "America/New_York", true, false, 7, 15);
    }
    
    // Getters...
    public String getLocale() { return locale; }
    public String getTimezone() { return timezone; }
    public boolean isAllowComments() { return allowComments; }
    public boolean isModerateComments() { return moderateComments; }
    public int getDefaultCommentDays() { return defaultCommentDays; }
    public int getEntriesPerPage() { return entriesPerPage; }
}
