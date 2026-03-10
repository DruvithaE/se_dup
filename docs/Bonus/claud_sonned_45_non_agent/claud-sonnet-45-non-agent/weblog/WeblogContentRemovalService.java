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

/**
 * Service responsible for removing weblog content during deletion.
 * Extracted from JPAWeblogManagerImpl.removeWeblogContents() which was a long method with multiple responsibilities.
 * This service coordinates the removal of all weblog-related data across different subsystems.
 */
public interface WeblogContentRemovalService {
    
    /**
     * Remove all content associated with a weblog.
     * This is an orchestration method that delegates to specific removal methods.
     * 
     * @param weblog The weblog whose content should be removed
     * @throws WebloggerException if removal fails
     */
    void removeAllContent(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all tags associated with weblog entries.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removeTags(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all tag aggregates for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removeTagAggregates(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove ping queue entries for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removePingQueueEntries(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove auto-ping configurations for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removeAutoPings(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all templates for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removeTemplates(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all bookmark folders and bookmarks for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removeBookmarks(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all media files and directories for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removeMediaFiles(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all entries for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removeEntries(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all categories for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removeCategories(Weblog weblog) throws WebloggerException;
    
    /**
     * Remove all permissions for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if removal fails
     */
    void removePermissions(Weblog weblog) throws WebloggerException;
}
