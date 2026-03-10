package org.apache.roller.refactored.domain.valueobjects;

import java.util.Objects;

/**
 * Type-safe identifier for User entities.
 */
public final class UserId {
    
    private final String value;
    
    private UserId(String value) {
        Objects.requireNonNull(value, "UserId cannot be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("UserId cannot be empty");
        }
        this.value = value;
    }
    
    public static UserId of(String value) {
        return new UserId(value);
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserId)) return false;
        UserId userId = (UserId) o;
        return value.equals(userId.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return "UserId{" + value + '}';
    }
}
