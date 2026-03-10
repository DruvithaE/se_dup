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
 * Service responsible for initializing new weblogs with default content.
 * Extracted from JPAWeblogManagerImpl.addWeblogContents().
 * Focuses on setting up default categories, bookmarks, permissions, and media directories.
 */
public interface WeblogInitializationService {
    
    /**
     * Initialize a new weblog with all default content.
     * 
     * @param weblog The newly created weblog
     * @throws WebloggerException if initialization fails
     */
    void initializeWeblogContent(Weblog weblog) throws WebloggerException;
    
    /**
     * Create and assign default categories for the weblog.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if category creation fails
     */
    void createDefaultCategories(Weblog weblog) throws WebloggerException;
    
    /**
     * Create default bookmark folder with bookmarks from configuration.
     * 
     * @param weblog The weblog  
     * @throws WebloggerException if bookmark creation fails
     */
    void createDefaultBookmarks(Weblog weblog) throws WebloggerException;
    
    /**
     * Grant admin permission to the weblog creator.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if permission grant fails
     */
    void grantCreatorPermission(Weblog weblog) throws WebloggerException;
    
    /**
     * Create default media file directory.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if directory creation fails
     */
    void createDefaultMediaDirectory(Weblog weblog) throws WebloggerException;
    
    /**
     * Configure auto-enabled ping targets.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if ping target configuration fails
     */
    void configureAutoPingTargets(Weblog weblog) throws WebloggerException;
}
