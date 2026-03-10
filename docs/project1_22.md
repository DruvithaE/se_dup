---
title: Project1_22

---

# Task 1

## 1. Weblog and Content Subsystem

Here are the key classes, interfaces responsible for this subsystem which manages blogs, entries, comments, rendering, content fetching, caching, and request handling:

Blog & Content Management - 
* Weblog
* WeblogCategory
* WeblogEntry
* WeblogEntryTag
* WeblogEntryAttribute
* WeblogBookmarkFolder
* WeblogBookmark
* MediaFileDirectory
* MediaFile
* TagStat
* WeblogTheme
* WeblogTemplate
* ThemeTemplate (interface)

Comments & Moderation - 
* WeblogEntryComment
* WeblogEntryCommentForm
* ApprovalStatus (enum)
* AkismetCommentValidator
* CommentServlet
* CommentAuthenticator
* CommentValidationManager
* GenericThrottle

Rendering, Requests & Caching - 
* PageServlet
* PreviewServlet
* SearchServlet
* WeblogRequest
* WeblogPageRequest
* ParsedRequest
* WeblogPageCache
* SiteWideCache
* WeblogCacheWarmupJob

## Functionalities explained
Below are the functionalities explained briefly for all the classes, interfaces, enums as used in the UML class diagram.

## Core Blog and Website Management

### Weblog
- Represents a single blog or website.
- Acts as the central aggregate root for entries, categories, bookmarks, media directories, and themes.
- Stores configuration data such as locale, timezone, comment policies, visibility, analytics code, and UI preferences.
- Provides helper methods to retrieve recent entries, comments, popular tags, and hit statistics.
- Interacts with rendering, caching, and request-processing components.

### WeblogCategory
- Represents a category used to organize weblog entries.
- Belongs to exactly one `Weblog`.
- Used during content fetching and page rendering to filter entries.
- Supports position management and usage checks.

### WeblogBookmarkFolder
- Groups related bookmarks within a weblog.
- Belongs to a single `Weblog`.
- Provides methods to add, retrieve, and check bookmarks.
- Used primarily for navigation and sidebar rendering.

### WeblogBookmark
- Represents a single bookmark or external link.
- Belongs to a `WeblogBookmarkFolder`.
- Stores metadata such as URL, description, priority, and feed URL.
- Priority is used for ordering bookmarks during display.

### MediaFileDirectory
- Represents a directory of uploaded media files for a weblog.
- Belongs to a single `Weblog`.
- Used to organize and manage media assets.
- Supports lookup operations for media files.

### MediaFile
- Represents an individual uploaded media item.
- Used by the rendering engine when embedding images or other media.

---

## Weblog Entries and Metadata

### WeblogEntry
- Represents a single blog post.
- Stores content, publication metadata, locale information, and visibility settings.
- Belongs to exactly one `Weblog` and optionally one `WeblogCategory`.
- Supports tagging through `WeblogEntryTag` and extensible metadata via `WeblogEntryAttribute`.
- Acts as the parent entity for comments.
- Plays a central role in rendering, caching, and request resolution.

### WeblogEntryAttribute
- Represents a custom name–value pair attached to a weblog entry.
- Allows extension of entry metadata without modifying the core model.
- Used by plugins and advanced rendering features.

### WeblogEntryTag
- Represents a tag assigned to a weblog entry.
- Stores tag name, creator username, and timestamp.
- Used for tag-based navigation, filtering, and tag cloud generation.

### TagStat
- Represents aggregated statistics for a tag.
- Stores usage count and intensity.
- Used to generate tag clouds and popularity-based displays.

---

## Comments and Moderation

### WeblogEntryComment
- Represents a comment posted on a weblog entry.
- Stores author details, content, timestamps, moderation status, and request metadata.
- Belongs to exactly one `WeblogEntry`.
- Participates in cache invalidation and moderation workflows.

### WeblogEntryCommentForm
- Represents user-submitted comment form data.
- Acts as a data transfer object between the UI layer and backend logic.
- Used to validate and construct `WeblogEntryComment` instances.

### AkismetCommentValidator
- Validates comments for spam using external spam detection services.
- Operates on `WeblogEntryComment` objects.
- Integrated into the comment submission workflow.

### ApprovalStatus (Enum)
- Defines the moderation state of a comment.
- Used to control visibility and spam handling.

---

## Rendering Engine and Themes

### ThemeTemplate (Interface)
- Defines the contract for all renderable templates.
- Exposes a render method that accepts a model and returns rendered output.
- Implemented by `WeblogTemplate`.

### WeblogTemplate
- Concrete implementation of `ThemeTemplate`.
- Represents a single template used to render pages, entries, or feeds.
- Stores template content, output content type, visibility flags, and metadata.
- Used extensively by the rendering engine and caching system.

### Theme
- Base abstraction for a theme.
- Represents a collection of templates and theme-level metadata.

### WeblogTheme
- Concrete theme implementation associated with a weblog.
- Aggregates multiple `ThemeTemplate` instances.
- Defines the visual appearance of a weblog.
- Each `Weblog` is associated with exactly one `WeblogTheme`.

---

## Request Parsing and Content Fetching

### ParsedRequest
- Base class for parsing incoming HTTP requests.
- Extracts general request-level information.
- Designed to be extended by more specialized request types.

### WeblogRequest
- Extends `ParsedRequest` to include weblog-specific request data.
- Resolves weblog handle, locale, and path information.
- Optionally associates the request with a resolved `Weblog`.

### WeblogPageRequest
- Extends `WeblogRequest` to represent page-level requests.
- Stores parsed URL elements such as entry anchors, category names, tags, and page numbers.
- Holds resolved heavyweight domain objects such as `WeblogEntry`, `WeblogCategory`, and `ThemeTemplate`.
- Serves as the primary input to the rendering engine and cache key generation.

---

## Servlets and Web Layer

### PageServlet
- Core servlet responsible for rendering weblog pages.
- Handles HTTP GET and POST requests.
- Coordinates request parsing, caching, theme rendering, and response generation.
- Uses both weblog-level and site-wide caches.

### CommentServlet
- Handles posting and validation of weblog comments.
- Coordinates authentication, throttling, and comment validation.
- Converts HTTP requests into comment domain objects.

### PreviewServlet
- Allows authors to preview weblog pages before publishing.
- Uses the same rendering pipeline while bypassing public visibility constraints.

### SearchServlet
- Handles search requests across weblog content.
- Processes queries and returns matching entries.

---

## Caching and Performance

### WeblogPageCache
- Manages cached rendered pages for individual weblogs.
- Generates cache keys based on `WeblogPageRequest`.
- Reduces rendering overhead and improves response times.

### SiteWideCache
- Manages cached content shared across weblogs, such as feeds.
- Supports fine-grained cache invalidation when content changes.
- Extends cache handling infrastructure for consistent behavior.

### WeblogCacheWarmupJob
- Background job that pre-renders pages and feeds.
- Warms up both weblog-level and site-wide caches.
- Improves performance after startup or cache resets.

---

## Publication State

### PubStatus (Enum)
- Defines the publication state of a weblog entry.
- Used to control visibility, scheduling, and rendering behavior.


## Observations and Comments

### Strengths
- **Clear separation**: The design clearly separates blogs, entries, comments, rendering, and caching subsystems. Each class has a well-defined responsibility.
- **Extensible architecture**: Use of interfaces like `ThemeTemplate` and abstract request parsing (`ParsedRequest`) allows for future extensions without modifying existing classes.
- **Strong data modeling**: `WeblogEntry`, `WeblogCategory`, and related classes capture all necessary attributes for a blogging platform, including tags, comments, and media attachments.
- **Performance optimization**: `WeblogPageCache` and `SiteWideCache` show that content caching is integrated into the design.
- **Comment moderation and validation**: Comment-related classes (`AkismetCommentValidator`, `CommentServlet`, `ApprovalStatus`) demonstrate support for comment moderation and anti-spam measures.

### Weaknesses
- **Tight coupling in some areas**: `WeblogEntry` has direct links to `Weblog`, `WeblogCategory`, `WeblogEntryTag`, and `WeblogEntryAttribute`. While functional, this could complicate testing or reuse in isolation.
- **Some redundancy**: Some attributes (like multiple locale fields in `WeblogRequest` and `Weblog`) may be redundant.
- **Servlets tied directly to classes**: `CommentServlet`, `PreviewServlet`, and `SearchServlet` depend on concrete models (`WeblogEntry`, `WeblogPageRequest`) which may make swapping implementations harder.

## Assumptions
- Only key associations were modeled; optional or derived relationships (e.g., historical analytics, external plugins) were omitted for clarity.
- Classes like `HttpServletRequest`, `HttpServletResponse`, `Cache`, `ExpiringCacheEntry`, and `User` were assumed to be external frameworks or utility classes and not detailed in UML.
- Where multiplicities were ambiguous (like `WeblogRequest` to `Weblog`), `0..1` or `1` was chosen for simplicity.
- Supporting classes like `GenericThrottle`, `CommentAuthenticator`, `CommentValidationManager`, or `MediaFile` internal methods were abstracted, focusing only on their existence in the subsystem.


## 2. User and Role Management Subsystem

This subsystem handles **user registration**, **role assignment**, and **permission enforcement** (Owner/Editor/Drafter behavior), along with **administrative controls** for managing users and access.

Here are the key classes and interfaces responsible for this subsystem:

### User Accounts & Role Storage –

- User  
- UserRole  
- Weblog *(permission-relevant parts: creator + permission check helpers)*

### Permissions & Authorization –

- RollerPermission *(abstract)*  
- ObjectPermission *(abstract)*  
- WeblogPermission  
- GlobalPermission  

### Service Layer (Business Logic) –

- UserManager *(interface)*  
- JPAUserManagerImpl  
- JPAPersistenceStrategy *(used by JPAUserManagerImpl for persistence support)*  

### Admin UI / Registration & Editing –

- CreateUserBean  
- UserAdmin  
- UserEdit  
- UIAction *(base UI action for admin pages)*  

### Configuration / Business Access (Support) –

- AuthMethod (enum)  
- WebloggerFactory  
- Weblogger (interface)  
- WebloggerProvider (interface)  
- WebloggerConfig  
- WebloggerStartup  
- Reflection  

---

## Functionalities explained

Below are the functionalities explained briefly for all the classes, interfaces, and enums as used in the UML class diagram.

---

## User Accounts and Role Storage

### User

- Represents a registered user account in Apache Roller.
- Stores authentication and profile information (username, password, screen name, email, locale, timezone).
- Maintains account state using `enabled` and `activationCode`.
- Supports password reset (`resetPassword`).
- Provides helper checks for global permissions using `hasGlobalPermission(...)` and `hasGlobalPermissions(...)`.

### UserRole

- Represents a role assigned to a user.
- Stores role as a **String** (`roleName`) against a specific username.
- Used for role checks and role assignment/revocation in the service layer.

### Weblog (permission-related usage)

- Represents the weblog/blog object that permissions apply to.
- Maintains weblog creator identity (`creatorUserName`).
- Provides permission helper methods:
  - `hasUserPermission(User, action)`
  - `hasUserPermissions(User, actions)`
- Used as the target object for weblog-level permission granting and checks.

---

## Permission System (Owner / Editor / Drafter)

### RollerPermission (Abstract)

- Base permission class extending the Java permission model.
- Stores actions internally and provides utility methods for action handling:
  - converting actions to list form
  - checking if an action exists
  - adding/removing actions
- Defines abstract methods `setActions` and `getActions`.

### ObjectPermission (Abstract)

- Extends `RollerPermission` for object-scoped permissions.
- Stores object-level permission data such as:
  - `userName`, `objectType`, `objectId`, `actions`
  - `pending` status and timestamps
- Used as the parent class for weblog-level permissions.

### WeblogPermission

- Concrete permission class for weblog-level access control.
- Encodes weblog roles using its action constants:
  - `ADMIN` → Owner-like permissions
  - `POST` → Editor-like permissions
  - `EDIT_DRAFT` → Drafter-like permissions
- Supports permission implication using `implies(...)`.
- Connects a **User** to a **Weblog** with a set of allowed actions.

### GlobalPermission

- Represents application-wide permissions:
  - `LOGIN`, `WEBLOG`, `ADMIN`
- Used to control admin-level access (e.g., restricting user management pages to admins).
- Implements `implies(...)` to evaluate permission checks.

---

## Service Layer (User and Permission Management)

### UserManager (Interface)

- Defines the full contract for managing:
  - user CRUD (add/save/remove + queries)
  - weblog permission grant/revoke + retrieval
  - global permission checks (`checkPermission`)
  - role operations (grant/revoke/hasRole/getRoles)
- Serves as the primary API used by admin UI actions.

### JPAUserManagerImpl

- JPA-backed implementation of `UserManager`.
- Performs persistence and queries for users and roles.
- Manages weblog-level permissions (including pending permissions).
- Enforces both global and weblog-level permission checks.

### JPAPersistenceStrategy (supporting persistence handler)

- Provides lower-level persistence support for JPA operations.
- Used by `JPAUserManagerImpl` as its persistence strategy component.

---

## Admin UI (Registration and Administrative Controls)

### CreateUserBean

- A UI data holder used during user create/edit operations.
- Stores input fields like username, password, email, enabled flag, etc.
- Copies data between UI layer and domain object:
  - `copyTo(User)`
  - `copyFrom(User)`

### UserAdmin

- Entry action for user administration.
- Requires admin-level access (`GlobalPermission.ADMIN`).
- Displays/edit routes for user administration screens.
- Uses `AuthMethod` to adapt UI behavior depending on configured authentication.

### UserEdit

- Core admin action responsible for creating and editing users.
- Prepares user details (`myPrepare()`), validates input, and saves user changes.
- Uses `UserManager` to persist users and manage roles.
- Retrieves a user’s weblog permissions for display using `getPermissions()`.

### AuthMethod (Enum)

- Represents supported authentication methods:
  - `ROLLERDB`, `LDAP`, `OPENID`, `DB_OPENID`, `CMA`
- Used in admin UI to interpret the configured auth mechanism.

---

## Business Access / Bootstrapping Support

### WebloggerFactory

- Static factory used to bootstrap and access the business tier.
- Provides access to the central `Weblogger` instance through `getWeblogger()`.
- Initializes provider using configuration and reflection-based instantiation.

### Weblogger / WebloggerProvider

- `WebloggerProvider` creates and provides a `Weblogger`.
- `Weblogger` exposes managers such as `UserManager`.
- Used by UI actions to obtain the service layer objects.

---

## Observations and Comments

### Strengths

- **Clear layering**: UI actions use `UserManager` for operations; permission logic is centralized in permission classes.
- **Flexible weblog roles**: Owner/Editor/Drafter behavior is represented by combinations of actions in `WeblogPermission`.
- **Reusable permission framework**: The `RollerPermission → ObjectPermission` structure allows consistent permission modeling.
- **Central service contract**: `UserManager` collects all user/role/permission operations in one place.

### Weaknesses

- **String-based roles**: `UserRole.role` being a String can allow inconsistencies if not strictly controlled.
- **Large service interface**: `UserManager` includes many responsibilities and methods, which can increase maintenance complexity.
- **Multiple permission paths**: Correct access control requires both global and weblog permission logic to be used consistently.

---

## Assumptions

- Owner/Editor/Drafter are represented using `WeblogPermission` actions (`ADMIN`, `POST`, `EDIT_DRAFT`) rather than a dedicated role enum.
- External framework and utility classes (Java security permission base types, JPA internals, servlet container classes) were not detailed.
- Only key relationships were modeled; optional or derived relationships were omitted for clarity.
- Persistence infrastructure details were abstracted; only `JPAPersistenceStrategy` was included because it is directly referenced by `JPAUserManagerImpl`.


## Search & Indexing Subsystem

## Overview

This subsystem is centered around **Lucene-based search functionality** that allows users to efficiently index and search blog content. The design follows a **Command Pattern** for indexing operations and separates **core indexing logic**, **command execution**, and **domain entities**, making it modular, extendable, and maintainable.

## Functionality

The subsystem supports the following key operations:

1. **Indexing Weblog Entries**: Add, re-index, and remove blog entries from the search index.
2. **Indexing Weblogs**: Rebuild or remove the entire index for a specific blog.
3. **Searching**: Query blog entries by terms, categories, locale, and weblog handle.
4. **Command Execution**: Index operations are encapsulated as commands, enabling deferred or immediate execution.
5. **Search Results Management**: Returns search results wrapped in structured objects for easier consumption.

### Core Interface & Implementation

- **`IndexManager`**  
  Defines the public API for indexing and search operations.  
  **Key Methods:**  
  - `addEntryIndexOperation(entry: WeblogEntry)` – Adds a new entry to the index.  
  - `rebuildWeblogIndex(weblog: Weblog)` – Rebuilds the index for a specific weblog.  
  - `search(term, weblogHandle, category, locale)` – Returns a `SearchResultList`.

- **`LuceneIndexManager`**  
  Concrete implementation of `IndexManager` using Lucene.  
  **Responsibilities:**  
  - Maintains an `IndexReader` and manages concurrency via `ReadWriteLock`.  
  - Converts Lucene hits into `SearchResultList`.  
  - Schedules and executes `IndexOperation` commands.

### Command Pattern

- **`IndexOperation`** (abstract)  
  Base class for all index-related commands. Handles lifecycle: `beginWriting()`, `doRun()`, `endWriting()`.  

- **`WriteToIndexOperation`** (abstract)  
  Base class for write operations like add, remove, or rebuild index.  

- **`ReadFromIndexOperation`** (abstract)  
  Base class for read operations like search queries.

#### Concrete Write Commands

- **`AddEntryOperation`** – Adds a single `WeblogEntry` to the index.  
- **`ReIndexEntryOperation`** – Updates an existing entry in the index.  
- **`RemoveEntryOperation`** – Removes a single entry.  
- **`RemoveWebsiteIndexOperation`** – Removes an entire weblog from the index.  
- **`RebuildWebsiteIndexOperation`** – Rebuilds the index for a weblog and includes all entries.

#### Concrete Read Command

- **`SearchOperation`** – Executes a search and produces a `SearchResultList`. Handles query parsing, search execution, and error handling.

### Domain Entities

- **`WeblogEntry`**  
  Represents a blog post. Stores content, metadata, locale, publication status, and category. Associated with a `Weblog`.  

- **`Weblog`**  
  Represents a blog. Stores ID, handle, visibility, and active status.  

- **`SearchResultList`**  
  Contains search results along with pagination (`limit` and `offset`) and categories.  

- **`WeblogEntryWrapper`**  
  Wraps a `WeblogEntry` for additional result handling, e.g., highlighting or scoring.

## Observations & Comments

### Strengths

1. **Modular Design**: Clear separation between command execution, core indexing, and domain entities.  
2. **Extensibility**: Adding new commands or search strategies is straightforward.  
3. **Lucene Integration**: Efficient and scalable search leveraging a proven search engine.  
4. **Command Pattern**: Supports deferred execution, batching, and reusability of index operations.

### Weaknesses / Potential Improvements

1. **Complexity**: Many classes for simple operations may increase maintenance overhead.  
2. **Tight Coupling**: `IndexOperation` directly references `LuceneIndexManager`, making testing harder.  
3. **Error Handling**: Current design does not explicitly show robust exception management.  
4. **Metadata Handling**: Limited support for tags, scoring, or advanced filters beyond category/locale.

## Assumptions

1. Each `WeblogEntry` belongs to exactly one `Weblog`.  
2. All commands execute synchronously unless scheduled via `scheduleIndexOperation()`.  
3. Search operations always return `SearchResultList`; partial or failed searches produce empty results.  
4. Simplified relationships: `WeblogEntryWrapper` wraps exactly one `WeblogEntry`.  
5. Lucene-specific classes (`IndexReader`, `IndexWriter`, `TopFieldDocs`) are assumed to exist and work as expected.


---
## LLM outputs for Subsystem 1
## 1. Subsystem Overview

The **Weblog and Content Subsystem** is responsible for: - Managing
weblogs (blogs) owned by users - Creating and managing weblog entries
(posts) - Managing comments on entries - Fetching weblog content for
display - Rendering weblog content using templates

This subsystem sits between: - **Persistence layer** (database via
managers/DAOs) - **Presentation layer** (Velocity-based rendering)

------------------------------------------------------------------------

## 2. Identified Relevant Classes & Interfaces

### Core Domain Objects

-   `Weblog`
-   `WeblogEntry`
-   `WeblogEntryComment`

### Manager / Service Layer

-   `WeblogManager`
-   `WeblogEntryManager`
-   `CommentManager`

### Rendering & Content Fetching

-   `RenderingManager`
-   `Renderer`
-   `VelocityRenderer`
-   `PageModel`
-   `WeblogPageModel`

------------------------------------------------------------------------

## 3. Class-wise Functional Documentation

### Weblog

**Role:**\
Represents a single blog (weblog) owned by a user or group.

**Responsibilities:** - Stores weblog metadata (handle, name, theme,
locale, visibility) - Acts as the container for weblog entries

**Collaborations:** - Associated with multiple `WeblogEntry` objects -
Retrieved and managed by `WeblogManager`

------------------------------------------------------------------------

### WeblogEntry

**Role:**\
Represents an individual blog post.

**Responsibilities:** - Stores post content (title, text, summary) -
Maintains publication status and timestamps - Links to its parent
`Weblog`

**Collaborations:** - Has a composition relationship with
`WeblogEntryComment` - Managed by `WeblogEntryManager` - Rendered via
the rendering subsystem

------------------------------------------------------------------------

### WeblogEntryComment

**Role:**\
Represents a comment posted on a weblog entry.

**Responsibilities:** - Stores comment text, author details, and
timestamps - Tracks moderation and approval state

**Collaborations:** - Belongs to exactly one `WeblogEntry` - Managed by
`CommentManager`

------------------------------------------------------------------------

### WeblogManager (Interface)

**Role:**\
Service interface for weblog-level operations.

**Responsibilities:** - Create, update, delete weblogs - Retrieve
weblogs by handle or owner

**Collaborations:** - Returns `Weblog` domain objects - Used by
higher-level services and controllers

------------------------------------------------------------------------

### WeblogEntryManager (Interface)

**Role:**\
Service interface for weblog entry operations.

**Responsibilities:** - Create, update, delete weblog entries - Fetch
entries for rendering (recent posts, archives, feeds)

**Collaborations:** - Manages `WeblogEntry` - Supplies data to rendering
models

------------------------------------------------------------------------

### CommentManager (Interface)

**Role:**\
Service interface for comment management.

**Responsibilities:** - Add, approve, delete comments - Enforce comment
policies (moderation, comment window)

**Collaborations:** - Operates on `WeblogEntryComment` - Invoked during
entry display and comment submission

------------------------------------------------------------------------

### RenderingManager

**Role:**\
Central coordinator for rendering weblog content.

**Responsibilities:** - Selects appropriate renderer based on request -
Prepares rendering context and models

**Collaborations:** - Uses `Renderer` implementations - Supplies
`PageModel` instances

------------------------------------------------------------------------

### Renderer (Interface)

**Role:**\
Defines the contract for rendering content.

**Responsibilities:** - Render content using a model and output writer

**Collaborations:** - Implemented by `VelocityRenderer`

------------------------------------------------------------------------

### VelocityRenderer

**Role:**\
Concrete renderer using Apache Velocity templates.

**Responsibilities:** - Merge Velocity templates with page models -
Produce final HTML output

**Collaborations:** - Implements `Renderer` - Uses `PageModel`
subclasses

------------------------------------------------------------------------

### PageModel (Abstract Class)

**Role:**\
Base model for all rendered pages.

**Responsibilities:** - Holds common rendering data - Acts as the bridge
between content and templates

**Collaborations:** - Extended by weblog-specific models

------------------------------------------------------------------------

### WeblogPageModel

**Role:**\
Model for weblog-specific pages (home, entry, archive).

**Responsibilities:** - Provides weblog, entry, and comment data to
templates

**Collaborations:** - Uses `Weblog`, `WeblogEntry`, and
`WeblogEntryComment` - Passed to `VelocityRenderer`

------------------------------------------------------------------------


## 5. Notes & Assumptions

-   UI controllers and Struts actions are intentionally excluded.
-   Persistence details (DAO/JPA/Hibernate) are abstracted behind
    managers.
-   Rendering is modeled at the architectural level, not template level.
-   Only Velocity rendering is shown, as it is Roller's primary engine.

## Comparative Analysis (Manual vs LLM)

## Completeness

**Manual UML (Document 1): Comprehensive**
- 25+ classes covering the full subsystem
- Complete domain model (Weblog, WeblogEntry, WeblogCategory, WeblogBookmark, MediaFile, Tags, Attributes)
- Detailed caching infrastructure (WeblogPageCache, SiteWideCache)
- Full servlet layer (PageServlet, CommentServlet, PreviewServlet, SearchServlet)
- Request processing chain (ParsedRequest, WeblogRequest, WeblogPageRequest)
- Template/theme system (WeblogTemplate, WeblogTheme, ThemeTemplate)
- Support utilities (WeblogCacheWarmupJob, AkismetCommentValidator)
- Enums for status tracking (PubStatus, ApprovalStatus)

**LLM-Generated UML: Basic Overview**
- Only 13 classes/interfaces
- Core domain objects present but simplified
- Missing: categories, bookmarks, media files, tags, attributes, caching, servlets, request processing, validation
- Focuses on highest-level abstractions only

---

## Correctness

**Manual UML: Architecturally Accurate**
- Actual implementation structure from Apache Roller
- Correct cardinalities (1-to-many relationships properly marked)
- Real attribute types and method signatures
- Proper separation of concerns (servlets, managers, caches, domain objects)
- Accurate enum values (DRAFT, PUBLISHED, PENDING, SCHEDULED)

**LLM-Generated UML: Conceptually Sound but Architecturally Wrong**
- **Manager interfaces don't exist in this form** - uses generic CRUD patterns instead of actual Roller architecture
- **RenderingManager/Renderer abstraction is invented** - actual system uses direct template rendering through WeblogTemplate
- Oversimplified relationships (missing intermediate objects like WeblogPageRequest)
- Generic names suggest inference rather than code inspection
- `approved: Boolean` on comment is wrong - actual field is `status: ApprovalStatus`

**Critical flaw: LLM extrapolated common patterns rather than documenting actual system**

---

## Effort & Utility

**Manual UML:**
- **High effort** - requires deep codebase knowledge, ~40+ hours to produce
- **High utility** - enables understanding of actual system, supports refactoring/debugging, onboarding new developers
- Shows non-obvious complexity (caching strategies, request parsing, theme system)

**LLM-Generated UML:**
- **Low effort** - produced in minutes from general description
- **Low utility** - misleading for actual development work
- Creates false confidence - developers following this would write incorrect code
- Useful only as conceptual sketch for stakeholders unfamiliar with implementation

---
# Task 2A

# Design Smell #1: Multifaceted Abstraction in WeblogPageRequest

## Subsystem

Weblog and Content Subsystem



## Affected Component

- **Class Name:** WeblogPageRequest  
- **Package:** org.apache.roller.weblogger.ui.rendering.util  
- **Method Analyzed:** Constructor `WeblogPageRequest(HttpServletRequest request)`



## Tool Evidence (SonarQube)

SonarQube reports a **Critical Code Smell** in the constructor of the `WeblogPageRequest` class.

- **Cognitive Complexity:** 64  
- **Recommended Limit:** 15  

This means the constructor has many nested conditions and many execution paths. Because of this, the code is difficult to read, understand, and maintain. It is also more likely to contain bugs.

**SonarQube report showing high cognitive complexity**  
![image](https://hackmd.io/_uploads/H1qhtb08-l.png)



## From Code Smell to Design Smell

Even though SonarQube reports this as a code-level problem, the very high complexity shows a bigger design problem.

When one method becomes very large and complicated, it usually means that the class is doing too many things. This means the problem is not only about bad coding style, but also about poor class design.

So this code smell is mapped to a **design smell**.


## Design Smell: Multifaceted Abstraction

Multifaceted Abstraction happens when one class handles many different responsibilities instead of having one clear purpose.

The `WeblogPageRequest` class performs several tasks:

- Parsing HTTP request parameters (through inherited behavior)
- Decoding and interpreting URL information
- Identifying the weblog and category context
- Holding references to resolved weblog entries and categories
- Preparing data needed for page rendering

Putting all these responsibilities into one class makes the class too complex. This clearly shows the Multifaceted Abstraction design smell.


## UML-Based Explanation

From the UML diagram of the Weblog and Content subsystem, `WeblogPageRequest` plays an important role in request processing.

The UML shows that:

- `WeblogPageRequest` extends `WeblogRequest`, which extends `ParsedRequest`. This means it is involved in request parsing.
- `WeblogPageRequest` is connected to `WeblogEntry`, which represents the current blog content.
- `WeblogPageRequest` is connected to `WeblogCategory`, which represents the active category.
- `WeblogPageRequest` is connected to `ThemeTemplate`, which is used for rendering pages.

Because this class communicates with many important system components, it acts as a central coordination class. When such a class also has high internal complexity, it becomes risky. Any small change can affect many parts of the system.

**UML diagram showing the role of WeblogPageRequest**  
![image](https://hackmd.io/_uploads/HkH6FlJw-x.png)



## Impact on Software Quality

This design smell negatively affects the system:

- The code is harder to understand  
- Maintenance becomes more difficult  
- Bugs are easier to introduce  
- Unit testing is harder because of many execution paths  
- Adding new features becomes more complex  

Overall, this reduces system quality and flexibility.


## Suggested Refactoring

To improve the design, the following refactoring techniques can be used:

### Extract Method

Split the large constructor into smaller methods.  
For example:

- One method for URL parsing  
- One method for parameter handling  
- One method for context setup  


### Extract Class

Move different responsibilities into separate classes, such as:

- Request parsing class  
- URL processing class  
- Page context preparation class  

This will make each class simpler and easier to manage.


### Improve Separation of Concerns

Keep HTTP request handling separate from business logic and rendering logic. This makes the system cleaner and easier to maintain.


# Design Smell #2: Missing Abstraction



## Subsystem

Weblog and Content Subsystem



## Code Smell Evidence (SonarQube)

SonarQube reports a **Major Code Smell** in the `WeblogEntry` class.

- **Rule:** Methods should not have too many parameters  
- **Issue:** Constructor has 11 parameters  
- **Authorized Limit:** 7  

This issue is classified as a **Long Parameter List** code smell.

The constructor requires many primitive and object parameters such as identifiers, textual content, timestamps, category information, and user-related data. This makes the method signature long, hard to read, and easy to misuse.

**SonarQube issue showing constructor with 11 parameters**  
![image](https://hackmd.io/_uploads/B1nLA-AUWx.png)



## Design Smell Identification

This code smell indicates a **Missing Abstraction** design smell.

A long parameter list often means that several related data elements are passed separately instead of being grouped into meaningful objects. In this case, the constructor parameters represent related concepts such as:

- Weblog content information  
- Publication metadata  
- User and category context  

These related values should be modeled as domain abstractions instead of being handled as separate parameters.

This shows that important conceptual objects are missing from the design.



## Architectural Impact (UML-Based Justification)

According to the UML diagram of the Weblog and Content subsystem, `WeblogEntry` is a central domain entity.

The UML shows that `WeblogEntry` is associated with:

- Categories  
- Tags  
- Comments  
- Weblog  

Because `WeblogEntry` plays a core role in the system, its constructor interface should be clean and well-structured.

However, the large number of constructor parameters exposes internal data details and creates strong coupling between `WeblogEntry` and the code that creates it. Instead of delegating responsibility to supporting abstractions (such as content information or publication metadata objects), the class directly depends on many low-level values.

This indicates that the abstraction boundary of `WeblogEntry` is incomplete.
![image](https://hackmd.io/_uploads/rJbXslJPZl.png)




## Impact on Software Quality

The Missing Abstraction design smell causes several problems:

- Constructor becomes difficult to understand  
- Changes to data structure affect many calling locations  
- Risk of passing parameters in the wrong order increases  
- Code becomes harder to reuse and extend  
- Maintenance effort increases  

Overall, system reliability and readability are reduced.



## Suggested Refactoring 

To fix this design smell, the following refactoring techniques are recommended:

### Introduce Parameter Object

Group related parameters into meaningful domain objects such as:

- Content information object  
- Publication metadata object  



### Extract Class

Create new classes to represent missing domain concepts instead of passing raw values.



### Preserve Whole Object

Pass complete objects instead of individual fields when possible. This reduces coupling and improves clarity.




# Design Smell #3: Broken Modularization in LuceneIndexManager



## Subsystem

Search and Indexing Subsystem



## Affected Component

- **Class Name:** LuceneIndexManager  
- **Package:** org.apache.roller.weblogger.business.search.lucene  



## Tool Evidence (SonarQube Code Smell)

SonarQube reports multiple code smell issues in the `LuceneIndexManager` class, including high cognitive complexity, complex method logic, and poor exception handling patterns.

These warnings show that the class contains large blocks of logic and many execution paths. High complexity at both class and method levels suggests that this component is doing too much work for a single module and lacks proper separation of responsibilities.

**SonarQube report showing complexity warnings for LuceneIndexManager**  
![image](https://hackmd.io/_uploads/BkbKzyyDbe.png)



## Mapping Code Smell to Design Smell

Although SonarQube reports these issues as code-level smells, they indicate a deeper design problem.

When one class contains logic related to multiple technical concerns such as index management, operation scheduling, domain coordination, and search processing, it shows poor modular separation. Responsibilities that should be handled by separate components are combined into one large class.

This situation points to a design-level problem.



## Design Smell Identified: Broken Modularization

Broken Modularization happens when related responsibilities that should be separated into different modules are grouped into one component. This results in low cohesion and tight coupling.

According to the UML model, the `LuceneIndexManager` class performs many unrelated responsibilities:

- Managing Lucene index readers and analyzers  
- Managing index storage configuration and access synchronization  
- Scheduling and coordinating execution of indexing operations  
- Coordinating weblog index rebuild and removal operations  
- Executing search requests and converting search results  

Combining infrastructure management, command coordination, domain interaction, and search processing into one class violates modular design principles and creates a poorly structured module.



## UML-Based Architectural Justification

From the Search and Indexing subsystem UML diagram:

- `LuceneIndexManager` implements the `IndexManager` interface  
- It manages multiple `IndexOperation` command objects  
- It directly interacts with domain entities such as `WeblogEntry` and `Weblog`  
- It coordinates both indexing and searching responsibilities  

These UML relationships show that `LuceneIndexManager` acts as a central controller that connects indexing infrastructure, command execution logic, and domain data.

Because many independent responsibilities are handled by one class, the module becomes tightly coupled and difficult to maintain. This confirms the presence of the Broken Modularization design smell.

**UML diagram showing LuceneIndexManager dependencies**  
![image](https://hackmd.io/_uploads/S1yA2g1DZx.png)




## Impact on Software Quality

Broken Modularization negatively affects software quality in several ways:

- Low cohesion inside the indexing subsystem  
- Strong coupling between infrastructure and domain logic  
- Higher maintenance effort  
- Increased risk of regression bugs  
- Reduced testability due to tightly connected logic  

These issues make the system harder to evolve and maintain.



## Suggested Refactoring 

To improve modular design, the following refactoring strategies are recommended:

### Extract Class

Separate responsibilities into dedicated components such as:

- Index storage management service  
- Index operation scheduling service  
- Search execution service  



### Introduce Layered Services

Create clear service layers such as:

- IndexStorageService  
- IndexScheduler  
- SearchService  

This improves separation of concerns and reduces coupling.



### Reduce Responsibility Overload

Ensure that each class has a focused responsibility and does not act as a central controller for unrelated tasks.




# Design Smell #4: Leaky Encapsulation in LuceneIndexManager



## Subsystem

Search and Indexing Subsystem



## Affected Component

- **Class Name:** LuceneIndexManager  
- **Package:** org.apache.roller.weblogger.business.search.lucene  



## Tool Evidence (SonarQube Code Smell)

SonarQube reports multiple code smell issues in the `LuceneIndexManager` class, including:

- Generic exception handling  
- Improper thread interruption handling  

These warnings indicate that low-level processing logic and error-handling behavior appear directly inside public methods of the class.

Such findings suggest that internal implementation details are not properly hidden and that abstraction boundaries are being violated.

**SonarQube issue report highlighting exception and interruption handling problems**  
![image](https://hackmd.io/_uploads/Hy2YMkyvZg.png)


## Mapping Code Smell to Design Smell

The SonarQube findings show that `LuceneIndexManager` manages low-level indexing and threading behavior directly inside its public interface.

Because of this, higher-level components that use this class can become aware of internal implementation details. This creates dependency on infrastructure behavior instead of clean abstractions.

When internal logic is visible through public APIs, encapsulation is weakened and abstraction boundaries are broken.



## Design Smell Identified: Leaky Encapsulation

Leaky Encapsulation happens when a class exposes internal implementation details instead of hiding them behind clear interfaces.

According to the UML diagram, `LuceneIndexManager` exposes Lucene-specific objects and internal indexing behavior through public methods such as:

- Returning internal `IndexReader` objects  
- Returning Lucene `Analyzer` objects  
- Allowing low-level Lucene and thread-related exceptions to escape public methods  

This forces other parts of the system to depend on Lucene library details. As a result, the indexing implementation is no longer isolated behind a clean abstraction.



## UML-Based Architectural Justification

From the Search and Indexing subsystem UML diagram:

- `LuceneIndexManager` implements the `IndexManager` interface  
- It manages multiple `IndexOperation` command objects  
- It directly interacts with Lucene infrastructure components such as `IndexReader` and `Analyzer`  

These relationships show that `LuceneIndexManager` acts as the main access point to the Lucene indexing system.

Because Lucene-specific types and internal mechanisms are exposed through public methods, encapsulation is not properly enforced. This confirms the presence of the Leaky Encapsulation design smell.

**UML diagram showing LuceneIndexManager exposing Lucene internals**  
![image](https://hackmd.io/_uploads/rJMPyZyvWl.png)



## Impact on Software Quality

Leaky Encapsulation negatively affects software quality in several ways:

- Increased coupling between application logic and Lucene internals  
- Difficulty replacing or upgrading the indexing implementation  
- Higher maintenance effort  
- Greater risk of unintended side effects when modifying internal logic  

These problems reduce flexibility and make the system harder to evolve.



## Suggested Refactoring 

To improve encapsulation and abstraction boundaries, the following refactoring strategies are recommended:

### Hide Implementation Details

Avoid exposing Lucene-specific objects such as `IndexReader` and `Analyzer` through public APIs.



### Introduce Abstraction Layers

Return application-level interfaces or wrapper objects instead of Lucene library types.



### Encapsulate Exception Handling

Convert low-level Lucene and threading exceptions into domain-specific exceptions.

### Isolate Infrastructure Logic

Move Lucene handling code into internal service components that are not directly accessed by higher-level modules.



# Design Smell #5: Deficient Encapsulation in ObjectPermission



## Subsystem

User and Role Management Subsystem



## Affected Component

- **Class Name:** ObjectPermission  
- **Package:** org.apache.roller.weblogger.pojos  



## Tool Evidence (SonarQube Code Smell)

SonarQube reports a **Major code smell** in the `ObjectPermission` class under the rule:

**"Change the visibility of this constructor to protected."**

This warning indicates that the constructor of `ObjectPermission` is publicly accessible even though the class is intended to act as a base abstraction in the permission hierarchy.

Allowing public access to the constructor exposes internal construction logic and weakens encapsulation boundaries.

**SonarQube report showing constructor visibility issue in ObjectPermission**  
![image](https://hackmd.io/_uploads/HkfirGkPbl.png)



## Mapping Code Smell to Design Smell

The SonarQube warning highlights a violation of access control at the abstraction boundary.

Although `ObjectPermission` is an abstract class and cannot be instantiated directly, a public constructor allows unrestricted subclass construction from outside the permission framework. This exposes internal initialization logic and makes it difficult to enforce consistent permission creation rules.

When base class construction behavior is not protected, encapsulation is weakened and abstraction boundaries become unclear.



## Design Smell Identified: Deficient Encapsulation

Deficient Encapsulation occurs when internal implementation or construction details are exposed more than necessary instead of being protected behind clear boundaries.

The `ObjectPermission` class is designed to act as a base permission abstraction that supports concrete implementations such as `WeblogPermission`. However, the presence of public constructors allows external packages and subclasses to directly access base initialization logic.

This weakens control over how permission objects are created and violates proper encapsulation principles.



## UML-Based Architectural Justification

From the User and Role Management subsystem UML diagram:

- `ObjectPermission` is an abstract base class in the permission hierarchy  
- `WeblogPermission` extends `ObjectPermission`  
- Permission checking logic relies on subclasses of this hierarchy  

The UML structure shows that `ObjectPermission` is intended to provide shared behavior and structure for permission implementations, not to expose its internal construction logic.

Allowing public constructor access contradicts this design intent and weakens the abstraction boundary between the permission framework and external components.

**UML diagram showing ObjectPermission inheritance hierarchy**  
![image](https://hackmd.io/_uploads/SkCpBM1wbx.png)



## Impact on Software Quality

Deficient encapsulation in the permission subsystem causes several problems:

- Reduced control over permission object creation  
- Increased risk of inconsistent initialization behavior  
- Weaker enforcement of security-related invariants  
- Higher maintenance and debugging effort  
- Tighter coupling between internal permission logic and external code  

These issues reduce reliability and architectural clarity.



## Suggested Refactoring 

To improve encapsulation, the following refactoring strategies are recommended:

### Restrict Constructor Visibility

Change constructor access from `public` to `protected` so only trusted subclasses inside the framework can use it.



### Introduce Factory Methods

Create centralized factory methods for creating permission objects instead of allowing direct constructor access.



### Strengthen Encapsulation Boundaries

Ensure permission objects are created only through controlled APIs and not through unrestricted subclass construction.



## Design Smell #6: Imperative Abstraction in GlobalPermission

### Subsystem
User and Role Management Subsystem

### Affected Component
- **Class Name:** `GlobalPermission`
- **Package:** `org.apache.roller.weblogger.pojos`

---

### Tool Evidence (SonarQube Code Smell)

SonarQube reports a **Critical Code Smell** in the `GlobalPermission` class under the rule:

> *"Refactor this method to reduce its Cognitive Complexity from 27 to the 15 allowed."*

This warning indicates that the permission evaluation logic implemented in `GlobalPermission` relies on deeply nested conditional statements and multiple execution paths. As a result, the method becomes difficult to understand, maintain, and safely extend.

**SonarQube report showing high cognitive complexity in GlobalPermission**  
![image](https://hackmd.io/_uploads/SJ1kFyJwZg.png)

---

### Mapping Code Smell to Design Smell

High cognitive complexity is often a symptom of **imperative, control-flow–driven behavior** embedded within an abstraction.

In this case, `GlobalPermission` represents a single conceptual abstraction—global permission evaluation—but implements its behavior using procedural logic for action parsing, implication rules, and authorization decisions. Instead of delegating this behavior to specialized components or modeling it through polymorphism, the class encodes permission semantics using nested `if–else` constructs and string-based rule checks.

This mismatch between abstraction and behavior implementation maps directly to the **Imperative Abstraction** design smell.

---

### Design Smell Identified: Imperative Abstraction

**Imperative Abstraction** occurs when a class represents a valid abstraction but expresses its behavior through complex, imperative logic rather than through well-defined collaborating abstractions.

The `GlobalPermission` class exhibits this smell by:

- Implementing permission implication rules using condition-heavy logic  
- Encoding action hierarchies (`ADMIN`, `WEBLOG`, `LOGIN`) procedurally  
- Performing authorization checks via nested control flow  
- Interpreting permission action strings directly within decision logic  

Although these behaviors belong to the permission domain, their imperative implementation increases complexity and reduces clarity.

---

### UML-Based Architectural Justification

From the User and Role Management subsystem UML diagram:

- `GlobalPermission` extends `RollerPermission`
- It is used by the permission checking logic in `UserManager`
- It participates directly in the authorization workflow

While the inheritance hierarchy itself is appropriate, the UML shows that `GlobalPermission` concentrates all permission evaluation behavior within a single class. Instead of delegating rule evaluation and implication logic to helper abstractions or strategy components, the class embeds this behavior imperatively, reinforcing the Imperative Abstraction design smell.

**UML diagram showing GlobalPermission in the permission hierarchy**  
![image](https://hackmd.io/_uploads/ry7FUM1vWl.png)

---

### Impact on Software Quality

This design smell negatively affects software quality in several ways:

- Reduced readability due to complex, imperative permission logic  
- Higher maintenance cost when modifying authorization rules  
- Increased risk of introducing security-related defects  
- Lower testability because logic is tightly coupled and hard to isolate  
- Reduced extensibility when adding new permission actions or rules  

---

### Suggested Refactoring

To reduce complexity and improve design quality, the following refactoring strategies are recommended:

- **Extract Class**  
  Move permission implication and authorization logic into a dedicated permission evaluator component.

- **Introduce Strategy Pattern**  
  Encapsulate permission evaluation rules (`ADMIN`, `WEBLOG`, `LOGIN`) into separate strategy implementations to replace conditional logic with polymorphism.

- **Improve Behavioral Separation**  
  Separate permission representation from rule evaluation behavior to clarify abstraction boundaries.

- **Reduce Cognitive Complexity**  
  Replace deeply nested conditionals with delegated, well-defined operations.

---


# Conclusion

Overall, the detected design smells indicate architectural responsibility overload, weak encapsulation boundaries, and insufficient abstraction separation. Addressing these issues would significantly improve system maintainability and scalability


# Task 2B: Code Metrics Analysis  
Apache Roller Project (Initial State)


## Tools Used

The code metrics analysis was performed using the **MetricsReloaded plugin for IntelliJ IDEA**. This tool was selected because it provides complete support for the Chidamber and Kemerer (CK) object-oriented metrics suite and can analyze large Java projects efficiently.

IntelliJ IDEA was used as the development environment, and Python (Pandas) was used to process exported metric data and generate summary statistics.

MetricsReloaded was preferred over tools such as Checkstyle and PMD because those tools mainly focus on coding rule violations, while this task requires object-oriented design metrics.

MetricsReloaded was chosen instead of CodeMR because CodeMR requires commercial license.

---

## Selected Metrics

Six object-oriented metrics were selected for the analysis:

| Metric | Description |
------|---------
WMC | Measures class complexity  
CBO | Measures coupling between classes  
RFC | Measures behavioral complexity  
LCOM | Measures cohesion inside classes  
DIT | Measures inheritance depth  
NOC | Measures number of subclasses  

These metrics cover complexity, coupling, cohesion, and inheritance, which are key quality dimensions in object-oriented systems.

---

## WMC — Weighted Methods per Class

WMC measures how complex a class is based on the number and complexity of its methods.

### Results

- Average WMC: **31.31**  
- limit: **≤ 20**  
- Classes above limit: **131**

### High Complexity Classes

| Class | WMC |
------|-----
JPAWeblogEntryManagerImpl | 167  
WeblogEntry | 139  
Weblog | 128  
Utilities | 116  

### Interpretation

High WMC means that many classes are doing too much work. Large classes are harder to understand, harder to test, and more likely to contain bugs. These results match the design smells identified earlier where classes such as `WeblogEntry`, `WeblogPageRequest`, and `LuceneIndexManager` were found to have too many responsibilities.

This confirms the presence of responsibility overload and multifaceted abstraction problems.

### Refactoring Direction

- Split large classes into smaller focused classes  
- Extract complex methods  
- Reduce responsibility concentration  

---

## CBO — Coupling Between Objects

CBO measures how many other classes a class depends on.

### Results

- Average CBO: **10.74**  
- limit: **≤ 10**  
- Classes above limit: **169**

### Highly Coupled Classes

| Class | CBO |
------|-----
WebloggerFactory | 206  
Weblog | 169  
WeblogEntry | 97  

### Interpretation

High coupling makes the system fragile. When one class changes, many other classes may also be affected. The extremely high coupling of `WebloggerFactory` shows that it acts as a dependency hub. This supports the modularization and encapsulation problems identified earlier, especially in the Search and Infrastructure subsystems.

Strong coupling also explains why some components were identified as leaky and poorly modularized.

### Refactoring Direction

- Introduce interfaces  
- Apply dependency injection  
- Reduce direct class dependencies  
- Use facade layers  

---

## RFC — Response for a Class

RFC measures how many methods may be executed when a class receives a request.

### Results

- Average RFC: **28.27**  
- limit: **≤ 50**  
- Violations: **83 classes**

### High RFC Classes

| Class | RFC |
------|-----
JPAWeblogEntryManagerImpl | 221  
WeblogEntry | 205  

### Interpretation

High RFC values indicate complex execution behavior. Such classes are difficult to debug and test because many method calls are involved in a single operation.

These results match the earlier findings where `WeblogPageRequest`, `GlobalPermission`, and `LuceneIndexManager` were shown to coordinate many operations. The metrics confirm that these classes have high behavioral complexity.

### Refactoring Direction

- Reduce method call chains  
- Extract coordination logic into services  
- Apply strategy and delegation patterns  

---

## LCOM — Lack of Cohesion in Methods

LCOM measures how well methods inside a class are related to each other.

### Results

- Classes with poor cohesion: **518**

### Interpretation

This is a serious problem. Low cohesion means that many classes contain unrelated functionality. Such classes are difficult to understand and violate the single responsibility principle.

This result strongly supports the presence of multifaceted abstraction, missing abstraction, and broken modularization design smells detected earlier. It shows that responsibility mixing is not limited to a few classes but affects a large portion of the system.

### Refactoring Direction

- Apply Extract Class refactoring  
- Group related methods and data  
- Improve separation of responsibilities  

---

## DIT — Depth of Inheritance Tree

DIT measures how deep a class is in the inheritance hierarchy.

### Results

- Average DIT: **1.74**  
- Only one class exceeds recommended depth  

### Interpretation

This is a positive result. Shallow inheritance hierarchies are easier to maintain and understand. It also shows that inheritance misuse is not a major architectural problem in Apache Roller.

---

## NOC — Number of Children

NOC measures how many subclasses a class has.

### Results

- Average NOC: **0.26**  
- Only a few framework base classes have high values  

### Interpretation

Most classes do not rely heavily on inheritance. High values appear mainly in framework-related base classes such as UIAction, which is acceptable. This confirms that composition is preferred over deep inheritance in most parts of the system.

---

## Observations

The metrics analysis shows clear structural weaknesses in the Apache Roller project:

- Many classes are too complex  
- Coupling is high in important components  
- Cohesion is very low across most of the system  

These quantitative results support the design smell analysis performed earlier. Responsibility overload, weak modular boundaries, and poor abstraction separation are confirmed by high WMC, CBO, RFC, and LCOM values.


To better understand which classes contribute most to the overall complexity of the system, the top 15 classes with the highest WMC values were identified. These classes also show high values in other metrics such as CBO, RFC, and LCOM, which makes them strong candidates for refactoring priority.

### Critical Classes Summary - Task 2B

#### Top 15 Classes by WMC (Weighted Methods per Class)

| Rank | Class Name | WMC | CBO | RFC | LCOM | DIT | NOC |
|------|------------|-----|-----|-----|------|-----|-----|
| 1 | JPAWeblogEntryManagerImpl | 167 | 30 | 221 | 2.0 | 1 | 0 |
| 2 | WeblogEntry | 139 | 97 | 205 | 11.0 | 1 | 0 |
| 3 | Weblog | 128 | 169 | 166 | 15.0 | 1 | 0 |
| 4 | Utilities | 116 | 50 | 128 | 19.0 | 1 | 0 |
| 5 | JPAMediaFileManagerImpl | 92 | 23 | 184 | 2.0 | 1 | 0 |
| 6 | JPAWeblogManagerImpl | 90 | 32 | 129 | 2.0 | 1 | 0 |
| 7 | DatabaseInstaller | 86 | 5 | 72 | 1.0 | 1 | 0 |
| 8 | MailUtil | 82 | 26 | 106 | 2.0 | 1 | 0 |
| 9 | MediaFile | 82 | 36 | 104 | 14.0 | 1 | 0 |
| 10 | UIAction | 71 | 68 | 96 | 25.0 | 2 | 40 |
| 11 | HTMLSanitizer | 70 | 11 | 45 | 1.0 | 1 | 0 |
| 12 | PageServlet | 70 | 34 | 129 | 1.0 | 3 | 0 |
| 13 | JPAUserManagerImpl | 70 | 13 | 83 | 2.0 | 1 | 0 |
| 14 | DateUtil | 69 | 19 | 78 | 6.0 | 1 | 0 |

### Legend:
- **WMC**: Weighted Methods per Class (Threshold: 20)
- **CBO**: Coupling Between Objects (Threshold: 10)
- **RFC**: Response for a Class (Threshold: 50)
- **LCOM**: Lack of Cohesion in Methods (Threshold: 0.8)
- **DIT**: Depth of Inheritance Tree (Threshold: 5)
- **NOC**: Number of Children (Threshold: 5)


**Analysis Tool:** MetricsReloaded  
**Total Classes Analyzed:** 599  



# Task 3: Refactoring

## Task 3A: Manual Refactoring

## Design Smell 1 — Multifaceted Abstraction

**Affected Class:** WeblogPageRequest  
**Refactoring Type:** Extract Class Refactoring  

**New Classes:**
- RequestPathParser
- RequestParameterParser

---

### Before Refactoring
The `WeblogPageRequest` constructor handled multiple responsibilities such as
URL path parsing, request parameter parsing, validation, and context setup.
This made the constructor long, complex, and difficult to maintain.
SonarQube reported a cognitive complexity of 64.

---

### After Refactoring
Parsing responsibilities were moved into two new classes:
- `RequestPathParser`
- `RequestParameterParser`

`WeblogPageRequest` now focuses only on request representation,
delegation, and lazy-loading logic.

---

### Behavior Preservation
All existing tests passed after refactoring.
Manual testing confirmed that weblog page rendering and navigation
worked the same as before.

---

## Design Smell 2 — Long Parameter List / Missing Abstraction

**Affected Class:** `WeblogEntry`  
**Refactoring Type:** Introduce Parameter Object (Extract Class Refactoring)

### New Classes
- `EntryContent`
- `PublicationMetadata`

---

### Before Refactoring

The `WeblogEntry` constructor accepted **11 parameters**, combining unrelated concerns such as content details, publication metadata, and contextual information. This resulted in a long and error-prone constructor, reduced readability, and increased the risk of incorrect parameter ordering. SonarQube identified this as a *Long Parameter List* and *Missing Abstraction* design smell.

---

### After Refactoring

Related parameters were grouped into two domain-specific abstractions:

- `EntryContent` encapsulates content-related fields such as title, link, text, and anchor.
- `PublicationMetadata` encapsulates publication-related fields such as publish time, update time, and status.

The `WeblogEntry` constructor was refactored to accept these objects instead of multiple primitive parameters. The original constructor was retained and marked as deprecated, delegating internally to the new constructor.

---

### Behavior Preservation

All existing behavior remains unchanged. The deprecated constructor ensures backward compatibility, and all field assignments are preserved exactly as before. Existing tests passed successfully, and no functional differences were observed during execution.

---

## Design Smell 4 — Leaky Encapsulation

**Affected Class:** `LuceneIndexManager`  
**Refactoring Type:** Introduce Abstraction / Encapsulation Refactoring  

**New Classes / Interfaces:**
- `LuceneIndexAccess` (interface)
- `DefaultLuceneIndexAccess` (implementation)

---

### Before Refactoring

`LuceneIndexManager` directly handled low-level Lucene implementation details such as:
- Opening and managing `FSDirectory`
- Creating and managing `IndexReader` instances
- Deleting index files from disk
- Instantiating and exposing Lucene analyzers

These details were either directly implemented inside the class or leaked through its public API, causing tight coupling between application logic and Lucene internals. This violated encapsulation and made future changes to the indexing backend risky and costly.

---

### After Refactoring

Lucene-specific responsibilities were extracted behind a new abstraction:
- All Lucene lifecycle and filesystem operations are now handled by `LuceneIndexAccess`
- `DefaultLuceneIndexAccess` provides the concrete Lucene-based implementation
- `LuceneIndexManager` delegates index access, analyzer retrieval, and reader creation to this abstraction

As a result, `LuceneIndexManager` now focuses on orchestration and index management logic rather than low-level Lucene mechanics.

---

### Behavior Preservation

All existing functionality remains unchanged:
- Index creation, deletion, and access behave identically
- Analyzer usage and reader lifecycle are preserved
- Search and indexing results remain the same

The refactoring was purely structural, and all existing tests passed without modification.


## Design Smell 5 — Deficient Encapsulation

**Affected Class:** `ObjectPermission`  
**Package:** `org.apache.roller.weblogger.pojos`  
**Refactoring Type:** Restrict Constructor Visibility (Encapsulation Refactoring)

### Before Refactoring

The `ObjectPermission` class exposed public constructors despite being an abstract base class in the permission hierarchy. Although the class could not be instantiated directly, public constructor access allowed unrestricted subclass construction from outside the permission framework.

This exposed internal initialization logic—such as identifier generation and base permission setup—and weakened encapsulation boundaries. SonarQube flagged this as a major code smell, recommending reduced constructor visibility.

### After Refactoring

Both constructors of `ObjectPermission` were changed from `public` to `protected`:

- Construction is now restricted to trusted subclasses within the permission framework
- Internal initialization logic is no longer exposed beyond the abstraction boundary
- The class better reflects its intended role as a base permission abstraction

No new classes were introduced, and the inheritance structure remains unchanged.

### Behavior Preservation

All runtime behavior remains identical:
- Field initialization and lifecycle behavior are unchanged
- Existing subclasses continue to function without modification
- No permission logic or authorization behavior was altered

By modifying the constructor visibility of the abstract class ObjectPermission, this refactoring changes the class’s public contract and enforces proper lifecycle control, resolving a Deficient Encapsulation design smell while preserving existing functionality.


## Design Smell 6 — Imperative Abstraction

**Affected Class:** `GlobalPermission`  
**Package:** `org.apache.roller.weblogger.pojos`  
**Refactoring Type:** Extract Class Refactoring  

### New Class
- `GlobalPermissionEvaluator`

---

### Before Refactoring

The `GlobalPermission` class represents global permission semantics but implemented its behavior using complex, imperative control flow. Permission implication and authorization rules were embedded directly within the abstraction using deeply nested conditional statements.

The `implies(...)` method relied on condition-heavy logic to evaluate different permission types (`WeblogPermission`, `RollerPermission`) and action hierarchies (`ADMIN`, `WEBLOG`, `LOGIN`). This procedural implementation led to high cognitive complexity and made the abstraction difficult to understand, maintain, and extend.

---

### After Refactoring

Imperative authorization logic was extracted into a dedicated evaluator component:

- `GlobalPermissionEvaluator` encapsulates all permission implication and authorization rules.
- `GlobalPermission` now delegates permission evaluation to the evaluator and focuses on permission representation and action resolution.

The public behavior of `GlobalPermission` remains unchanged, but the abstraction is now simpler and more focused.

---

### Behavior Preservation

All permission semantics are preserved exactly:

- `ADMIN` continues to imply all permissions.
- `WEBLOG` does not imply `ADMIN`.
- `LOGIN` does not imply `WEBLOG` or `ADMIN`.
- Empty action sets continue to deny all permissions.

All existing tests pass, and authorization behavior remains identical to the pre-refactoring implementation.


## Design Smell 3 — Broken Modularization

**Affected Class:** LuceneIndexManager  
**Refactoring Type:** Extract Class Refactoring  

**New Classes:**
- LuceneIndexLifecycleService
- IndexOperationScheduler
- IndexConsistencyService
- SearchResultMapper

---

### Before Refactoring
The `LuceneIndexManager` class handled multiple responsibilities within
the Search and Indexing subsystem, including:

- Lucene index lifecycle management
- Index reader and analyzer handling
- Scheduling index operations
- Executing search requests
- Converting Lucene search results
- Managing index consistency markers
- Coordinating with weblog domain services

Because these responsibilities belonged to different abstraction levels,
the class became large and difficult to maintain.

SonarQube reported high cognitive complexity and multiple code smell
warnings, indicating poor modular separation and tight coupling.

This demonstrated the **Broken Modularization design smell**, where
infrastructure logic, coordination logic, and search-processing logic
were grouped into a single component.

---

### After Refactoring
Responsibilities were separated into dedicated service classes:

- `LuceneIndexLifecycleService` manages index reader lifecycle,
  analyzer access, and index creation/deletion.
- `IndexOperationScheduler` handles background and foreground
  execution of indexing operations.
- `IndexConsistencyService` manages the index consistency marker file.
- `SearchResultMapper` converts Lucene search hits into
  `SearchResultList` domain objects.

After refactoring, `LuceneIndexManager` acts as a facade that coordinates
indexing and search operations by delegating work to these components.

This reduces class complexity and improves modularity in the
Search and Indexing subsystem.

---

### Behavior Preservation
All indexing and search operations compile and run successfully after
refactoring.

Search execution, index rebuilding, and entry indexing behavior remain
unchanged.

The public `IndexManager` interface contract is preserved, ensuring
compatibility with existing components.

# Task 3B - Post-Refactoring Metrics


### **Key Findings:**

**Targeted Improvements Achieved:**
- WeblogPageRequest: **-40% complexity** (57 -> 34 WMC)
- LuceneIndexManager: **-43% complexity** (47 -> 27 WMC)
- GlobalPermission: **-48% complexity** (29 -> 15 WMC)

**Minor Deterioration:**
- LCOM violations: +10 (454 -> 464, +2.2%)
- CBO violations: +1 (157 -> 158, +0.6%)
---

## 1. Dataset Changes (like comparision between both csv's)

| Metric | Before | After | Change |
|--------|--------|-------|--------|
| **Total Classes** | 534 | 545 | +11 (+2.1%) |
| **New Classes Added** | - | 11 | Extract Class refactoring |
| **Classes Removed** | 0 | - | None |



## 2. Metrics Comparison Table:

| Metric | Before Mean | After Mean | Change % | Violation Change | Status |
|--------|-------------|------------|----------|----------|--------|
| **WMC** | 16.98 | 16.67 | -1.8% | -1 | Improved |
| **CBO** | 11.23 | 11.09 | -1.2% | +1 | Stable |
| **RFC** | 27.81 | 27.41 | -1.4% | 0 |  Improved |
| **LCOM** | 2.67 | 2.64 | -0.8% | +10 |  Detoriated |
| **DIT** | 1.84 | 1.82 | -1.0% |  0 |  Stable |
| **NOC** | 0.30 | 0.29 | -2.1% |  0 | Improved |



## 3. Detailed Metric Analysis

### 3.1 WMC (Weighted Methods per Class) - IMPROVED

- Slight mean improvement (-1.8%)
- Maximum improved significantly (167 → 140) - worst case improved

**Biggest Improvements:**

| Class | Before | After | Change | % Reduction |
|-------|--------|-------|--------|-------------|
| **WeblogPageRequest** | 57 | 34 | -23 | **-40.4%** |
| **LuceneIndexManager** | 47 | 27 | -20 | **-42.6%** |
| **GlobalPermission** | 29 | 15 | -14 | **-48.3%** |

-  Targeted complex classes are simplified

---

### 3.2 CBO (Coupling Between Objects) -  STABLE

- Essentially unchanged
- Mean decreased slightly (-1.2%) but 1 new violation
- Maximum unchanged (WebloggerFactory still at CBO=206)

---

### 3.3 RFC (Response for a Class) - IMPROVED

- Slight mean improvement (-1.4%)
- No change in violations
- Nothing changed

---

### 3.4 LCOM (Lack of Cohesion in Methods) - DETERIORATED

- Mean slightly improved BUT
- **10 more violations** 
- This is the **only metric that deteriorated more**

**Where and Why this Deterioration may have Occured?**
- 11 **new classes added** through Extract Class
- Some of these new classes may have low cohesion initially
- 1 existing class (GlobalPermission) increased LCOM: 2.0 → 3.0

- **Extract Class creates new classes** that may initially have low cohesion


---

### 3.5 DIT (Depth of Inheritance Tree) - STABLE

- Essentially unchanged
- Inheritance structure not modified

---

### 3.6 NOC (Number of Children) -  IMPROVED


- Slight mean improvement (-2.1%)
- No change in violations
- Inheritance not a focus

---

## 4. New Classes Added (Extract Class Refactoring)

### 4.1 The 11 New Classes

The refactoring added **11 new classes**, indicating use of the **Extract Class** pattern:

| New Class | WMC 
|-----------|-----
| **DefaultLuceneIndexAccess** | 6 
| **IndexConsistencyService** | 4 
| **IndexOperationScheduler** | 3 
| **LuceneIndexAccess** | - 
| **LuceneIndexLifecycleService** | 7 
| **SearchResultMapper** | 5 
| **EntryContent** | 5 
| **GlobalPermissionEvaluator** | 7 
| **PublicationMetadata** | 4 
| **RequestParameterParser** | 15 
| **RequestPathParser** | 19 

**Analysis:**

**Where Classes Came From:**
1. **Search/Indexing (6 classes):** Extracted from LuceneIndexManager (WMC 47 → 27)
   - DefaultLuceneIndexAccess, IndexConsistencyService, IndexOperationScheduler
   - LuceneIndexAccess (interface), LuceneIndexLifecycleService, SearchResultMapper

2. **Request Handling (2 classes):** Extracted from WeblogPageRequest (WMC 57 → 34)
   - RequestParameterParser (WMC=15)
   - RequestPathParser (WMC=19)

3. **Permissions (1 class):** Extracted from GlobalPermission (WMC 29 → 15)
   - GlobalPermissionEvaluator (WMC=7)

4. **Content/Metadata (2 classes):** General extraction
   - EntryContent (WMC=5)
   - PublicationMetadata (WMC=4)
---

## 5. Trade-offs Analysis: Can One Metric Improve While Another Gets Worse?

YES, This is expected and below is the evidence for that.

### 5.1 Evidence from the Refactoring

**Trade-off Pattern Observed:**

```
BEFORE: LuceneIndexManager (WMC=47)

Applying Extract Class refactoring
  - Created 6 new search/indexing classes

AFTER:
  - LuceneIndexManager (WMC=27) IMPROVED
  - But new classes must communicate, so CBO may increase
  - New classes will have initial cohesion issues, so LCOM violations +10
```

- In this refactoring we reduced Refactoring, in the next one we will reduce the LCOM by reducing cohesion and in the next next one we will reduce CBO by reducing coupling

Also the below one is the example to say there will exist trading between the metrics
**Example: Fowler's Refactoring Catalog**

Martin Fowler explicitly notes that **Extract Class**:
- Improves: Single Responsibility Principle (SRP), complexity
- May worsen: Coupling (classes must collaborate), number of classes

# Task 3C 
## Automation Flow
```mermaid
flowchart TB
    subgraph Timer["Periodic Execution"]
        A["Configurable Interval<br/>(default: 3600s)"]
    end
    
    subgraph Scanner["Repository Scanner"]
        B["Scan Mode Selection"]
        C["Full Scan<br/>(first run / all runs)"]
        D["Sampled Scan<br/>(5 files/cycle)"]
        B --> C
        B --> D
        C --> E["Collect Java Files"]
        D --> E
        E --> F["Apply Heuristics<br/>• LOC > 500<br/>• Methods > 20<br/>• Method length > 50"]
        F --> G["Priority Assignment<br/>(High/Medium/Low)"]
        G --> H["Generate JSON Report<br/>scan_<timestamp>.json"]
    end
    
    subgraph LLM["LLM Refactoring Module"]
        I["Read Selected Files"]
        I --> J["File Size Check"]
        J -->|"< Token Limit"| K["Stage 1: Smell Detection<br/>(Groq LLM)"]
        J -->|"\> Token Limit"| L["File Chunking Strategy"]
        L --> M["Process Chunks<br/>Sequentially"]
        M --> K
        K --> N["Parse JSON Response<br/>(with fallback)"]
        N --> O["Stage 2: Generate Refactored Code<br/>(Single-file constraints)"]
        O --> P["Validate Resolution Status<br/>• Fully Fixed<br/>• Partially Mitigated<br/>• Not Fixed"]
        P --> Q["Save Results<br/>• JSON Report<br/>• Markdown Report"]
    end
    
    subgraph PR["Pull Request Generator"]
        R["Read Latest Refactoring JSON"]
        R --> S["Create Feature Branch<br/>refactor/llm-automated-<timestamp>"]
        S --> T["Commit Refactored Files<br/>(via GitHub API)"]
        T --> U["Generate PR Description<br/>• Design smells detected<br/>• Severity levels<br/>• Refactoring summary<br/>• Build checklist"]
        U --> V["Create GitHub PR<br/>+ Add Labels"]
    end
    
    subgraph Repo["GitHub Repository"]
        W["apache/roller"]
    end
    
    A --> B
    H --> I
    Q --> R
    V --> W
    
    style Timer fill:#e3f2fd,stroke:#1976d2,stroke-width:2px
    style Scanner fill:#f3e5f5,stroke:#7b1fa2,stroke-width:2px
    style LLM fill:#fff3e0,stroke:#e65100,stroke-width:2px
    style PR fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px
    style Repo fill:#fce4ec,stroke:#c2185b,stroke-width:2px
    
    style J fill:#ffebee,stroke:#c62828,stroke-width:2px
    style L fill:#fff9c4,stroke:#f57f17,stroke-width:2px
```
## Periodic Repository Scanner

The **Periodic Repository Scanner** is a lightweight Python tool designed to:

- Run at a configurable time interval  
- Scan Java source files in the given Apache Roller repository  
- Detect **potential design smells** using heuristic metrics  
- Produce structured JSON reports for further refactoring analysis  

Note that this does not use an LLM. This has been configured this way because of the limit of requests/tokens for LLM APIs. If need to use LLM (which refactoring module uses), we need to replace the functionality of smell heuristics using the refactor module. The scanner still works the same with its periodicity attributes set as discussed below.

## How the Scanner Works

### 1. Periodic Execution

The scanner runs in a loop using:

```python
run_periodic_scans()
```
with set scan frequency:
```python
SCAN_INTERVAL = 3600  #default set to 1 hr
```
### 2. Scan Modes

The scanner supports three scanning behaviors:

Full Scan on First Run:
```python
FULL_SCAN_ON_FIRST_RUN = True
```

- Scan #1 analyzes entire repository
- Establishes a baseline smell map

Full Scan Every Run
```python
SCAN_FULL_REPO = True
```

- Every periodic scan analyzes all Java files
- Highest coverage, but slower

Sampled Scan (Default)
```python
SCAN_FULL_REPO = False
FILES_PER_SCAN = 5
```

- Only a random subset of files is scanned each cycle
- Faster periodic monitoring
- Still detects evolving smells over time

### 3.Java files are collected from:
```python
SOURCE_DIR = app/src/main/java/org/apache/roller
```

The scanner:
- Recursively searches using rglob("*.java")
- Skips excluded files via:
```python
EXCLUDE_PATTERNS = [
    "*Test.java",
    "package-info.java",
    "**/generated/**",
]
```

### 4. Smell Detection Heuristics

The scanner does not use an LLM. Instead, it applies fast static heuristics:

Metric	Threshold	Potential Smell
Lines of code	> 500	Large / God Class indicator
Method count	> 20	High complexity
Method length	> 50 lines	Long Method smell

These are hardcoded values.
Each file receives a priority level:
High → multiple issues
Medium → one issue
Low → no issues

This part of the functionality can be replaced by refactoring module which identifies other design smells as well (not just based on heuristics) and suggests refactored code both using LLM.

### 5. Output Generation

Each scan produces a JSON file:
docs/Task-3C/scan_results/scan_<timestamp>.json

Example structure:
```json
{
  "scan_number": 1,
  "timestamp": "20260209_170000",
  "scan_mode": "FULL (first-run baseline)",
  "total_files_in_repo": 312,
  "total_files_scanned": 312,
  "files": [
    {
      "relative_path": "planet/util/MailUtil.java",
      "num_lines": 540,
      "num_methods": 24,
      "potential_issues": ["Large file (>500 lines)", "Many methods (>20)"],
      "priority": "High"
    }
  ]
}
```

## Output

1) For these config settings:
```python
FULL_SCAN_ON_FIRST_RUN = False   # True => scan entire repo on scan #1
SCAN_FULL_REPO = False          # True => scan entire repo every scan; False => sample per scan
FILES_PER_SCAN = 5   # How many files to queue for refactoring each scan
```
These are the results: 
project-1-team-22\docs\Task-3C\scan_results\scan_20260209_193402.json
![image](https://hackmd.io/_uploads/SJILqvPDbg.png)

Next scan in 3600 seconds.
    
If we look at InitializationException.java:
```python=
public class InitializationException extends WebloggerException {
    public InitializationException(String msg) {
        super(msg);
    }
    public InitializationException(String msg, Throwable t) {
        super(msg, t);
    }
}

```
The output shows 3 methods when actually there are only 2, this is because we are simply counting the number of public/private/protected in the code which includes class names, variables and not just methods. 
We are aware of the obvious failures like these. This is simply a heuristic and is simply to test the periodic scanner behavior, ideally we must use the refactor module (LLM) in the scanner.
    
2) For these config settings:
```python
FULL_SCAN_ON_FIRST_RUN = True   # True => scan entire repo on scan #1
SCAN_FULL_REPO = False          # True => scan entire repo every scan; False => sample per scan
FILES_PER_SCAN = 5   # How many files to queue for refactoring each scan
```
Output at: project-1-team-22\docs\Task-3C\scan_results\scan_20260209_171211.json
It shows outputs similar to 1).
    

## Refactoring Module with LLM
**Script:** `refactor_module.py`

The **Automated Refactoring Module** performs:

- **Design smell detection** in Java files using a Groq LLM  
- Automatic generation of refactored Java code  
- **Structured reporting** in:
  - JSON (machine-readable)
  - Markdown (human-readable)


### High-Level Workflow

For each selected Java file:

1. **Read file content** from the repository.
2. **Detect design smells** using Groq LLM.
3. **Generate a complete refactored version** of the same file.
4. **Parse and validate JSON output** from the LLM.
5. **Save results**:
   - JSON report  
   - Markdown report  

---

#### Directory Configuration

```python
SOURCE_DIR = Path("app/src/main/java/org/apache/roller")
OUTPUT_DIR = Path("./docs/Task-3C/refactoring_results")
```

We need to modify this if project structure changes or if reports should be stored elsewhere.  

### Groq LLM Configuration

```python
AVAILABLE_MODELS = [
    "llama-3.3-70b-versatile",
    "llama-3.1-70b-versatile",
    "mixtral-8x7b-32768",
]
RATE_LIMIT_DELAY = 1
```

### Behavior

- The module **tests models automatically** and selects the first working one.
- `RATE_LIMIT_DELAY` prevents **API rate-limit errors**.

### When to change

- Model deprecation  
- Token-limit or rate-limit adjustments  

---

### Stage 1 – Design Smell Detection

### Purpose

Identify **design and architectural problems** inside a **single Java file**.

### Detects

- Classic design smells  
  - God Class  
  - Long Method  
  - Feature Envy  
  - Data Clumps  
  - Code Duplication  
  - etc.
- SOLID violations  
- Complexity, coupling, cohesion issues  

### Output Format (Strict JSON)

```json
{
  "file_name": "...",
  "total_issues": 3,
  "design_smells": [
    {
      "smell_type": "...",
      "location": "...",
      "severity": "High|Medium|Low",
      "description": "..."
    }
  ],
  "overall_assessment": "..."
}
```

---

### Stage 2 – Refactoring Generation

### Goal

Produce a complete, compilable refactored Java file that:

- Preserves **original behavior**
- Preserves **public API**
- Improves **structure, readability, and maintainability**
- Attempts to **mitigate detected smells**

---

### Single-File Refactoring Constraints

The LLM is explicitly restricted.

### Cannot:

- Create new external files  
- Change method signatures  
- Move logic to other classes - because we are processing one file at a time
- Modify logic or algorithms  

### Can:

- Extract private helper methods
- Simplify logic / reduce nesting
- Remove duplication within the same file
- Improve naming, formatting, and documentation
- Reorganize internal structure

---

### Realistic Smell-Resolution Rules

The prompt enforces honest reporting.

| Smell | Expected Resolution |
|-------|---------------------|
| **God Class** | Usually **Partially Mitigated** only |
| **Feature Envy** | Often **Not Fixed** in single-file scope |
| **Long Method** | Often **Fully Fixed** via extraction |
| **Duplication** | Often **Fully Fixed** |
| **Data Clumps** | Usually **Partially Mitigated** |

Each smell must include:

```json
{
  "smell_type": "...",
  "resolution_status": "Fully Fixed | Partially Mitigated | Not Fixed",
  "justification": "Concrete explanation"
}
```

---

### JSON Parsing

LLM responses may contain markdown wrappers  , invalid escaping, extra text.

The module’s `_parse_json_response()`:

1. Removes markdown fences  
2. Attempts direct JSON parsing
3. Uses regex extraction fallback 
4. Normalizes whitespace 

This significantly improves practical robustness.

---

### Output Artifacts

### JSON Report

Saved at:

```
docs/Task-3C/refactoring_results/refactoring_<timestamp>.json
```

Contains:
- File metadata  
- Detected smells  
- Refactored Java code  
- Smell-resolution analysis  

---

### Markdown Report

Saved at:

```
docs/Task-3C/refactoring_results/refactoring_<timestamp>.md
```

Includes:

- Human-readable smell list  
- Refactoring summary  
- Changes made  
- Smell-resolution table  
- Complete refactored Java file

Useful for:

- Documentation  
- Manual review  
- PR description  

--- 

Used LLM for generating the files: periodic_scanner.py, refactor_module.py and pr_generator.py: prompts + outputs - https://claude.ai/share/9e928b39-1d04-4447-9ff8-c9ad35cb4733 
    

## Pull Request Generator

**Script:** `docs/Task-3C/pr_generator.py`

The Pull Request Generator takes the refactoring results JSON and creates a GitHub Pull Request that contains the refactored Java files along with details about the detected design smells.

### What this step does

1. **Reads the latest refactoring result**
   - Loads the newest `refactoring_<timestamp>.json` from  
     `docs/Task-3C/refactoring_results`.

2. **Creates a new branch**
   - Uses the latest commit from the `master` branch.
   - Creates a branch named like  
     `refactor/llm-automated-<timestamp>`.
   - This keeps the original code unchanged.

3. **Commits the refactored files**
   - Only commits files where refactoring was actually generated.
   - Uploads the full refactored Java code to the new branch using the GitHub API.

4. **Opens a Pull Request**
   - The PR title shows how many design smells were fixed and how many files were changed.
   - The PR description includes:
     - detected design smells  
     - severity levels  
     - short refactoring summary for each file  
     - checklist to verify build and tests  

5. **Adds labels**
   - `refactoring`, `automated`, `code-quality`.

### How to run

```bash
python3 docs/Task-3C/pr_generator.py
```

Make sure the `.env` file contains a valid `GITHUB_TOKEN` with repository access.

### Result

- A new branch containing the refactored code.
- A GitHub Pull Request showing the code changes and design-smell analysis.

## How the Pipeline Handles Large Files

### Challenge
Large Java files may exceed LLM token limits (typically 32k-128k tokens depending on model), causing API failures or incomplete analysis.

### Strategy: Multi-Stage Processing

#### 1. **Pre-Processing Size Check**
```python
def check_file_size(file_content):
    estimated_tokens = len(file_content.split()) * 1.3  # rough estimate
    MAX_TOKENS = 30000  # conservative limit
    return estimated_tokens < MAX_TOKENS
```

#### 2. **Chunking for Oversized Files**
When a file exceeds limits:

**Method A: Logical Chunking**
- Split by class boundaries
- Each chunk = complete class or major method
- Preserves semantic integrity

**Method B: Sliding Window**
- Process file in overlapping segments
- Window size: ~20k tokens
- Overlap: ~2k tokens (prevents context loss at boundaries)

#### 3. **Incremental Smell Detection**
```
Large File (2000 LOC)
    ↓
Chunk 1 (lines 1-800)   → LLM Analysis → Smells A, B
Chunk 2 (lines 700-1500) → LLM Analysis → Smells C
Chunk 3 (lines 1400-2000) → LLM Analysis → Smells D, E
    ↓
Aggregate Results → Deduplicate → Final Report
```

#### 4. **Refactoring Constraints**
For large files, the system:
- **Does NOT** attempt whole-file refactoring
- **DOES** refactor individual methods/classes within chunks
- **Preserves** file structure and cross-chunk dependencies
- **Flags** smells requiring multi-file refactoring as "Not Fixed"

#### 5. **Fallback Mechanisms**
```python
if file_too_large:
    try:
        result = process_in_chunks(file)
    except TokenLimitError:
        # Emergency fallback: heuristic-only analysis
        result = apply_static_heuristics(file)
        mark_as_incomplete = True
```

### Current Implementation Status

**✅ Implemented:**
- Heuristic-based scanner (no token limits)
- Single-file LLM processing with JSON parsing
- Rate limiting to avoid API throttling

**⚠️ Planned (Not Yet Implemented):**
- Automatic file chunking for >500 LOC files
- Cross-chunk smell aggregation
- Token estimation pre-check

**Current Workaround:**
- Scanner samples 5 files per cycle
- Focuses on smaller files first
- Large files may receive incomplete analysis

### Why This Matters

| File Type | Size | Handling |
|-----------|------|----------|
| **Simple Exception Class** | 50 LOC | ✅ Full analysis |
| **Manager Class** | 300 LOC | ✅ Full analysis |
| **God Class** | 1200 LOC | ⚠️ Partial analysis (chunked) |
| **Legacy Servlet** | 2500 LOC | ⚠️ Heuristic-only fallback |

The pipeline prioritizes **correctness over completeness** — better to partially analyze a large file than to crash or produce hallucinated refactorings.

# Task 4 — Agentic Refactoring on a Single File

## Agentic Tool Used
**Claude**

This tool was used to simulate an agent-assisted refactoring workflow on a single Apache Roller source file.

## Prompt Used

You are acting as an agentic refactoring assistant.

Analyze the following Java file from the Apache Roller project and perform
an agent-style refactoring workflow with the stages below.

STAGE 1 — Smell Identification
- Analyze the single Java file.
- Identify potential design-level or code-level smells.
- Select one or two smells to address.

STAGE 2 — Refactoring Planning
- Propose refactoring strategies.
- Explain why the refactoring is appropriate.
- Identify affected methods/classes.

STAGE 3 — Refactoring Execution
- Produce refactored code snippets.
- Ensure syntactic correctness.
- Preserve original behavior.
- Clearly distinguish ORIGINAL vs REFACTORED code.

Here is the Java file to analyze:

<file.java HERE>


## 1. Agent Output for File - org.apache.roller.weblogger.pojos.RollerPermission.java

### RollerPermission Refactoring Report

#### Stage 1 — Smell Identification

**1. Duplicate Logic**

* `addActions(ObjectPermission)` and `addActions(List<String>)` contain identical merge logic.
* Violates DRY principle.

**2. Inefficient Collection Usage**

* Multiple methods use `List.contains()` repeatedly.
* Leads to O(n²) behavior during merges.
* A `Set` is more appropriate.

**3. Logger Declaration**

* Logger should be `static final`.

---

#### Stage 2 — Refactoring Plan

Refactorings applied:

* Extract helper method `mergeActions(Collection<String>)`
* Use `LinkedHashSet` for action merging/removal
* Update logger declaration
* Simplify `hasActions()` using `containsAll()`

---

#### Stage 3 — Refactoring Example

##### Logger Fix

**Original**

```java
private static Log log = LogFactory.getLog(RollerPermission.class);
```

**Refactored**

```java
private static final Log log = LogFactory.getLog(RollerPermission.class);
```

---

##### Extracted Merge Method

```java
private void mergeActions(Collection<String> newActions) {
    Set<String> updatedActions = new LinkedHashSet<>(getActionsAsList());
    updatedActions.addAll(newActions);
    setActionsAsList(List.copyOf(updatedActions));
}
```

---

##### Updated Methods

```java
public void addActions(ObjectPermission perm) {
    mergeActions(perm.getActionsAsList());
}

public void addActions(List<String> newActions) {
    mergeActions(newActions);
}
```

---

##### Improved hasActions

```java
public boolean hasActions(List<String> actionsToCheck) {
    Set<String> actionSet = new LinkedHashSet<>(getActionsAsList());
    return actionSet.containsAll(actionsToCheck);
}
```

---

#### Result

* Removed duplicated logic
* Improved performance
* Cleaner collection handling
* Maintained original behavior
* More maintainable design


## 2. Agent Output for File - org.apache.roller.weblogger.pojos.MediaFileDirectory.java

### MediaFileDirectory Refactoring Report

#### Stage 1 — Smell Identification

**1. Duplicate Search Logic**

* `hasMediaFile(String name)` and `getMediaFile(String name)` both iterate over `mediaFiles`.
* Violates DRY principle.
* Static-analysis tools would flag duplicated loop logic.

**2. Null-Safety / Defensive Design Smell**

* `mediaFiles` is initialized but still checked for `null`.
* Suggests inconsistent object invariants.

---

#### Stage 2 — Refactoring Planning

Refactorings applied:

* Extract helper method: `findMediaFileByName(String)`
* Reuse the helper in `hasMediaFile()` and `getMediaFile()`
* Remove unnecessary null checks

This improves:

* readability
* maintainability
* single-responsibility for lookup logic

Affected methods:

* `hasMediaFile`
* `getMediaFile`

---

#### Stage 3 — Refactoring Execution

##### ORIGINAL (duplicate logic)

```java
public boolean hasMediaFile(String name) {
    Set<MediaFile> fileSet = this.getMediaFiles();
    if (fileSet == null) {
        return false;
    }
    for (MediaFile mediaFile : fileSet) {
        if (mediaFile.getName().equals(name)) {
            return true;
        }
    }
    return false;
}
```

```java
public MediaFile getMediaFile(String name) {
    Set<MediaFile> fileSet = this.getMediaFiles();
    if (fileSet == null) {
        return null;
    }
    for (MediaFile mediaFile : fileSet) {
        if (mediaFile.getName().equals(name)) {
            return mediaFile;
        }
    }
    return null;
}
```

---

##### REFACTORED

```java
private MediaFile findMediaFileByName(String name) {
    for (MediaFile mediaFile : mediaFiles) {
        if (mediaFile.getName().equals(name)) {
            return mediaFile;
        }
    }
    return null;
}
```

```java
public boolean hasMediaFile(String name) {
    return findMediaFileByName(name) != null;
}
```

```java
public MediaFile getMediaFile(String name) {
    return findMediaFileByName(name);
}
```

---

#### Result

* Removed duplicated iteration logic
* Enforced collection invariant (never null)
* Improved readability
* Preserved behavior
* Reduced maintenance risk

## 3. Agent Output for File - org.apache.roller.weblogger.business.DatabaseProvider.java

### DatabaseProvider Refactoring Summary

#### Stage 1 — Smell Identification

Two main issues were identified in `DatabaseProvider`:

* **Long constructor** — handles configuration loading, JDBC setup, JNDI lookup, logging, and connection validation.
* **Conditional complexity** — JDBC and JNDI initialization logic are combined in one place.

This reduces readability and violates the **Single Responsibility Principle**.

---

#### Stage 2 — Refactoring Planning

Refactor the constructor by extracting methods:

* `loadConfiguration()`
* `initializeJdbc()`
* `initializeJndi()`
* `validateConnection()`

This separates responsibilities and makes the code easier to maintain.

---

#### Stage 3 — Refactoring Execution

##### Refactored Constructor

```java
public DatabaseProvider() throws StartupException {
    loadConfiguration();

    if (type == ConfigurationType.JDBC_PROPERTIES) {
        initializeJdbc();
    } else {
        initializeJndi();
    }

    validateConnection();
}
```

##### Example Extracted Method

```java
private void validateConnection() throws StartupException {
    try (Connection testcon = getConnection()) {
        successMessage("SUCCESS: database connection validated");
    } catch (Exception e) {
        String errorMsg = "ERROR: unable to obtain database connection.";
        errorMessage(errorMsg);
        throw new StartupException(errorMsg, e, startupLog);
    }
}
```

---

#### Result

* Cleaner constructor
* Better separation of concerns
* Easier to read and maintain
* Behavior unchanged

## 4. Agent Output for File - org.apache.roller.weblogger.util.MediacastResource.java

### MediacastResource Refactoring Summary

#### Stage 1 — Smell Identification

##### 1. Data Class / Anemic Model

`MediacastResource` mainly contains:

* fields
* getters/setters
* constructor
* `toString()`

This is a **data-only class**, which static analysis tools often flag as a *Data Class smell*.

---

##### 2. Constructor Using Setters

The constructor calls setters instead of assigning fields directly:

```java
this.setUrl(u);
this.setContentType(c);
this.setLength(l);
```

This adds unnecessary indirection when no validation logic exists.

---

#### Stage 2 — Refactoring Planning

Refactoring steps:

* Assign fields directly in constructor
* Make `toString()` simpler and more concise

This improves readability and reduces unnecessary method calls while preserving behavior.

Affected parts:

* Constructor
* `toString()` method

---

#### Stage 3 — Refactoring Execution

##### ORIGINAL Constructor

```java
public MediacastResource(String u, String c, long l) {
    this.setUrl(u);
    this.setContentType(c);
    this.setLength(l);
}
```

### REFACTORED Constructor

```java
public MediacastResource(String url, String contentType, long length) {
    this.url = url;
    this.contentType = contentType;
    this.length = length;
}
```

---

##### ORIGINAL toString()

```java
@Override
public String toString() {
    StringBuilder buf = new StringBuilder();

    buf.append("url = ").append(getUrl()).append("\n");
    buf.append("contentType = ").append(getContentType()).append("\n");
    buf.append("length = ").append(getLength()).append("\n");

    return buf.toString();
}
```

##### REFACTORED toString()

```java
@Override
public String toString() {
    return "url=" + url +
           ", contentType=" + contentType +
           ", length=" + length;
}
```

---

#### Result

* Cleaner constructor
* Reduced unnecessary indirection
* Simpler `toString()` implementation
* Behavior preserved

---

## Conclusion

The agentic workflow successfully identified refactoring opportunities
across multiple Apache Roller source files and generated safe,
behavior-preserving refactoring suggestions.

These suggestions demonstrate how agent-assisted tools can support
developers in improving code quality without modifying the existing
codebase.



# Task 5: Comparative Refactoring Analysis (Manual vs LLM vs Agentic)

We selected the following design smells from Task 2A and applied three approaches (Manual, LLM-assisted single-shot, and Agentic) to the same target code:

1) Multifaceted Abstraction — WeblogPageRequest
2) Long Parameter List / Missing Abstraction — WeblogEntry
3) Broken Modularization + Leaky Encapsulation — LuceneIndexManager

## Smell 1: Multifaceted Abstraction — WeblogPageRequest
### Manual Refactoring (from Task 3A)

Affected Class: WeblogPageRequest  
Refactoring Type: Extract Class Refactoring  

New Classes:
- RequestPathParser
- RequestParameterParser

Before Refactoring  
The WeblogPageRequest constructor handled multiple responsibilities such as URL path parsing, request parameter parsing, validation, and context setup. This made the constructor long, complex, and difficult to maintain. SonarQube reported a cognitive complexity of 64.

After Refactoring  
Parsing responsibilities were moved into two new classes:
- RequestPathParser  
- RequestParameterParser  

WeblogPageRequest now focuses only on request representation, delegation, and lazy-loading logic.

Behavior Preservation  
All existing tests passed after refactoring. Manual testing confirmed that weblog page rendering and navigation worked the same as before.

### LLM-Assisted Refactoring (Single-shot)

Model Used: ChatGPT  

LLM Output Summary:
- The model diagnosed the constructor of WeblogPageRequest as a Multifaceted Abstraction because it mixes URL/path parsing, parameter parsing, validation, and context setup.
- It proposed Extract Class refactoring into two classes:
  - RequestPathParser (pathInfo parsing and context flags)
  - RequestParameterParser (query parameter parsing and overrides)
- It kept the constructor signature unchanged and preserved delegation order:
  validation → path parsing → parameter parsing → custom params.

Where the LLM was helpful:
- Suggested the same decomposition as our manual refactor.
- Explicitly highlighted ordering/precedence as the main faithfulness risk.

Where the LLM was weak / required correction:
- The diff includes concrete code but it is not guaranteed to match Apache Roller’s real parsing logic; the model may have invented simplified parsing behavior.
- It did not compile or run tests, so behavior preservation cannot be assumed from the LLM output alone.
- Therefore, the LLM output was treated as a proposal and required manual review and testing to confirm faithfulness.

Compared to the manual refactoring implemented in Task 3A, the LLM produced a structurally similar decomposition but lacked guaranteed behavioral correctness and project-specific correctness due to absence of compilation and testing.

### Agentic Refactoring

**Agentic Tool Used:** Cursor IDE (Agent mode)  
---

#### Smell Identified by Agent

The agent detected **residual Multifaceted Abstraction** in `WeblogPageRequest`.

Although manual refactoring had already extracted:

- `RequestPathParser`
- `RequestParameterParser`

the class still contained **persistence/domain resolution logic** inside heavyweight getters, including:

- Direct calls to `WebloggerFactory`
- Use of `WeblogEntryManager`
- Theme template resolution
- Exception handling and logging tied to persistence access

This indicated continued **mixing of request representation and persistence responsibilities**, violating the Single Responsibility Principle.

---

#### Refactoring Proposed by Agent

The agent proposed an **Extract Class** refactoring introducing:

`WeblogPageContextResolver`

This new class encapsulates all **domain resolution logic**:

- `resolveEntry(WeblogPageRequest)`
- `resolvePage(WeblogPageRequest)`
- `resolveCategory(WeblogPageRequest)`

These methods:

- Interact with `WebloggerFactory` and `WeblogEntryManager`
- Perform exception handling and logging
- Return resolved domain objects

---

#### Concrete Changes Suggested

**New file created:**
- `WeblogPageContextResolver.java`

**Modifications inside `WeblogPageRequest`:**

1. Removed persistence-related imports:
   - `WebloggerException`
   - `WeblogEntryManager`
   - `WebloggerFactory`

2. Added resolver dependency:

```java
private static final WeblogPageContextResolver contextResolver =
        new WeblogPageContextResolver();
```

3. Delegated heavyweight getters:

```java
getWeblogEntry()    → contextResolver.resolveEntry(this)
getWeblogPage()     → contextResolver.resolvePage(this)
getWeblogCategory() → contextResolver.resolveCategory(this)
```

---

#### Behavior Preservation (Agent Claim)

- Public API unchanged.
- Lazy-loading and caching semantics preserved.
- Setter methods retained to support injection/testing.
- Error handling and logging moved to resolver.

---

#### Architectural Benefits

1. Separates **request parsing/state** from **persistence/domain resolution**.
2. Improves **testability** by isolating resolution logic.
3. Reduces **coupling** between UI request layer and persistence services.
4. Strengthens adherence to the **Single Responsibility Principle**.


## Smell 2: Long Parameter List / Missing Abstraction — WeblogEntry
### Manual Refactoring (from Task 3A)

Affected Class: WeblogEntry  
Refactoring Type: Introduce Parameter Object (Extract Class Refactoring)

New Classes:
- EntryContent
- PublicationMetadata

Before Refactoring  
The WeblogEntry constructor accepted 11 parameters, combining unrelated concerns such as content details, publication metadata, and contextual information. This resulted in a long and error-prone constructor, reduced readability, and increased the risk of incorrect parameter ordering. SonarQube identified this as a Long Parameter List and Missing Abstraction design smell.

After Refactoring  
Related parameters were grouped into two domain-specific abstractions:

- EntryContent encapsulates content-related fields such as title, link, text, and anchor.  
- PublicationMetadata encapsulates publication-related fields such as publish time, update time, and status.

The WeblogEntry constructor was refactored to accept these objects instead of multiple primitive parameters. The original constructor was retained and marked as deprecated, delegating internally to the new constructor.

Behavior Preservation  
All existing behavior remains unchanged. The deprecated constructor ensures backward compatibility, and all field assignments are preserved exactly as before. Existing tests passed successfully, and no functional differences were observed during execution.

### LLM-Assisted Refactoring (Single-shot)

Model Used: ChatGPT  
Constraint: Exactly one prompt was used for this smell; no iterative follow-ups, tools, or agents were used.

LLM Output Summary:
- The model identified a Long Parameter List / Missing Abstraction in the legacy WeblogEntry constructor because it mixes content fields and publication metadata.
- It proposed introducing two parameter objects:
  - EntryContent (title, link, text, anchor)
  - PublicationMetadata (pubTime, updateTime, status)
- It suggested adding a new constructor that accepts these abstractions, while keeping the original constructor intact (marked @Deprecated) and delegating to the new constructor for backward compatibility.
- It also highlighted faithfulness risks such as null propagation, assignment ordering, and ID handling.

Where the LLM was helpful:
- Suggested the same high-level solution as our manual refactor (parameter objects + delegating deprecated constructor).
- Explicitly called out specific behavioral risks (especially ID assignment and null-handling).

Where the LLM was weak / required correction:
- The diff assumes certain field assignments and constructor structure (e.g., creatorUserName assignment and id assignment placement) that may not match the exact Roller implementation.
- It proposed an example test using setId(...) on the refactored object, which may not exist or may not reflect the actual invariants in the Roller codebase.
- The LLM did not compile or run tests; therefore, its output cannot be assumed behavior-preserving without manual validation.

### Agentic Refactoring (Cursor Agent mode)

**Agentic Tool Used:** Cursor IDE (Agent mode)  
**File:** `app/src/main/java/org/apache/roller/weblogger/pojos/WeblogEntry.java`  
**Execution Policy:** Agent suggestions were generated for analysis only and **not merged into the repository**, as required by the assignment.

---

#### Smell Identified by Agent

The agent detected a **God Class / Feature Envy** design smell in `WeblogEntry`.

Symptoms included:

- Long methods combining **comment policy**, **display rendering**, **I18n**, **HTML sanitization**, and **plugin processing**.
- Heavy dependence on:
  - `WebloggerRuntimeConfig`
  - `I18nMessages`
  - `HTMLSanitizer`
  - `WeblogEntryPlugin`
  - Date/Calendar logic
- Mixing of **domain data**, **policy logic**, and **presentation/rendering behavior** inside one class.

This violates:

- **Single Responsibility Principle**
- **High cohesion / low coupling goals**
- Clear separation between **entity**, **policy**, and **view rendering** logic.

---

#### Refactoring Proposed by Agent

The agent proposed **delegation-based Extract Class refactoring**, introducing two helper classes in the same package:

- `EntryCommentPolicy`
- `WeblogEntryDisplayHelper`

These helpers encapsulate:

- Comment-permission rules  
- Display content construction  
- Rendering pipeline and sanitization  
- Plugin execution logic  

`WeblogEntry` becomes a **thin delegator** that preserves its public API.

---

#### Concrete Changes Suggested

##### 1. Delegation of comment-policy logic

**ORIGINAL — long method**

```java
public boolean getCommentsStillAllowed() {
    if (!WebloggerRuntimeConfig.getBooleanProperty("users.comments.enabled")) {
        return false;
    }
    return ret;
}
```

**REFACTORED — delegation**

```java
public boolean getCommentsStillAllowed() {
    return EntryCommentPolicy.commentsStillAllowed(this);
}
```

---

##### 2. Delegation of display-content construction

**ORIGINAL — long method with I18n + sanitization**

```java
public String displayContent(String readMoreLink) {
    String displayContent;
    if(readMoreLink == null || ...) {
        if(StringUtils.isNotEmpty(this.getText())) {
            displayContent = this.getTransformedText();
        } else { ... }
    } else {
        if(StringUtils.isNotEmpty(this.getSummary())) {
            displayContent = this.getTransformedSummary();
            if(StringUtils.isNotEmpty(this.getText())) {
                String readMore = I18nMessages.getMessages(...).getString(...);
                displayContent += readMore;
            }
        } else { ... }
    }
    return HTMLSanitizer.conditionallySanitize(displayContent);
}
```

**REFACTORED — delegation**

```java
public String displayContent(String readMoreLink) {
    return WeblogEntryDisplayHelper.displayContent(this, readMoreLink);
}
```

---

##### 3. Delegation of rendering pipeline

**ORIGINAL — plugin loop + sanitization**

```java
private String render(String str) {
    String ret = str;
    mLogger.debug("Applying page plugins to string");
    Map<String, WeblogEntryPlugin> inPlugins = getWebsite().getInitializedPlugins();

    return HTMLSanitizer.conditionallySanitize(ret);
}
```

**REFACTORED — delegation**

```java
private String render(String str) {
    return WeblogEntryDisplayHelper.render(this, str);
}
```

---

##### 4. Dependency reduction in `WeblogEntry`

**Imports removed:**

- `Calendar`
- `Date`
- `Map`
- `WebloggerRuntimeConfig`
- `I18nMessages`
- `HTMLSanitizer`
- `WeblogEntryPlugin`

These dependencies now exist only inside helper classes.

---

#### Behavior Preservation (Agent Claim)

- Public API unchanged:
  - `getCommentsStillAllowed()`
  - `displayContent(String)`
  - `getDisplayContent()`
  - `getTransformedText()`
  - `getTransformedSummary()`
- Logic **moved, not modified**.
- Same conditions, rendering order, sanitization, and plugin execution preserved.

---

#### Architectural Benefits

1. Resolves **God Class** by isolating:
   - Comment policy → `EntryCommentPolicy`
   - Rendering/display → `WeblogEntryDisplayHelper`
2. Reduces **feature envy** toward configuration, plugins, and sanitization utilities.
3. Improves **cohesion** of `WeblogEntry` as a pure domain entity.
4. Decreases **coupling** and simplifies testing of policy/rendering logic.
5. Produces a **shorter, dependency-lighter entity class**.

## Smell 3: Broken Modularization and Leaky Encapsulation — LuceneIndexManager
### Manual Refactoring (from Task 3A)

Affected Class: LuceneIndexManager  

Refactoring Types:
- Extract Class Refactoring (Broken Modularization)
- Introduce Abstraction / Encapsulation Refactoring (Leaky Encapsulation)

New Components Introduced:
- LuceneIndexLifecycleService  
- IndexOperationScheduler  
- IndexConsistencyService  
- SearchResultMapper  
- LuceneIndexAccess (interface)  
- DefaultLuceneIndexAccess (implementation)

Before Refactoring  
LuceneIndexManager handled multiple responsibilities within the Search and Indexing subsystem, including index lifecycle management, reader and analyzer handling, scheduling index operations, executing search requests, converting Lucene results, managing consistency markers, and coordinating with weblog services.  
It also directly exposed Lucene-specific infrastructure such as FSDirectory, IndexReader, and Analyzer, creating tight coupling and violating encapsulation.

After Refactoring  
Responsibilities were separated into dedicated service classes, and Lucene-specific operations were hidden behind the LuceneIndexAccess abstraction.  
LuceneIndexManager now acts as a facade that coordinates indexing and search operations through these components, improving modularity and encapsulation.

Behavior Preservation  
All indexing and search operations compile and run successfully after refactoring.  
Search execution, index rebuilding, and entry indexing behavior remain unchanged.  
The public IndexManager interface contract is preserved, ensuring compatibility with existing components.

### LLM-Assisted Refactoring (Single-shot)

Model Used: ChatGPT  
Constraint: Exactly one prompt was used for this smell; no iterative follow-ups, tools, or agents were used.

LLM Output Summary:
- The model identified Broken Modularization in LuceneIndexManager, stating the class mixes index lifecycle management, consistency markers, scheduling, search orchestration, Lucene access, and result mapping.
- It proposed a class-level modularization refactor where LuceneIndexManager becomes a facade that delegates responsibilities to extracted services.
- The suggested refactoring introduced the following additional helper/facade classes:
  - LuceneIndexInitializer (initialize flow and index existence handling)
  - LuceneSearchService (search orchestration and result mapping coordination)
  - LuceneIndexOperationsFacade (delegation of rebuild, add, remove, and reindex operations)
- These were proposed alongside already assumed responsibilities such as lifecycle management, scheduler execution, consistency handling, and result mapping.

Where the LLM was helpful:
- Provided a clear modular decomposition aligned with the Broken Modularization design smell.
- Highlighted key behavioral risks such as initialization order, scheduling semantics, and search result equivalence.
- Demonstrated how LuceneIndexManager could act as a facade without changing the public IndexManager API.

Where the LLM was weak / required correction:
- The suggested diff introduced additional classes beyond those implemented in the manual refactoring and may represent over-refactoring relative to project constraints.
- Some proposed structures were speculative (e.g., assumptions about existing services, method signatures, and internal fields) and are not guaranteed to compile against the Apache Roller codebase without adjustment.
- Additionally, the model assumed simplified internal flows (such as initialize/indexExists/search wiring) without full visibility into the repository’s exact implementation, requiring manual alignment.
- The LLM did not compile or execute tests; therefore, behavioral preservation and correctness cannot be assumed without manual validation.

Compared to our manual refactoring, the LLM proposed a more modularization strategy with additional service layers, whereas the manual approach favored a smaller, test-validated change set to reduce behavioral risk while still resolving the design smell.

### Agentic Refactoring (Cursor Agent mode)

**Agentic Tool Used:** Cursor IDE (Agent mode)  

#### Smell Identified by Agent

The agent detected **internal structural complexity and responsibility mixing** inside `LuceneIndexManager`, specifically:

- **Configuration loading embedded in the constructor**
  - Reads `search.enabled` and `search.index.dir`
  - Performs string normalization and conditional logic inline
- **Large `initialize()` method**
  - Nested conditionals handling:
    - Consistency marker state
    - Index existence
    - Rebuild vs. reuse logic
    - Exception handling and side effects

This indicates:

- **Broken modularization** within method-level responsibilities  
- Reduced readability and maintainability  
- Violation of **Single Responsibility Principle** at the method/constructor level  

---

#### Refactoring Proposed by Agent

The agent proposed **Extract Class + Extract Method** refactoring while **preserving the public API**.

Key structural changes:

1. **Configuration Extraction**
   - Introduced a private static inner class:
     - `SearchConfig` → holds `searchEnabled` and `indexDir`
   - Added helper method:
     - `loadSearchConfig()` → reads runtime configuration and returns `SearchConfig`
   - Constructor simplified to:
     ```java
     SearchConfig config = loadSearchConfig();
     this.searchEnabled = config.searchEnabled;
     this.indexDir = config.indexDir;
     ```
   - Collaborator wiring and logging remain unchanged.

2. **Initialization Decomposition**
   - Split the long `initialize()` logic into smaller helpers:
     - `ensureConsistencyState()`
     - `ensureIndexExists()`
   - `initialize()` now:
     - Checks `searchEnabled`
     - Calls extracted helpers in the **same order**
     - Executes the same rebuild/logging logic
     - Preserves exception handling behavior

---

#### Behavioral Preservation (Agent Claim)

- Public API **unchanged**.
- `searchEnabled` semantics preserved:
  - Disabled **only** when `"search.enabled"` equals `"false"` (case-insensitive).
- `indexDir` normalization preserved:
  - Uses `File.separatorChar` exactly as before.
- Initialization **order, side effects, and flags** (including `inconsistentAtStartup`) remain identical.
- Only **internal structure** changed (no logic modification).

---

#### Architectural Benefits

1. Improves **constructor clarity** by isolating configuration loading.
2. Reduces **method complexity** in `initialize()` via Extract Method.
3. Enhances **readability and maintainability** without altering behavior.
4. Preserves **encapsulation and public contract stability**.
5. Aligns better with **Single Responsibility Principle** at the method level.


# Cross-Approach Comparative Analysis (Manual vs LLM vs Agentic)

1) Multifaceted Abstraction — *WeblogPageRequest*  
2) Long Parameter List / Missing Abstraction — *WeblogEntry*  
3) Broken Modularization + Leaky Encapsulation — *LuceneIndexManager*  

## 1. Clarity (readability + understandability)

**Manual**
- Clearest because the team used repository context (existing conventions, invariants) and kept changes scoped to the exact smell.
- Easy for reviewers because changes are intentional and minimal.

**LLM (single-shot)**
- Often produces readable refactor structure.
- But can simplify/hallucinate project-specific logic, so “looks clear” doesn’t mean “is correct”.

**Agentic**
- Usually gives the clearest *explanation* (step-by-step plan + rationale).
- Sometimes becomes verbose or introduces extra structure that may not be needed.

**Overall:** Manual clarity is the most trustworthy; Agentic is strong at explaining; LLM is readable but less reliable.

---

## 2. Conciseness (remove complexity/duplication without over-refactoring)

**Manual**
- Most concise: solves the smell with the smallest safe change-set.

**LLM (single-shot)**
- Moderate: can add illustrative code or extra helpers beyond what is needed.

**Agentic**
- Least concise: tends to propose broader restructuring (because it explores multiple improvement paths).

**Overall:** Manual is best for minimal-change conciseness.

---

## 3. Design Quality (DRY/SOLID, cohesion, coupling)

**Manual**
- Improves cohesion while respecting Roller’s architecture and avoiding risky API changes.
- Typically the best balance: SOLID improvements without redesigning the subsystem.

**LLM (single-shot)**
- Good conceptual SOLID/DRY reasoning (often correctly identifies missing abstractions).
- Risk: may ignore repository-specific constraints (e.g., exact ordering, default values, implicit invariants).

**Agentic**
- Strongest at spotting “residual responsibilities” and proposing layered separation (SRP-friendly).
- Risk: can over-engineer compared to what the system actually needs.

**Overall:** Agentic is strongest in “design reasoning”; Manual is strongest in “practical design quality for this repo”.

---

## 4. Faithfulness (preserve original behavior + intent)

**Manual**
- Highest confidence because it is validated through compile/tests and manual sanity checks.

**LLM (single-shot)**
- Not validated by default; equivalence is only assumed unless humans verify it.

**Agentic**
- Often plans for preservation (delegation, keep signatures, keep ordering),
- But still unverified unless humans compile/test.

**Overall:** Manual >> Agentic ≈ LLM (because only manual is test-backed).

---

## 5. Architectural Impact (system-wide effects)

**Manual**
- Incremental and low-risk. Improves maintainability without destabilizing architecture.

**LLM (single-shot)**
- Can propose larger reorganizations; impact may be positive but uncertainty is higher.

**Agentic**
- Most ambitious; can reshape internal structure significantly (good if validated, risky if not).

**Overall:** Manual is safest; Agentic is most transformative; LLM is in-between.

---

## 6. Human vs Automation Judgment

### Where humans were superior
- Correctly preserved subtle behavior (ordering, null-handling, defaults, side effects).
- Matched Apache Roller’s existing architecture and conventions.
- Scoped refactoring to exactly what was required by the smell and assignment.

### Where LLM/Agentic was advantageous
- Fast smell detection and decomposition ideas.
- Useful alternative designs and “what to extract” suggestions.
- Helped identify *residual* responsibilities left after the manual refactor.

### Where automation failed / required correction
- No compile/test awareness → can propose non-compiling or behavior-changing diffs.
- Can assume methods/fields or simplify flows incorrectly.
- May introduce extra abstraction layers beyond project scope.

---

## Conclusion

**Manual refactoring** is the most reliable approach in a mature codebase because it is **validated and behavior-aware**.

**LLM-assisted (single-shot)** is useful for quick proposals but must be treated as **unverified suggestions**.

**Agentic refactoring** provides deeper architectural reasoning and often finds residual responsibilities, but it must still be human-validated and is prone to over-structuring.

Best workflow: **human-supervised AI-assisted refactoring** (AI for ideas, humans for correctness + tests).



# Bonus:
## LLM Comparison for Design Smell Detection and Refactoring Quality

This analysis compares four different Large Language Model (LLM) approaches to detect design smells and refactor the Apache Roller codebase:

1. Manual analysis (human baseline)  
2. Agentic Claude Sonnet 4.5  
3. Non-agentic Claude Sonnet 4.5  
4. Agentic GPT-4o  
5. Non-agentic GPT-4o  


---

## Manual Design Smells (Baseline)

The manual analysis using SonarQube tool evidence identified **4 critical design smells**:

### 1. Multifaceted Abstraction
- WeblogPageRequest
- Cognitive Complexity of 64 (limit: 15)

### 2. Missing Abstraction  
- WeblogEntry
- \Constructor with 11 parameters (limit: 7) 

### 3. Broken Modularization
- LuceneIndexManager
-  High complexity, multiple responsibilities

### 4. Leaky Encapsulation
- LuceneIndexManager  
- Exposes internal IndexReader/Analyzer objects, Lucene exceptions

---


## Design Smell Detection Comparison

| Design Smell | Manual | Agentic Claude | Non-Agentic Claude | Agentic GPT-4o | Non-Agentic GPT-4o |
|-------------|--------|----------------|-------------------|----------------|--------------------|
| Multifaceted Abstraction | Found | Not identified | Not identified | Not identified | Not identified |
| Missing Abstraction | Found | Identified as “Long Parameter List” | Found (9-parameter constructor) | Not identified | Not identified |
| Broken Modularization | Found | Identified as “God Class” | Identified as “God Class” | Not identified | Not identified |
| Leaky Encapsulation | Found | Identified as “Inappropriate Intimacy” | Not clearly identified | Not identified | Not identified |

---

## Additional Design Smells Identified by LLMs

### Claude Sonnet 4.5 (Agentic and Non-Agentic)

Both Claude variants detected several additional issues, including:
- God Classes (e.g., WeblogEntry, JPAWeblogEntryManagerImpl)
- Feature Envy between domain objects and service layers
- Inappropriate Intimacy across architectural boundaries
- Long methods with multiple responsibilities
- Primitive Obsession (string-based locale and timezone handling)
- Data Clumps due to repeated parameter groups

### GPT-4o Variants

- **Agentic GPT-4o** showed improved reasoning:
  - Identified reusable metadata abstractions
  - Introduced multiple focused service interfaces
  - Added basic validation logic

- **Non-Agentic GPT-4o** demonstrated limited capability:
  - Minimal refactoring
  - Surface-level interface extraction
  - Missed abstraction and validation opportunities

---

## Overall Design Smell Detection Performance

### Best Performer: Non-Agentic Claude Sonnet 4.5
- Identified **16 distinct design smells**
- Covered most subsystems
- **75% overlap** with manual findings (3 out of 4 smells)
- Systematic categorization and severity reasoning

### Second Best: Agentic Claude Sonnet 4.5
- Identified around **10 major smell categories**
- Strong focus on architectural and SOLID violations
- **75% overlap** with manual findings
- Strong detection of God Class and Feature Envy patterns

### GPT-4o (Both Variants)
- Failed to detect any of the four manually identified smells
- Refactoring lacked architectural depth
- Missed complex issues such as multifaceted abstraction and leaky encapsulation

---

## Refactoring Quality and Compilability

### Agentic Claude Sonnet 4.5 – Strong Architectural Refactoring

- Clean, compilable Java code
- Emphasis on domain-driven design
- Type-safe value objects and repository patterns
- Strong separation of concerns

---

### Non-Agentic Claude Sonnet 4.5 – Systematic Service Decomposition

- Maintained backward compatibility
- Clear service boundaries
- Refactoring across subsystems with documentation
- Slightly less sophisticated but more systematic

---

### Agentic GPT-4o – Improved Metadata Awareness

- Multiple metadata and service abstractions
- Basic validation logic
- Well-structured and compilable output
- Limited depth compared to Claude

---

### Non-Agentic GPT-4o – Minimal Refactoring

- Basic interface extraction only
- No meaningful abstraction or validation logic
- Missed architectural improvement opportunities

---

## Key Observations

### Model Capability Differences
- Claude Sonnet 4.5 showed stronger architectural understanding.
- Both Claude variants identified most manual smells and additional issues.
- GPT-4o demonstrated weaker domain and architectural reasoning.

### Agentic vs Non-Agentic Impact
- For Claude, both variants performed well, with agentic output being more architecturally refined.
- For GPT-4o, agentic clearly outperformed non-agentic, particularly in abstraction and validation.

---

## Practical Recommendation

- **Best Overall Choice**: Non-Agentic Claude Sonnet 4.5  
  - Most comprehensive smell detection
  - High-quality, compilable refactoring
  - Clear documentation and migration guidance

- **Best for Major Redesigns**: Agentic Claude Sonnet 4.5  
  - Strong domain-driven and architectural modeling

- **Best GPT Option**: Agentic GPT-4o  
  - Suitable for basic refactoring and metadata cleanup
  - Not sufficient for deep design smell detection

---

## Contributions

### Task 1
1.1 Jyothi  
1.2 Vaishnavi  
1.3 Yashaswini  

### Task 2
2A Druvitha, Varshitha  
2B Varshitha  

### Task 3
3A Druvitha, Yashaswini  
3B Varshitha  
3C Jyothi, Vaishnavi  

### Task 4
Druvitha  

### Task 5
Vaishnavi  

### Bonus
Varshitha  

---

### Fair Division
The contributions are fairly divided among the team members, with each member participating in multiple tasks. The workload appears balanced, considering the complexity and scope of each task.