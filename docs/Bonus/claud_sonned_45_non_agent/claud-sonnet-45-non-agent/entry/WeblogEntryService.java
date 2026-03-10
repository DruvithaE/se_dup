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
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.pojos.Weblog;

/**
 * Service for managing weblog entries (CRUD operations).
 * Refactored from JPAWeblogEntryManagerImpl to separate entry management from other concerns.
 * Follows Single Responsibility Principle by focusing only on entry lifecycle.
 */
public interface WeblogEntryService {
    
    /**
     * Save a weblog entry.
     * Handles anchor generation, tag updates, scheduling, and ping queue updates.
     * 
     * @param entry The entry to save
     * @throws WebloggerException if save fails
     */
    void saveEntry(WeblogEntry entry) throws WebloggerException;
    
    /**
     * Delete a weblog entry and all associated data (comments, tags, attributes).
     * 
     * @param entry The entry to delete
     * @throws WebloggerException if deletion fails
     */
    void deleteEntry(WeblogEntry entry) throws WebloggerException;
    
    /**
     * Get an entry by its unique ID.
     * 
     * @param id The entry ID
     * @return The entry, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogEntry getEntryById(String id) throws WebloggerException;
    
    /**
     * Get an entry by its anchor.
     * 
     * @param weblog The weblog
     * @param anchor The entry anchor
     * @return The entry, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogEntry getEntryByAnchor(Weblog weblog, String anchor) throws WebloggerException;
    
    /**
     * Generate a unique anchor for an entry.
     * 
     * @param entry The entry
     * @return A unique anchor string
     * @throws WebloggerException if generation fails
     */
    String generateUniqueAnchor(WeblogEntry entry) throws WebloggerException;
    
    /**
     * Get count of all entries site-wide.
     * 
     * @return The count of entries
     * @throws WebloggerException if count fails
     */
    long getEntryCount() throws WebloggerException;
    
    /**
     * Get count of entries for a specific weblog.
     * 
     * @param weblog The weblog
     * @return The count of entries
     * @throws WebloggerException if count fails
     */
    long getEntryCount(Weblog weblog) throws WebloggerException;
}
