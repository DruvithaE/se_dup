package org.apache.roller.refactored.domain.valueobjects;

import java.util.Objects;

/**
 * Value object representing pagination parameters.
 * 
 * Replaces scattered 'int offset, int length' parameters.
 * 
 * Design Improvements:
 * - Single object instead of multiple parameters
 * - Validation ensures valid pagination (non-negative values)
 * - Immutable - thread-safe
 * - Can add methods like hasNext(), hasPrevious(), getPage()
 */
public final class Pagination {
    
    private final int offset;
    private final int maxResults;
    
    private static final int DEFAULT_MAX_RESULTS = 20;
    private static final int MAX_ALLOWED_RESULTS = 100;
    
    private Pagination(int offset, int maxResults) {
        if (offset < 0) {
            throw new IllegalArgumentException("Offset cannot be negative: " + offset);
        }
        if (maxResults <= 0) {
            throw new IllegalArgumentException("MaxResults must be positive: " + maxResults);
        }
        if (maxResults > MAX_ALLOWED_RESULTS) {
            throw new IllegalArgumentException(
                "MaxResults cannot exceed " + MAX_ALLOWED_RESULTS + ": " + maxResults
            );
        }
        this.offset = offset;
        this.maxResults = maxResults;
    }
    
    /**
     * Create pagination with specified offset and max results.
     */
    public static Pagination of(int offset, int maxResults) {
        return new Pagination(offset, maxResults);
    }
    
    /**
     * Create pagination for first page with default size.
     */
    public static Pagination firstPage() {
        return new Pagination(0, DEFAULT_MAX_RESULTS);
    }
    
    /**
     * Create pagination for first page with specified size.
     */
    public static Pagination firstPage(int maxResults) {
        return new Pagination(0, maxResults);
    }
    
    /**
     * Create pagination for specific page number (0-based).
     */
    public static Pagination forPage(int pageNumber, int pageSize) {
        if (pageNumber < 0) {
            throw new IllegalArgumentException("Page number cannot be negative: " + pageNumber);
        }
        return new Pagination(pageNumber * pageSize, pageSize);
    }
    
    public int getOffset() {
        return offset;
    }
    
    public int getMaxResults() {
        return maxResults;
    }
    
    /**
     * Get the page number (0-based).
     */
    public int getPageNumber() {
        return offset / maxResults;
    }
    
    /**
     * Get pagination for next page.
     */
    public Pagination nextPage() {
        return new Pagination(offset + maxResults, maxResults);
    }
    
    /**
     * Get pagination for previous page.
     */
    public Pagination previousPage() {
        if (offset == 0) {
            throw new IllegalStateException("Already on first page");
        }
        int newOffset = Math.max(0, offset - maxResults);
        return new Pagination(newOffset, maxResults);
    }
    
    /**
     * Check if there's a previous page.
     */
    public boolean hasPrevious() {
        return offset > 0;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pagination)) return false;
        Pagination that = (Pagination) o;
        return offset == that.offset && maxResults == that.maxResults;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(offset, maxResults);
    }
    
    @Override
    public String toString() {
        return "Pagination{offset=" + offset + ", maxResults=" + maxResults + 
               ", page=" + getPageNumber() + '}';
    }
}
