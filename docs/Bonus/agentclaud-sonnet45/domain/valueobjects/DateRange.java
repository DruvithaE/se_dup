package org.apache.roller.refactored.domain.valueobjects;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Value object representing a date range.
 * 
 * Replaces scattered 'Date startDate, Date endDate' parameters.
 * 
 * Design Improvements:
 * - Encapsulates date range logic
 * - Validation ensures start is before end
 * - Type-safe - uses Java 8 LocalDate/LocalDateTime
 * - Can add useful methods like contains(), overlaps()
 */
public final class DateRange {
    
    private final LocalDateTime start;
    private final LocalDateTime end;
    
    private DateRange(LocalDateTime start, LocalDateTime end) {
        Objects.requireNonNull(start, "Start date cannot be null");
        Objects.requireNonNull(end, "End date cannot be null");
        
        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                "Start date must be before or equal to end date. " + 
                "Start: " + start + ", End: " + end
            );
        }
        
        this.start = start;
        this.end = end;
    }
    
    /**
     * Create date range with explicit start and end times.
     */
    public static DateRange of(LocalDateTime start, LocalDateTime end) {
        return new DateRange(start, end);
    }
    
    /**
     * Create date range from dates (inclusive of entire days).
     */
    public static DateRange ofDates(LocalDate startDate, LocalDate endDate) {
        return new DateRange(
            startDate.atStartOfDay(),
            endDate.plusDays(1).atStartOfDay().minusNanos(1)
        );
    }
    
    /**
     * Create date range from start date with specified number of days.
     */
    public static DateRange fromStartForDays(LocalDate startDate, int days) {
        if (days <= 0) {
            throw new IllegalArgumentException("Days must be positive: " + days);
        }
        LocalDate endDate = startDate.plusDays(days - 1);
        return ofDates(startDate, endDate);
    }
    
    /**
     * Create date range for last N days (including today).
     */
    public static DateRange lastDays(int days) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days - 1);
        return ofDates(startDate, today);
    }
    
    /**
     * Create date range for current month.
     */
    public static DateRange currentMonth() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        return ofDates(firstDayOfMonth, lastDayOfMonth);
    }
    
    /**
     * Create unbounded date range (represents "all time").
     */
    public static DateRange unbounded() {
        return new DateRange(
            LocalDateTime.of(1900, 1, 1, 0, 0),
            LocalDateTime.of(2100, 12, 31, 23, 59, 59)
        );
    }
    
    public LocalDateTime getStart() {
        return start;
    }
    
    public LocalDateTime getEnd() {
        return end;
    }
    
    /**
     * Check if this date range contains the given date/time.
     */
    public boolean contains(LocalDateTime dateTime) {
        return !dateTime.isBefore(start) && !dateTime.isAfter(end);
    }
    
    /**
     * Check if this date range overlaps with another.
     */
    public boolean overlaps(DateRange other) {
        return !this.end.isBefore(other.start) && !other.end.isBefore(this.start);
    }
    
    /**
     * Get duration in days.
     */
    public long getDurationInDays() {
        return java.time.Duration.between(start, end).toDays();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DateRange)) return false;
        DateRange dateRange = (DateRange) o;
        return start.equals(dateRange.start) && end.equals(dateRange.end);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }
    
    @Override
    public String toString() {
        return "DateRange{from=" + start + ", to=" + end + '}';
    }
}
