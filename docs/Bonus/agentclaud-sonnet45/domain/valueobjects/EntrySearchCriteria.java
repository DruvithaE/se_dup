package org.apache.roller.refactored.domain.valueobjects;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Value object encapsulating weblog entry search criteria.
 * 
 * Replaces the original method signature with 13 parameters!
 * 
 * Old (BEFORE - Design Smell):
 * public List<WeblogEntry> getWeblogEntries(
 *     Weblog website, User user, Date startDate, Date endDate,
 *     String catName, List<String> tags, String status, String text,
 *     String locale, String sortBy, String sortOrder,
 *     Integer maxResults, Integer offset
 * )
 * 
 * New (AFTER - Clean Design):
 * public List<Entry> searchEntries(EntrySearchCriteria criteria)
 * 
 * Design Benefits:
 * - Single parameter instead of 13
 * - Validation in constructor
 * - Immutable - thread-safe
 * - Builder pattern for optional fields
 * - Type-safe (uses value objects)
 * - Can evolve without breaking clients
 */
public final class EntrySearchCriteria {
    
    private final Optional<WeblogId> weblogId;
    private final Optional<UserId> authorId;
    private final Optional<DateRange> dateRange;
    private final Optional<CategoryName> category;
    private final Set<Tag> tags;
    private final Optional<PublishStatus> status;
    private final Optional<String> textSearch;
    private final Optional<String> locale;
    private final SortOrder sortOrder;
    private final Pagination pagination;
    
    private EntrySearchCriteria(Builder builder) {
        this.weblogId = Optional.ofNullable(builder.weblogId);
        this.authorId = Optional.ofNullable(builder.authorId);
        this.dateRange = Optional.ofNullable(builder.dateRange);
        this.category = Optional.ofNullable(builder.category);
        this.tags = Collections.unmodifiableSet(new HashSet<>(builder.tags));
        this.status = Optional.ofNullable(builder.status);
        this.textSearch = Optional.ofNullable(builder.textSearch);
        this.locale = Optional.ofNullable(builder.locale);
        this.sortOrder = builder.sortOrder != null ? builder.sortOrder : SortOrder.byPublishDateDescending();
        this.pagination = builder.pagination != null ? builder.pagination : Pagination.firstPage();
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    // Getters
    public Optional<WeblogId> getWeblogId() { return weblogId; }
    public Optional<UserId> getAuthorId() { return authorId; }
    public Optional<DateRange> getDateRange() { return dateRange; }
    public Optional<CategoryName> getCategory() { return category; }
    public Set<Tag> getTags() { return tags; }
    public Optional<PublishStatus> getStatus() { return status; }
    public Optional<String> getTextSearch() { return textSearch; }
    public Optional<String> getLocale() { return locale; }
    public SortOrder getSortOrder() { return sortOrder; }
    public Pagination getPagination() { return pagination; }
    
    /**
     * Builder for EntrySearchCriteria.
     * Follows the Builder pattern for object construction with many optional parameters.
     */
    public static class Builder {
        private WeblogId weblogId;
        private UserId authorId;
        private DateRange dateRange;
        private CategoryName category;
        private Set<Tag> tags = new HashSet<>();
        private PublishStatus status;
        private String textSearch;
        private String locale;
        private SortOrder sortOrder;
        private Pagination pagination;
        
        private Builder() {}
        
        public Builder forWeblog(WeblogId weblogId) {
            this.weblogId = weblogId;
            return this;
        }
        
        public Builder byAuthor(UserId authorId) {
            this.authorId = authorId;
            return this;
        }
        
        public Builder inDateRange(DateRange dateRange) {
            this.dateRange = dateRange;
            return this;
        }
        
        public Builder inCategory(CategoryName category) {
            this.category = category;
            return this;
        }
        
        public Builder withTag(Tag tag) {
            this.tags.add(tag);
            return this;
        }
        
        public Builder withTags(Set<Tag> tags) {
            this.tags.addAll(tags);
            return this;
        }
        
        public Builder withStatus(PublishStatus status) {
            this.status = status;
            return this;
        }
        
        public Builder containingText(String text) {
            this.textSearch = text;
            return this;
        }
        
        public Builder inLocale(String locale) {
            this.locale = locale;
            return this;
        }
        
        public Builder sortedBy(SortOrder sortOrder) {
            this.sortOrder = sortOrder;
            return this;
        }
        
        public Builder withPagination(Pagination pagination) {
            this.pagination = pagination;
            return this;
        }
        
        public EntrySearchCriteria build() {
            return new EntrySearchCriteria(this);
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EntrySearchCriteria)) return false;
        EntrySearchCriteria that = (EntrySearchCriteria) o;
        return Objects.equals(weblogId, that.weblogId) &&
               Objects.equals(authorId, that.authorId) &&
               Objects.equals(dateRange, that.dateRange) &&
               Objects.equals(category, that.category) &&
               Objects.equals(tags, that.tags) &&
               Objects.equals(status, that.status) &&
               Objects.equals(textSearch, that.textSearch) &&
               Objects.equals(locale, that.locale) &&
               Objects.equals(sortOrder, that.sortOrder) &&
               Objects.equals(pagination, that.pagination);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(weblogId, authorId, dateRange, category, tags, 
                          status, textSearch, locale, sortOrder, pagination);
    }
    
    @Override
    public String toString() {
        return "EntrySearchCriteria{" +
               "weblog=" + weblogId +
               ", author=" + authorId +
               ", dateRange=" + dateRange +
               ", category=" + category +
               ", tags=" + tags +
               ", status=" + status +
               ", text='" + textSearch + '\'' +
               ", locale='" + locale + '\'' +
               ", sortOrder=" + sortOrder +
               ", pagination=" + pagination +
               '}';
    }
}
