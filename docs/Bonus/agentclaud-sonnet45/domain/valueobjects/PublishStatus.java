package org.apache.roller.refactored.domain.valueobjects;

import java.util.Objects;

/**
 * Value object representing publish status of weblog entry.
 * 
 * Replaces String or enum scattered across codebase.
 * Provides type safety and business rules.
 */
public final class PublishStatus {
    
    public enum Status {
        DRAFT,
        PUBLISHED,
        PENDING,
        SCHEDULED
    }
    
    private final Status value;
    
    private PublishStatus(Status value) {
        this.value = Objects.requireNonNull(value, "PublishStatus cannot be null");
    }
    
    public static PublishStatus draft() {
        return new PublishStatus(Status.DRAFT);
    }
    
    public static PublishStatus published() {
        return new PublishStatus(Status.PUBLISHED);
    }
    
    public static PublishStatus pending() {
        return new PublishStatus(Status.PENDING);
    }
    
    public static PublishStatus scheduled() {
        return new PublishStatus(Status.SCHEDULED);
    }
    
    public static PublishStatus of(Status status) {
        return new PublishStatus(status);
    }
    
    public Status getValue() {
        return value;
    }
    
    public boolean isDraft() {
        return value == Status.DRAFT;
    }
    
    public boolean isPublished() {
        return value == Status.PUBLISHED;
    }
    
    public boolean isPending() {
        return value == Status.PENDING;
    }
    
    public boolean isScheduled() {
        return value == Status.SCHEDULED;
    }
    
    public boolean isPubliclyVisible() {
        return value == Status.PUBLISHED;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PublishStatus)) return false;
        PublishStatus that = (PublishStatus) o;
        return value == that.value;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return "PublishStatus{" + value + '}';
    }
}
