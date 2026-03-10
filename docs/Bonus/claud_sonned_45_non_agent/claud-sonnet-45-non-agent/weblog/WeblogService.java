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

package org.apache.roller.weblogger.business.refactored.weblog;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.User;

/**
 * Service interface for core weblog operations (CRUD).
 * Refactored from JPAWeblogManagerImpl to follow Single Responsibility Principle.
 * This service handles only weblog lifecycle management.
 */
public interface WeblogService {
    
    /**
     * Create a new weblog with all required initial content (categories, bookmarks, permissions).
     * Extracted from addWeblog() to separate creation logic from content initialization.
     * 
     * @param weblog The weblog to create
     * @throws WebloggerException if creation fails
     */
    void createWeblog(Weblog weblog) throws WebloggerException;
    
    /**
     * Update an existing weblog.
     * 
     * @param weblog The weblog to update
     * @throws WebloggerException if update fails
     */
    void updateWeblog(Weblog weblog) throws WebloggerException;
    
    /**
     * Delete a weblog and all its associated content.
     * Delegates to WeblogContentRemovalService for actual deletion.
     * 
     * @param weblog The weblog to delete
     * @throws WebloggerException if deletion fails
     */
    void deleteWeblog(Weblog weblog) throws WebloggerException;
    
    /**
     * Get a weblog by its unique identifier.
     * 
     * @param id The weblog ID
     * @return The weblog, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    Weblog getWeblogById(String id) throws WebloggerException;
    
    /**
     * Get a weblog by its handle.
     * 
     * @param handle The weblog handle
     * @param visibleOnly If true, return only visible weblogs
     * @return The weblog, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    Weblog getWeblogByHandle(String handle, boolean visibleOnly) throws WebloggerException;
    
    /**
     * Get the count of all active weblogs.
     * 
     * @return The count of active weblogs
     * @throws WebloggerException if count fails
     */
    long getWeblogCount() throws WebloggerException;
}
