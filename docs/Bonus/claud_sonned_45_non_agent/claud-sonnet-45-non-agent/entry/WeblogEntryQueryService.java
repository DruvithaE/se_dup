/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  The ASF licenses this file to You
 * under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.roller.weblogger.business.refactored.entry;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.refactored.common.PageRequest;
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.StatCount;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Service for querying weblog entries.
 * Separated from WeblogEntryService following Interface Segregation Principle.
 * Provides read-only operations for finding and analyzing entries.
 */
public interface WeblogEntryQueryService {
    
    /**
     * Query entries using flexible search criteria.
     * 
     * @param criteria The search criteria
     * @return List of matching entries
     * @throws WebloggerException if query fails
     */
    List<WeblogEntry> findEntries(EntrySearchCriteria criteria) throws WebloggerException;
    
    /**
     * Get entries grouped by publication date.
     * 
     * @param criteria The search criteria
     * @return Map of date to list of entries
     * @throws WebloggerException if query fails
     */
    Map<Date, List<WeblogEntry>> getEntriesGroupedByDate(EntrySearchCriteria criteria) 
            throws WebloggerException;
    
    /**
     * Get date strings for entries (for calendar views).
     * 
     * @param criteria The search criteria
     * @return Map of date to date string (YYYYMMDD format)
     * @throws WebloggerException if query fails
     */
    Map<Date, String> getEntryDateStrings(EntrySearchCriteria criteria) throws WebloggerException;
    
    /**
     * Get entries pinned to the main page.
     * 
     * @param max Maximum number to return (null for all)
     * @return List of pinned entries
     * @throws WebloggerException if query fails
     */
    List<WeblogEntry> getPinnedEntries(Integer max) throws WebloggerException;
    
    /**
     * Get the chronologically next entry after the given entry.
     * 
     * @param current The current entry
     * @param categoryName Optional category filter
     * @param locale Optional locale filter
     * @return The next entry, or null
     * @throws WebloggerException if query fails
     */
    WeblogEntry getNextEntry(WeblogEntry current, String categoryName, String locale) 
            throws WebloggerException;
    
    /**
     * Get the chronologically previous entry before the given entry.
     * 
     * @param current The current entry
     * @param categoryName Optional category filter
     * @param locale Optional locale filter
     * @return The previous entry, or null
     * @throws WebloggerException if query fails
     */
    WeblogEntry getPreviousEntry(WeblogEntry current, String categoryName, String locale) 
            throws WebloggerException;
    
    /**
     * Get entries ordered by number of comments.
     * 
     * @param weblog Optional weblog filter (null for all weblogs)
     * @param startDate Optional start date
     * @param endDate Optional end date
     * @param page Pagination parameters
     * @return List of stat counts
     * @throws WebloggerException if query fails
     */
    List<StatCount> getMostCommentedEntries(
            Weblog weblog,
            Date startDate,
            Date endDate,
            PageRequest page) throws WebloggerException;
}
