package org.apache.roller.refactored.domain.valueobjects;

import java.util.Objects;

/**
 * Type-safe identifier for Weblog entities.
 * Replaces primitive String ID to prevent mixing different entity IDs.
 * 
 * Design Improvement:
 * - Type safety: Cannot accidentally pass EntryId where WeblogId expected
 * - Immutable: Thread-safe and prevents accidental modification
 * - Validation: Ensures IDs are never null or empty
 */
public final class WeblogId {
    
    private final String value;
    
    private WeblogId(String value) {
        Objects.requireNonNull(value, "WeblogId cannot be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("WeblogId cannot be empty");
        }
        this.value = value;
    }
    
    /**
     * Factory method to create WeblogId from string.
     */
    public static WeblogId of(String value) {
        return new WeblogId(value);
    }
    
    /**
     * Get the raw ID value.
     */
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WeblogId)) return false;
        WeblogId weblogId = (WeblogId) o;
        return value.equals(weblogId.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return "WeblogId{" + value + '}';
    }
}
