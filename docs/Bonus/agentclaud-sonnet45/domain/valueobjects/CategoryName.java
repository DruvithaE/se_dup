package org.apache.roller.refactored.domain.valueobjects;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing a category name.
 * 
 * Encapsulates validation rules for category names.
 */
public final class CategoryName {
    
    private final String value;
    private static final int MAX_LENGTH = 255;
    private static final Pattern VALID_PATTERN = Pattern.compile("^[a-zA-Z0-9_\\- ]+$");
    
    private CategoryName(String value) {
        Objects.requireNonNull(value, "Category name cannot be null");
        String trimmed = value.trim();
        
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }
        
        if (trimmed.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                "Category name cannot exceed " + MAX_LENGTH + " characters: " + trimmed.length()
            );
        }
        
        if (!VALID_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                "Category name contains invalid characters. Only alphanumeric, spaces, hyphens, and underscores allowed: " + trimmed
            );
        }
        
        this.value = trimmed;
    }
    
    public static CategoryName of(String value) {
        return new CategoryName(value);
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CategoryName)) return false;
        CategoryName that = (CategoryName) o;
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
