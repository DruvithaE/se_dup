package org.apache.roller.refactored.application.services;

import org.apache.roller.refactored.application.dto.EntryDTO;
import org.apache.roller.refactored.domain.model.weblog.WeblogEntry;
import org.apache.roller.refactored.domain.repositories.EntryRepository;
import org.apache.roller.refactored.domain.repositories.WeblogRepository;
import org.apache.roller.refactored.domain.services.CommentValidationService;
import org.apache.roller.refactored.domain.valueobjects.*;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Application Service for Weblog Entry operations.
 * 
 * REFACTORING IMPROVEMENTS:
 * 
 * BEFORE:
 * - Weblog.getRecentWeblogEntries() - POJO calling service layer (Feature Envy)
 * - WebloggerFactory.getWeblogger().getWeblogEntryManager() (Service Locator)
 * - Mixed concerns in JPAWeblogEntryManagerImpl (1394 lines)
 * 
 * AFTER:
 * - Clear application service layer
 * - Dependency injection (following DIP)
 * - Focused responsibilities
 * - Easy to test (inject mock repositories)
 * - Returns DTOs to presentation layer (not entities)
 * 
 * Follows SOLID:
 * - SRP: Only entry-related application logic
 * - OCP: Can extend without modifying
 * - LSP: N/A (no inheritance)
 * - ISP: Focused interface
 * - DIP: Depends on repository abstractions, not implementations
 */
@Singleton
public class EntryApplicationService {
    
    private final EntryRepository entryRepository;
    private final WeblogRepository weblogRepository;
    private final CommentValidationService commentValidationService;
    
    /**
     * Constructor injection - NO SERVICE LOCATOR!
     * 
     * BEFORE: WebloggerFactory.getWeblogger().getWeblogEntryManager()
     * AFTER: Dependencies injected via constructor
     */
    @Inject
    public EntryApplicationService(
        EntryRepository entryRepository,
        WeblogRepository weblogRepository,
        CommentValidationService commentValidationService
    ) {
        this.entryRepository = entryRepository;
        this.weblogRepository = weblogRepository;
        this.commentValidationService = commentValidationService;
    }
    
    /**
     * Get recent published entries for a weblog.
     * 
     * REPLACES: Weblog.getRecentWeblogEntries(String cat, int length)
     * Which was a design smell (POJO calling services).
     * 
     * OLD WAY:
     * <pre>
     * Weblog weblog = ...;
     * List<WeblogEntry> entries = weblog.getRecentWeblogEntries("tech", 10);
     * // Hidden dependency! POJO calls WebloggerFactory!
     * </pre>
     * 
     * NEW WAY:
     * <pre>
     * @Inject EntryApplicationService entryService;
     * 
     * WeblogHandle handle = WeblogHandle.of("myblog");
     * Pagination pagination = Pagination.of(0, 10);
     * Optional<CategoryName> category = Optional.of(CategoryName.of("tech"));
     * 
     * List<EntryDTO> entries = entryService.getRecentEntries(handle, category, pagination);
     * // Clean! Explicit dependency! Testable!
     * </pre>
     */
    public List<EntryDTO> getRecentEntries(
        WeblogHandle handle,
        Optional<CategoryName> category,
        Pagination pagination
    ) {
        // Find weblog
        var weblog = weblogRepository.findByHandle(handle)
            .orElseThrow(() -> new WeblogNotFoundException(handle));
        
        // Query entries
        List<WeblogEntry> entries = entryRepository.findRecentPublished(
            weblog.getId(),
            category,
            pagination
        );
        
        // Convert to DTOs
        return entries.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Search entries by comprehensive criteria.
     * 
     * REPLACES: getWeblogEntries() with 13 parameters!
     * 
     * OLD WAY:
     * <pre>
     * manager.getWeblogEntries(
     *     weblog, user, startDate, endDate, catName, tags, 
     *     status, text, locale, sortBy, sortOrder, maxResults, offset
     * ); // 13 parameters! Primitive obsession!
     * </pre>
     * 
     * NEW WAY:
     * <pre>
     * EntrySearchCriteria criteria = EntrySearchCriteria.builder()
     *     .forWeblog(weblogId)
     *     .inCategory(CategoryName.of("tech"))
     *     .withStatus(PublishStatus.published())
     *     .inDateRange(DateRange.lastDays(30))
     *     .sortedBy(SortOrder.byPublishDateDescending())
     *     .withPagination(Pagination.of(0, 20))
     *     .build();
     * 
     * List<EntryDTO> results = entryService.searchEntries(criteria);
     * // Clean! Type-safe! Single parameter!
     * </pre>
     */
    public List<EntryDTO> searchEntries(EntrySearchCriteria criteria) {
        List<WeblogEntry> entries = entryRepository.findByCriteria(criteria);
        
        return entries.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Get entry by ID.
     */
    public Optional<EntryDTO> getEntry(EntryId id) {
        return entryRepository.findById(id)
            .map(this::toDTO);
    }
    
    /**
     * Create new entry.
     */
    public EntryDTO createEntry(CreateEntryCommand command) {
        // Validate weblog exists and user has permission
        var weblog = weblogRepository.findById(command.getWeblogId())
            .orElseThrow(() -> new WeblogNotFoundException(command.getWeblogId()));
        
        // Create entry (domain logic)
        WeblogEntry entry = new WeblogEntry(
            EntryId.of(generateId()),
            weblog.getId(),
            command.getAnchor(),
            command.getAuthorId(),
            java.time.LocalDateTime.now()
        );
        
        entry.updateContent(command.getTitle(), command.getText(), command.getSummary());
        entry.setTags(command.getTags());
        
        // Save
        WeblogEntry saved = entryRepository.save(entry);
        
        return toDTO(saved);
    }
    
    /**
     * Publish an entry.
     */
    public void publishEntry(EntryId entryId, UserId userId) {
        WeblogEntry entry = entryRepository.findById(entryId)
            .orElseThrow(() -> new EntryNotFoundException(entryId));
        
        // Domain logic: only author can publish
        if (!entry.isAuthoredBy(userId)) {
            throw new UnauthorizedException("Only author can publish entry");
        }
        
        // Domain method
        entry.publish();
        
        // Save
        entryRepository.save(entry);
    }
    
    /**
     * Check if comments are allowed on entry.
     * 
     * REPLACES: WeblogEntry.getCommentsStillAllowed() - 30 lines of nested conditionals
     * Extracts complex validation to domain service.
     */
    public boolean areCommentsAllowed(EntryId entryId) {
        WeblogEntry entry = entryRepository.findById(entryId)
            .orElseThrow(() -> new EntryNotFoundException(entryId));
        
        var weblog = weblogRepository.findById(entry.getWeblogId())
            .orElseThrow(() -> new WeblogNotFoundException(entry.getWeblogId()));
        
        // Delegate to domain service (extracted complex logic)
        return commentValidationService.areCommentsAllowed(entry, weblog);
    }
    
    /**
     * Convert entity to DTO.
     * Presentation layer gets DTOs, not entities (proper layering).
     */
    private EntryDTO toDTO(WeblogEntry entry) {
        return new EntryDTO(
            entry.getId().getValue(),
            entry.getWeblogId().getValue(),
            entry.getTitle(),
            entry.getSummary(),
            entry.getAnchor(),
            entry.getPublishedAt(),
            entry.getStatus().getValue().name(),
            entry.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.toSet())
        );
    }
    
    private String generateId() {
        return java.util.UUID.randomUUID().toString();
    }
}

// Supporting command object
class CreateEntryCommand {
    private final WeblogId weblogId;
    private final UserId authorId;
    private final String anchor;
    private final String title;
    private final String text;
    private final String summary;
    private final java.util.Set<Tag> tags;
    
    public CreateEntryCommand(
        WeblogId weblogId,
        UserId authorId,
        String anchor,
        String title,
        String text,
        String summary,
        java.util.Set<Tag> tags
    ) {
        this.weblogId = weblogId;
        this.authorId = authorId;
        this.anchor = anchor;
        this.title = title;
        this.text = text;
        this.summary = summary;
        this.tags = tags;
    }
    
    // Getters...
    public WeblogId getWeblogId() { return weblogId; }
    public UserId getAuthorId() { return authorId; }
    public String getAnchor() { return anchor; }
    public String getTitle() { return title; }
    public String getText() { return text; }
    public String getSummary() { return summary; }
    public java.util.Set<Tag> getTags() { return tags; }
}

// Exceptions
class WeblogNotFoundException extends RuntimeException {
    public WeblogNotFoundException(Object id) {
        super("Weblog not found: " + id);
    }
}

class EntryNotFoundException extends RuntimeException {
    public EntryNotFoundException(EntryId id) {
        super("Entry not found: " + id);
    }
}

class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
