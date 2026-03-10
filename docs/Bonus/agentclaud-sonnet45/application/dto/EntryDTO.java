package org.apache.roller.refactored.application.dto;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Data Transfer Object for WeblogEntry.
 * 
 * WHY DTOs?
 * - Decouples presentation layer from domain entities
 * - Prevents accidental modification of entities
 * - Can shape data specifically for UI needs
 * - Easier serialization (JSON, XML, etc.)
 * - Prevents lazy-loading issues with JPA entities
 */
public class EntryDTO {
    
    private final String id;
    private final String weblogId;
    private final String title;
    private final String summary;
    private final String anchor;
    private final LocalDateTime publishedAt;
    private final String status;
    private final Set<String> tags;
    
    public EntryDTO(
        String id,
        String weblogId,
        String title,
        String summary,
        String anchor,
        LocalDateTime publishedAt,
        String status,
        Set<String> tags
    ) {
        this.id = id;
        this.weblogId = weblogId;
        this.title = title;
        this.summary = summary;
        this.anchor = anchor;
        this.publishedAt = publishedAt;
        this.status = status;
        this.tags = tags;
    }
    
    // Getters only (immutable)
    public String getId() { return id; }
    public String getWeblogId() { return weblogId; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getAnchor() { return anchor; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public String getStatus() { return status; }
    public Set<String> getTags() { return tags; }
}
