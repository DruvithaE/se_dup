# Usage Examples - Refactored Apache Roller

This document demonstrates how to use the refactored services with practical examples.

---

## 1. Weblog Management Examples

### Create a New Weblog

```java
// Using the refactored WeblogService

@Inject
private WeblogService weblogService;

public void createNewBlog(User creator, String handle, String name) throws WebloggerException {
    Weblog weblog = new Weblog();
    weblog.setHandle(handle);
    weblog.setName(name);
    weblog.setCreatorUserName(creator.getUserName());
    weblog.setLocale(WeblogLocale.of("en_US").toString());
    weblog.setTimeZone(WeblogTimeZone.of("America/New_York").toString());
    weblog.setEmailAddress(creator.getEmailAddress());
    weblog.setEditorTheme("basic");
    
    // Single call - service handles all initialization
    weblogService.createWeblog(weblog);
    // Weblog is now created with default categories, bookmarks,
    // permissions, and media directories
}
```

### Query Weblogs with Criteria

```java
// Before: long parameter list
List<Weblog> oldWay = manager.getWeblogs(true, true, startDate, endDate, 0, 10);

// After: fluent criteria builder
@Inject
private WeblogQueryService queryService;

public List<Weblog> findActiveWeblogs(Date since) throws WebloggerException {
    var criteria = WeblogSearchCriteria.builder()
        .enabled(true)
        .active(true)
        .dateRange(DateRange.from(since))
        .page(PageRequest.first(10))
        .build();
    
    return queryService.findWeblogs(criteria);
}
```

### Get Most Commented Weblogs

```java
@Inject
private WeblogQueryService queryService;

public List<StatCount> getTopWeblogs(int days) throws WebloggerException {
    Date since = DateUtils.addDays(new Date(), -days);
    
    return queryService.getMostCommentedWeblogs(
        DateRange.from(since),
        PageRequest.first(10)
    );
}
```

---

## 2. Entry Management Examples

### Create and Publish an Entry

```java
@Inject
private WeblogEntryService entryService;

@Inject
private CategoryService categoryService;

public void createBlogPost(Weblog weblog, User author, String title, String content) 
        throws WebloggerException {
    
    WeblogEntry entry = new WeblogEntry();
    entry.setWebsite(weblog);
    entry.setCreatorUserName(author.getUserName());
    entry.setTitle(title);
    entry.setText(content);
    entry.setPubTime(new Timestamp(System.currentTimeMillis()));
    entry.setStatus(WeblogEntry.PubStatus.PUBLISHED);
    
    // Get or create category
    WeblogCategory category = categoryService.getCategoryByName(weblog, "General");
    entry.setCategory(category);
    
    // Service handles anchor generation, tag updates, scheduling, ping queue
    entryService.saveEntry(entry);
}
```

### Search for Entries

```java
@Inject
private WeblogEntryQueryService entryQueryService;

public List<WeblogEntry> findRecentPosts(Weblog weblog, int count) 
        throws WebloggerException {
    
    var criteria = EntrySearchCriteria.builder()
        .weblog(weblog)
        .publishedOnly()
        .page(PageRequest.first(count))
        .sortBy(EntrySearchCriteria.SortBy.PUBLICATION_TIME)
        .sortOrder(EntrySearchCriteria.SortOrder.DESCENDING)
        .build();
    
    return entryQueryService.findEntries(criteria);
}

public List<WeblogEntry> searchByTag(String tag, int page) throws WebloggerException {
    var criteria = EntrySearchCriteria.builder()
        .addTag(tag)
        .publishedOnly()
        .page(PageRequest.ofPage(page, 20))
        .build();
    
    return entryQueryService.findEntries(criteria);
}
```

### Advanced Entry Query

```java
public List<WeblogEntry> complexSearch(
        Weblog weblog,
        String categoryName,
        String searchText,
        Date startDate,
        Date endDate) throws WebloggerException {
    
    var criteria = EntrySearchCriteria.builder()
        .weblog(weblog)
        .categoryName(categoryName)
        .text(searchText)
        .startDate(startDate)
        .endDate(endDate)
        .status(WeblogEntry.PubStatus.PUBLISHED)
        .page(PageRequest.unlimited())
        .build();
    
    return entryQueryService.findEntries(criteria);
}
```

---

## 3. Comment Management Examples

### Manage Comments

```java
@Inject
private CommentService commentService;

public void approveComment(String commentId) throws WebloggerException {
    WeblogEntryComment comment = commentService.getCommentById(commentId);
    if (comment != null) {
        comment.setStatus(WeblogEntryComment.ApprovalStatus.APPROVED);
        commentService.saveComment(comment);
    }
}

public List<WeblogEntryComment> getPendingComments(Weblog weblog) 
        throws WebloggerException {
    
    var criteria = new CommentSearchCriteria();
    criteria.setWeblog(weblog);
    criteria.setStatus(WeblogEntryComment.ApprovalStatus.PENDING);
    criteria.setReverseChrono(true);
    
    return commentService.findComments(criteria);
}
```

---

## 4. User Management Examples

### Create User

```java
@Inject
private UserService userService;

@Inject
private RoleService roleService;

public void registerUser(String username, String email, String password) 
        throws WebloggerException {
    
    User user = new User();
    user.setUserName(username);
    user.setEmailAddress(email);
    user.setScreenName(username);
    user.setFullName(username);
    user.resetPassword(password); // Uses password encoder
    user.setLocale(WeblogLocale.defaultLocale().toString());
    user.setTimeZone(WeblogTimeZone.defaultTimeZone().toString());
    user.setDateCreated(new Date());
    user.setEnabled(true);
    
    // Service automatically assigns appropriate roles
    userService.createUser(user);
}
```

### Query Users

```java
@Inject
private UserQueryService userQueryService;

public List<User> findNewUsers(int days) throws WebloggerException {
    Date since = DateUtils.addDays(new Date(), -days);
    
    var criteria = UserSearchCriteria.builder()
        .enabled(true)
        .dateRange(DateRange.from(since))
        .page(PageRequest.unlimited())
        .build();
    
    return userQueryService.findUsers(criteria);
}

public List<User> searchUsers(String query) throws WebloggerException {
    return userQueryService.getUsersStartingWith(
        query,
        true, // enabled only
        PageRequest.first(10)
    );
}
```

---

## 5. Permission Management Examples

### Grant and Manage Permissions

```java
@Inject
private PermissionService permissionService;

public void addEditor(Weblog weblog, User user) throws WebloggerException {
    List<String> actions = List.of(WeblogPermission.POST, WeblogPermission.EDIT_DRAFT);
    permissionService.grantPermission(weblog, user, actions);
}

public void promoteToAdmin(Weblog weblog, User user) throws WebloggerException {
    // Get current permission
    WeblogPermission current = permissionService.getPermission(weblog, user);
    
    if (current != null) {
        // Revoke current actions
        permissionService.revokePermission(weblog, user, current.getActionsAsList());
    }
    
    // Grant admin
    permissionService.grantPermission(weblog, user, List.of(WeblogPermission.ADMIN));
}

public void sendInvitation(Weblog weblog, User user) throws WebloggerException {
    List<String> actions = List.of(WeblogPermission.EDIT_DRAFT);
    
    // Grant as pending - requires user confirmation
    permissionService.grantPendingPermission(weblog, user, actions);
    
    // Send email notification (not shown)
}

public void acceptInvitation(Weblog weblog, User user) throws WebloggerException {
    permissionService.confirmPermission(weblog, user);
}
```

### Check Permissions

```java
public boolean canUserEdit(Weblog weblog, User user) throws WebloggerException {
    WeblogPermission permission = new WeblogPermission(
        weblog,
        List.of(WeblogPermission.POST)
    );
    
    return permissionService.hasPermission(permission, user);
}
```

---

## 6. Search Examples

### Perform Search

```java
@Inject
private SearchService searchService;

public SearchResultList searchBlog(String query, String weblogHandle, int page) 
        throws WebloggerException {
    
    var criteria = SearchCriteria.builder(query)
        .weblogHandle(weblogHandle)
        .page(page)
        .resultsPerPage(20)
        .build();
    
    return searchService.search(criteria, urlStrategy);
}

public SearchResultList siteWideSearch(String query) throws WebloggerException {
    var criteria = SearchCriteria.builder(query)
        .siteWide()
        .category("technology")
        .resultsPerPage(50)
        .build();
    
    return searchService.search(criteria, urlStrategy);
}
```

### Manage Search Index

```java
@Inject
private IndexService indexService;

public void indexNewEntry(WeblogEntry entry) throws WebloggerException {
    // Asynchronously add to search index
    indexService.addEntry(entry);
}

public void updateEntryIndex(WeblogEntry entry) throws WebloggerException {
    // Asynchronously re-index
    indexService.reindexEntry(entry);
}

public void rebuildWeblogIndex(Weblog weblog) throws WebloggerException {
    // Rebuild entire index for weblog (background operation)
    indexService.rebuildIndex(weblog);
}
```

---

## 7. Tag Management Examples

```java
@Inject
private TagService tagService;

public List<TagStat> getPopularTags(Weblog weblog, int count) 
        throws WebloggerException {
    
    return tagService.getPopularTags(
        weblog,
        null, // no date filter
        PageRequest.first(count)
    );
}

public List<TagStat> getAllTagsAlphabetically() throws WebloggerException {
    return tagService.getTags(
        null, // all weblogs
        "name", // sort by name
        null, // no prefix filter
        PageRequest.unlimited()
    );
}

public List<TagStat> getTagsStartingWith(String prefix) throws WebloggerException {
    return tagService.getTags(
        null,
        "name",
        prefix,
        PageRequest.first(100)
    );
}
```

---

## 8. Category Management Examples

```java
@Inject
private CategoryService categoryService;

public void createCategory(Weblog weblog, String name) throws WebloggerException {
    WeblogCategory category = new WeblogCategory(weblog, name, null, null);
    categoryService.saveCategory(category);
}

public void mergeCategories(WeblogCategory source, WeblogCategory destination) 
        throws WebloggerException {
    
    // Move all entries from source to destination
    categoryService.moveEntries(source, destination);
    
    // Delete the source category
    categoryService.deleteCategory(source);
}

public List<WeblogCategory> getAllCategories(Weblog weblog) 
        throws WebloggerException {
    return categoryService.getCategories(weblog);
}
```

---

## Benefits of Refactored API

1. **Type Safety:** Value objects prevent invalid data at compile time
2. **Readability:** Fluent builders make code self-documenting
3. **Flexibility:** Criteria objects easy to extend without breaking API
4. **Testability:** Clear dependencies, easy to mock
5. **Discoverability:** IDE autocomplete shows relevant methods only
6. **Error Prevention:** Required parameters in builders, optional with sane defaults
7. **Consistency:** Same patterns across all subsystems

---

## Migration from Old API

The refactored services can coexist with old managers during migration:

```java
// Old way (still works)
List<Weblog> blogs = weblogManager.getWeblogs(true, true, null, null, 0, 10);

// New way (preferred)
var criteria = WeblogSearchCriteria.builder()
    .enabled(true)
    .active(true)
    .page(PageRequest.first(10))
    .build();
List<Weblog> blogs = weblogQueryService.findWeblogs(criteria);
```

Gradually migrate code to use new services while old managers delegate to them internally.
