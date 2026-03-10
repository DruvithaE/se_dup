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

package org.apache.roller.weblogger.business.refactored.search;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.URLStrategy;
import org.apache.roller.weblogger.business.search.SearchResultList;

/**
 * Service for searching blog content.
 * Refactored from LuceneIndexManager to separate search from indexing.
 * Follows Single Responsibility Principle.
 */
public interface SearchService {
    
    /**
     * Search for blog entries matching criteria.
     * 
     * @param criteria The search criteria
     * @param urlStrategy The URL strategy for result links
     * @return Search results
     * @throws WebloggerException if search fails
     */
    SearchResultList search(SearchCriteria criteria, URLStrategy urlStrategy) throws WebloggerException;
    
    /**
     * Check if search is enabled.
     * 
     * @return True if search is enabled
     */
    boolean isSearchEnabled();
}
