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
import org.apache.roller.weblogger.pojos.TagStat;
import org.apache.roller.weblogger.pojos.Weblog;

import java.util.Date;
import java.util.List;

/**
 * Service for managing tags and tag aggregates.
 * Separated from WeblogEntryManager to follow Single Responsibility Principle.
 * Handles tag statistics, popular tags, and tag existence checking.
 */
public interface TagService {
    
    /**
     * Get popular tags ordered by usage count.
     * 
     * @param weblog Optional weblog filter (null for all weblogs)
     * @param startDate Optional start date for most recent tag use
     * @param page Pagination parameters
     * @return List of tag statistics
     * @throws WebloggerException if query fails
     */
    List<TagStat> getPopularTags(Weblog weblog, Date startDate, PageRequest page) 
            throws WebloggerException;
    
    /**
     * Get tags matching criteria.
     * 
     * @param weblog Optional weblog filter (null for all weblogs)
     * @param sortBy How to sort ("name" or "count")
     * @param startsWith Optional prefix filter
     * @param page Pagination parameters
     * @return List of tag statistics
     * @throws WebloggerException if query fails
     */
    List<TagStat> getTags(
            Weblog weblog,
            String sortBy,
            String startsWith,
            PageRequest page) throws WebloggerException;
    
    /**
     * Check if a tag combination exists.
     * Returns true only if the intersection of all tags yields results.
     * 
     * @param tags The list of tags to check
     * @param weblog Optional weblog filter
     * @return True if the tag combination exists
     * @throws WebloggerException if check fails
     */
    boolean tagCombinationExists(List<String> tags, Weblog weblog) throws WebloggerException;
    
    /**
     * Update tag count in aggregates when entries are added/removed.
     * Internal method used by entry service when tags change.
     * 
     * @param tagName The tag name
     * @param weblog The weblog
     * @param increment The amount to increment (positive) or decrement (negative)
     * @throws WebloggerException if update fails
     */
    void updateTagCount(String tagName, Weblog weblog, int increment) throws WebloggerException;
}
