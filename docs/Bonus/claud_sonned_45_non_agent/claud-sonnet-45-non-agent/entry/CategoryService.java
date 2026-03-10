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
import org.apache.roller.weblogger.pojos.WeblogCategory;
import org.apache.roller.weblogger.pojos.Weblog;

import java.util.List;

/**
 * Service for managing weblog categories.
 * Separated from WeblogEntryManager to follow Single Responsibility Principle.
 */
public interface CategoryService {
    
    /**
     * Save a weblog category.
     * 
     * @param category The category to save
     * @throws WebloggerException if save fails or duplicate name exists
     */
    void saveCategory(WeblogCategory category) throws WebloggerException;
    
    /**
     * Delete a weblog category.
     * 
     * @param category The category to delete
     * @throws WebloggerException if deletion fails or category is in use
     */
    void deleteCategory(WeblogCategory category) throws WebloggerException;
    
    /**
     * Get a category by ID.
     * 
     * @param id The category ID
     * @return The category, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogCategory getCategoryById(String id) throws WebloggerException;
    
    /**
     * Get a category by weblog and name.
     * 
     * @param weblog The weblog
     * @param name The category name
     * @return The category, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogCategory getCategoryByName(Weblog weblog, String name) throws WebloggerException;
    
    /**
     * Get all categories for a weblog.
     * 
     * @param weblog The weblog
     * @return List of categories
     * @throws WebloggerException if retrieval fails
     */
    List<WeblogCategory> getCategories(Weblog weblog) throws WebloggerException;
    
    /**
     * Move all entries from one category to another.
     * 
     * @param source The source category
     * @param destination The destination category
     * @throws WebloggerException if move fails
     */
    void moveEntries(WeblogCategory source, WeblogCategory destination) throws WebloggerException;
    
    /**
     * Check if a category name would be a duplicate.
     * 
     * @param category The category to check
     * @return True if duplicate, false otherwise
     * @throws WebloggerException if check fails
     */
    boolean isDuplicateName(WeblogCategory category) throws WebloggerException;
    
    /**
     * Check if a category is in use (has entries or is the blogger category).
     * 
     * @param category The category to check
     * @return True if in use, false otherwise
     * @throws WebloggerException if check fails
     */
    boolean isInUse(WeblogCategory category) throws WebloggerException;
}
