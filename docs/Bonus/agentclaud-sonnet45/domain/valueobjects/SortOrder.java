package org.apache.roller.refactored.domain.valueobjects;

import java.util.Objects;

/**
 * Value object representing sort order for queries.
 * 
 * Replaces String parameters like "sortBy" and "sortOrder".
 * Provides type safety and prevents invalid combinations.
 */
public final class SortOrder {
    
    public enum Field {
        PUBLISH_DATE,
        UPDATE_DATE,
        TITLE,
        COMMENT_COUNT,
        HIT_COUNT
    }
    
    public enum Direction {
        ASCENDING,
        DESCENDING
    }
    
    private final Field field;
    private final Direction direction;
    
    private SortOrder(Field field, Direction direction) {
        this.field = Objects.requireNonNull(field, "Sort field cannot be null");
        this.direction = Objects.requireNonNull(direction, "Sort direction cannot be null");
    }
    
    public static SortOrder of(Field field, Direction direction) {
        return new SortOrder(field, direction);
    }
    
    public static SortOrder byPublishDateDescending() {
        return new SortOrder(Field.PUBLISH_DATE, Direction.DESCENDING);
    }
    
    public static SortOrder byPublishDateAscending() {
        return new SortOrder(Field.PUBLISH_DATE, Direction.ASCENDING);
    }
    
    public static SortOrder byUpdateDateDescending() {
        return new SortOrder(Field.UPDATE_DATE, Direction.DESCENDING);
    }
    
    public static SortOrder byTitleAscending() {
        return new SortOrder(Field.TITLE, Direction.ASCENDING);
    }
    
    public static SortOrder byCommentCountDescending() {
        return new SortOrder(Field.COMMENT_COUNT, Direction.DESCENDING);
    }
    
    public static SortOrder byHitCountDescending() {
        return new SortOrder(Field.HIT_COUNT, Direction.DESCENDING);
    }
    
    public Field getField() {
        return field;
    }
    
    public Direction getDirection() {
        return direction;
    }
    
    public boolean isAscending() {
        return direction == Direction.ASCENDING;
    }
    
    public boolean isDescending() {
        return direction == Direction.DESCENDING;
    }
    
    /**
     * Reverse the direction of this sort order.
     */
    public SortOrder reverse() {
        Direction newDirection = direction == Direction.ASCENDING ? 
                                Direction.DESCENDING : Direction.ASCENDING;
        return new SortOrder(field, newDirection);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SortOrder)) return false;
        SortOrder sortOrder = (SortOrder) o;
        return field == sortOrder.field && direction == sortOrder.direction;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(field, direction);
    }
    
    @Override
    public String toString() {
        return "SortOrder{" + field + " " + direction + '}';
    }
}
