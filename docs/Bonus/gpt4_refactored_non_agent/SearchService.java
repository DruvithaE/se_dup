package org.apache.roller.weblogger.business.refactored.search;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.search.SearchResultList;

/**
 * Service for searching blog content.
 */
public interface SearchService {

    /**
     * Search for blog entries matching criteria.
     * @param criteria The search criteria
     * @return Search results
     * @throws WebloggerException if search fails
     */
    SearchResultList search(SearchCriteria criteria) throws WebloggerException;

    /**
     * Check if search is enabled.
     * @return True if search is enabled
     */
    boolean isSearchEnabled();
}