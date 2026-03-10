package org.apache.roller.refactored.domain.valueobjects;

import java.util.Locale;
import java.util.Objects;

/**
 * Value object representing a weblog entry tag.
 * 
 * Encapsulates tag normalization logic that was previously scattered.
 * Ensures tags are always in canonical form.
 */
public final class Tag {
    
    private final String normalizedName;
    
    private Tag(String name, Locale locale) {
        Objects.requireNonNull(name, "Tag name cannot be null");
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be empty");
        }
        this.normalizedName = normalize(name, locale);
    }
    
    /**
     * Create tag with default locale normalization.
     */
    public static Tag of(String name) {
        return new Tag(name, Locale.getDefault());
    }
    
    /**
     * Create tag with specific locale for normalization.
     */
    public static Tag of(String name, Locale locale) {
        return new Tag(name, locale);
    }
    
    /**
     * Get the normalized tag name.
     */
    public String getName() {
        return normalizedName;
    }
    
    /**
     * Normalize tag name.
     * - Trim whitespace
     * - Lowercase (locale-aware)
     * - Remove special characters if needed
     * 
     * This consolidates tag normalization logic that was previously
     * duplicated across the codebase.
     */
    private static String normalize(String name, Locale locale) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be empty");
        }
        
        // Trim and lowercase
        String normalized = name.trim().toLowerCase(locale);
        
        // Remove leading/trailing special characters
        normalized = normalized.replaceAll("^[^a-zA-Z0-9]+", "");
        normalized = normalized.replaceAll("[^a-zA-Z0-9]+$", "");
        
        // Replace multiple spaces with single space
        normalized = normalized.replaceAll("\\s+", " ");
        
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Tag name becomes empty after normalization: " + name);
        }
        
        return normalized;
    }
    
    /**
     * Check if this tag matches the given name (case-insensitive).
     */
    public boolean matches(String name) {
        return normalizedName.equalsIgnoreCase(name);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tag)) return false;
        Tag tag = (Tag) o;
        return normalizedName.equals(tag.normalizedName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(normalizedName);
    }
    
    @Override
    public String toString() {
        return normalizedName;
    }
}
