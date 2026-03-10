package org.apache.roller.refactored.domain.repositories;

import org.apache.roller.refactored.domain.model.weblog.WeblogEntry;
import org.apache.roller.refactored.domain.valueobjects.*;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for WeblogEntry aggregate.
 * 
 * REFACTORING from JPAWeblogEntryManagerImpl (1394 lines):
 * 
 * BEFORE:
 * - Single God class handling entries, categories, comments, tags, stats
 * - 40+ methods in one class
 * - Mixed persistence with business logic
 * 
 * AFTER:
 * - Focused repository for Entry aggregate only
 * - Categories, comments, tags have separate repositories
 * - Clean separation of persistence from domain logic
 */
public interface EntryRepository {
    
    /**
     * Find entry by ID.
     */
    Optional<WeblogEntry> findById(EntryId id);
    
    /**
     * Find entry by weblog and anchor.
     */
    Optional<WeblogEntry> findByAnchor(WeblogId weblogId, String anchor);
    
    /**
     * Search entries by criteria.
     * This replaces the old method with 13 parameters!
     */
    List<WeblogEntry> findByCriteria(EntrySearchCriteria criteria);
    
    /**
     * Find recent published entries for weblog.
     * 
     * This method replaces Weblog.getRecentWeblogEntries() which was
     * a design smell (POJO calling service layer).
     */
    List<WeblogEntry> findRecentPublished(
        WeblogId weblogId,
        Optional<CategoryName> category,
        Pagination pagination
    );
    
    /**
     * Find entries by tag.
     */
    List<WeblogEntry> findByTag(
        WeblogId weblogId,
        Tag tag,
        Pagination pagination
    );
    
    /**
     * Find pinned entries.
     */
    List<WeblogEntry> findPinned(Pagination pagination);
    
    /**
     * Get next entry chronologically.
     */
    Optional<WeblogEntry> findNext(EntryId currentEntryId);
    
    /**
     * Get previous entry chronologically.
     */
    Optional<WeblogEntry> findPrevious(EntryId currentEntryId);
    
    /**
     * Save entry (create or update).
     */
    WeblogEntry save(WeblogEntry entry);
    
    /**
     * Delete entry.
     */
    void delete(EntryId id);
    
    /**
     * Count entries in weblog.
     */
    long countByWeblog(WeblogId weblogId);
    
    /**
     * Count published entries in weblog.
     */
    long countPublishedByWeblog(WeblogId weblogId);
    
    /**
     * Check if anchor exists in weblog.
     */
    boolean existsByAnchor(WeblogId weblogId, String anchor);
}
