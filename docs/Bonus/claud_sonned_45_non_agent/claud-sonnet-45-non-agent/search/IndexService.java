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
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.WeblogEntry;

/**
 * Service for managing search indexes.
 * Refactored from LuceneIndexManager to separate indexing operations from search.
 * Follows Single Responsibility Principle.
 */
public interface IndexService {
    
    /**
     * Add an entry to the search index.
     * Operation is asynchronous and runs in background.
     * 
     * @param entry The entry to add
     * @throws WebloggerException if operation fails
     */
    void addEntry(WeblogEntry entry) throws WebloggerException;
    
    /**
     * Re-index an entry (update existing index).
     * Operation is asynchronous and runs in background.
     * 
     * @param entry The entry to re-index
     * @throws WebloggerException if operation fails
     */
    void reindexEntry(WeblogEntry entry) throws WebloggerException;
    
    /**
     * Remove an entry from the search index.
     * Operation is synchronous for consistency.
     * 
     * @param entry The entry to remove
     * @throws WebloggerException if operation fails
     */
    void removeEntry(WeblogEntry entry) throws WebloggerException;
    
    /**
     * Rebuild the entire index for a weblog.
     * Operation is asynchronous and runs in background.
     * 
     * @param weblog The weblog to rebuild (null for all weblogs)
     * @throws WebloggerException if operation fails
     */
    void rebuildIndex(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all index data for a weblog.
     * Operation is asynchronous and runs in background.
     * 
     * @param weblog The weblog to remove from index
     * @throws WebloggerException if operation fails
     */
    void removeWeblogFromIndex(Weblog weblog) throws WebloggerException;
}
