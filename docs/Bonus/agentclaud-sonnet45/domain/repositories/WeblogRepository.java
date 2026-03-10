package org.apache.roller\refactored.domain.repositories;

import org.apache.roller.refactored.domain.model.weblog.Weblog;
import org.apache.roller.refactored.domain.valueobjects.*;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Weblog aggregate.
 * 
 * Follows Repository Pattern (Domain-Driven Design).
 * 
 * REFACTORING IMPROVEMENTS from original managers:
 * 
 * BEFORE:
 * - WeblogManager, UserManager, etc. mixed concerns
 * - Methods scattered across multiple manager classes
 * - No clear aggregate boundaries
 * - Concrete JPA implementations exposed
 * 
 * AFTER:
 * - Clean abstraction for weblog persistence
 * - Focused on Weblog aggregate only
 * - Infrastructure-agnostic (can swap JPA for anything)
 * - Testable (easy to create in-memory implementations)
 * - Follows DIP (depend on abstraction, not implementation)
 */
public interface WeblogRepository {
    
    /**
     * Find weblog by its unique identifier.
     * @return Optional containing weblog if found, empty otherwise
     */
    Optional<Weblog> findById(WeblogId id);
    
    /**
     * Find weblog by its unique handle.
     * @return Optional containing weblog if found, empty otherwise
     */
    Optional<Weblog> findByHandle(WeblogHandle handle);
    
    /**
     * Find all weblogs owned by a user.
     */
    List<Weblog> findByOwner(UserId ownerId);
    
    /**
     * Find all active and visible weblogs.
     * @param pagination Pagination parameters
     */
    List<Weblog> findPublicWeblogs(Pagination pagination);
    
    /**
     * Find weblogs matching criteria.
     * Suitable for admin/search scenarios.
     */
    List<Weblog> findByCriteria(WeblogSearchCriteria criteria);
    
    /**
     * Save a weblog (create or update).
     * @return The persisted weblog
     */
    Weblog save(Weblog weblog);
    
    /**
     * Delete a weblog.
     * Note: Should cascade delete entries, comments, etc.
     */
    void delete(WeblogId id);
    
    /**
     * Check if handle is already in use.
     */
    boolean existsByHandle(WeblogHandle handle);
    
    /**
     * Count total weblogs.
     */
    long count();
    
    /**
     * Count public (active and visible) weblogs.
     */
    long countPublic();
}

/**
 * Supporting search criteria for admin queries.
 */
class WeblogSearchCriteria {
    private final Optional<UserId> ownerId;
    private final Optional<Boolean> active;
    private final Optional<Boolean> visible;
    private final Optional<String> nameContains;
    private final Pagination pagination;
    
    // Builder pattern similar to EntrySearchCriteria
    private WeblogSearchCriteria(Builder builder) {
        this.ownerId = Optional.ofNullable(builder.ownerId);
        this.active = Optional.ofNullable(builder.active);
        this.visible = Optional.ofNullable(builder.visible);
        this.nameContains = Optional.ofNullable(builder.nameContains);
        this.pagination = builder.pagination != null ? builder.pagination : Pagination.firstPage();
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private UserId ownerId;
        private Boolean active;
        private Boolean visible;
        private String nameContains;
        private Pagination pagination;
        
        public Builder ownedBy(UserId ownerId) {
            this.ownerId = ownerId;
            return this;
        }
        
        public Builder active(boolean active) {
            this.active = active;
            return this;
        }
        
        public Builder visible(boolean visible) {
            this.visible = visible;
            return this;
        }
        
        public Builder nameContains(String text) {
            this.nameContains = text;
            return this;
        }
        
        public Builder withPagination(Pagination pagination) {
            this.pagination = pagination;
            return this;
        }
        
        public WeblogSearchCriteria build() {
            return new WeblogSearchCriteria(this);
        }
    }
    
    public Optional<UserId> getOwnerId() { return ownerId; }
    public Optional<Boolean> getActive() { return active; }
    public Optional<Boolean> getVisible() { return visible; }
    public Optional<String> getNameContains() { return nameContains; }
    public Pagination getPagination() { return pagination; }
}
