package org.apache.roller.refactored.domain.model.weblog;

import org.apache.roller.refactored.domain.valueobjects.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Clean WeblogEntry Entity.
 *
 * REFACTORING IMPROVEMENTS from original WeblogEntry.java (1031 lines):
 * 
 * BEFORE (Design Smells):
 * - God Class: 100+ methods
 * - Feature Envy: Calls WeblogEntryManager directly
 * - Long Methods: getCommentsStillAllowed() 30+ lines with nested conditions
 * - Service Locator: WebloggerFactory.getWeblogger()
 * - Mixed concerns: Data + formatting + service calls
 * 
 * AFTER (Clean Design):
 * - Focused entity: Only entry state and domain rules
 * - No service dependencies
 * - Complex logic extracted to domain services
 * - Formatting moved to presentation layer
 * - Type-safe value objects
 */
public class WeblogEntry {
    
    // Identity
    private final EntryId id;
    private final WeblogId weblogId;
    private final String anchor;  // Unique URL-friendly identifier
    
    // Content
    private String title;
    private String text;
    private String summary;
    private String contentType;  // "text/plain", "text/html", etc.
    
    // Metadata
    private final UserId authorId;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
    private LocalDateTime updatedAt;
    
    // Organization
    private CategoryName category;
    private final Set<Tag> tags;
    
    // State
    private PublishStatus status;
    
    // Settings
    private EntrySettings settings;
    
    /**
     * Constructor for new entry.
     */
    public WeblogEntry(
        EntryId id,
        WeblogId weblogId,
        String anchor,
        UserId authorId,
        LocalDateTime createdAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.weblogId = Objects.requireNonNull(weblogId);
        this.anchor = Objects.requireNonNull(anchor);
        this.authorId = Objects.requireNonNull(authorId);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = createdAt;
        this.status = PublishStatus.draft();
        this.tags = new HashSet<>();
        this.settings = EntrySettings.defaults();
        this.contentType = "text/html";
    }
    
    // ========== DOMAIN LOGIC ==========
    
    /**
     * Update entry content.
     */
    public void updateContent(String title, String text, String summary) {
        this.title = Objects.requireNonNull(title, "Title cannot be null");
        this.text = Objects.requireNonNull(text, "Text cannot be null");
        this.summary = summary;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Publish the entry.
     * Domain rule: Sets publish timestamp when first published.
     */
    public void publish() {
        if (this.status.isDraft() || this.status.isPending()) {
            this.publishedAt = LocalDateTime.now();
        }
        this.status = PublishStatus.published();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Unpublish (revert to draft).
     */
    public void unpublish() {
        this.status = PublishStatus.draft();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Schedule for future publishing.
     */
    public void schedule(LocalDateTime scheduledTime) {
        if (scheduledTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot schedule in the past");
        }
        this.publishedAt = scheduledTime;
        this.status = PublishStatus.scheduled();
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Change category.
     */
    public void changeCategory(CategoryName category) {
        this.category = Objects.requireNonNull(category);
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Add a tag.
     */
    public void addTag(Tag tag) {
        this.tags.add(Objects.requireNonNull(tag));
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Remove a tag.
     */
    public void removeTag(Tag tag) {
        this.tags.remove(tag);
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Replace all tags.
     */
    public void setTags(Set<Tag> newTags) {
        this.tags.clear();
        this.tags.addAll(Objects.requireNonNull(newTags));
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Update entry settings.
     */
    public void updateSettings(EntrySettings settings) {
        this.settings = Objects.requireNonNull(settings);
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Check if entry is authored by given user.
     */
    public boolean isAuthoredBy(UserId userId) {
        return this.authorId.equals(userId);
    }
    
    /**
     * Check if entry is published (simple status check).
     * Note: Complex comment validation moved to CommentValidationService.
     */
    public boolean isPublished() {
        return status.isPublished();
    }
    
    // ========== GETTERS ==========
    
    public EntryId getId() { return id; }
    public WeblogId getWeblogId() { return weblogId; }
    public String getAnchor() { return anchor; }
    public String getTitle() { return title; }
    public String getText() { return text; }
    public String getSummary() { return summary; }
    public String getContentType() { return contentType; }
    public UserId getAuthorId() { return authorId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public CategoryName getCategory() { return category; }
    public Set<Tag> getTags() { return Collections.unmodifiableSet(tags); }
    public PublishStatus getStatus() { return status; }
    public EntrySettings getSettings() { return settings; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WeblogEntry)) return false;
        WeblogEntry that = (WeblogEntry) o;
        return id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

/**
 * Value object for entry settings (extracted from scattered fields).
 */
class EntrySettings {
    private final boolean allowComments;
    private final Integer commentDays;  // null = unlimited
    private final boolean pinnedToMain;
    private final String searchDescription;
    
    public EntrySettings(
        boolean allowComments,
        Integer commentDays,
        boolean pinnedToMain,
        String searchDescription
    ) {
        this.allowComments = allowComments;
        this.commentDays = commentDays;
        this.pinnedToMain = pinnedToMain;
        this.searchDescription = searchDescription;
    }
    
    public static EntrySettings defaults() {
        return new EntrySettings(true, 7, false, null);
    }
    
    public boolean isAllowComments() { return allowComments; }
    public Integer getCommentDays() { return commentDays; }
    public boolean isPinnedToMain() { return pinnedToMain; }
    public String getSearchDescription() { return searchDescription; }
}
