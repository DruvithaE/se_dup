package org.apache.roller.refactored.domain.valueobjects;

import java.util.Objects;

/**
 * Type-safe identifier for Entry entities.
 */
public final class EntryId {
    
    private final String value;
    
    private EntryId(String value) {
        Objects.requireNonNull(value, "EntryId cannot be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("EntryId cannot be empty");
        }
        this.value = value;
    }
    
    public static EntryId of(String value) {
        return new EntryId(value);
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EntryId)) return false;
        EntryId entryId = (EntryId) o;
        return value.equals(entryId.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return "EntryId{" + value + '}';
    }
}
