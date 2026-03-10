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
import org.apache.roller.weblogger.pojos.WeblogEntryComment;
import org.apache.roller.weblogger.pojos.WeblogEntryComment.ApprovalStatus;
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.pojos.Weblog;

import java.util.Date;
import java.util.List;

/**
 * Service for managing weblog entry comments.
 * Separated from WeblogEntryManager to follow Single Responsibility Principle.
 */
public interface CommentService {
    
    /**
     * Save a comment.
     * 
     * @param comment The comment to save
     * @throws WebloggerException if save fails
     */
    void saveComment(WeblogEntryComment comment) throws WebloggerException;
    
    /**
     * Delete a comment.
     * 
     * @param comment The comment to delete
     * @throws WebloggerException if deletion fails
     */
    void deleteComment(WeblogEntryComment comment) throws WebloggerException;
    
    /**
     * Get a comment by ID.
     * 
     * @param id The comment ID
     * @return The comment, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogEntryComment getCommentById(String id) throws WebloggerException;
    
    /**
     * Find comments matching criteria.
     * 
     * @param criteria The search criteria
     * @return List of matching comments
     * @throws WebloggerException if query fails
     */
    List<WeblogEntryComment> findComments(CommentSearchCriteria criteria) throws WebloggerException;
    
    /**
     * Delete all comments matching criteria.
     * 
     * @param weblog Optional weblog filter
     * @param entry Optional entry filter
     * @param searchText Optional text filter
     * @param startDate Optional start date
     * @param endDate Optional end date
     * @param status Optional status filter
     * @return Number of comments deleted
     * @throws WebloggerException if deletion fails
     */
    int deleteMatchingComments(
            Weblog weblog,
            WeblogEntry entry,
            String searchText,
            Date startDate,
            Date endDate,
            ApprovalStatus status) throws WebloggerException;
    
    /**
     * Apply default comment settings from weblog to all its entries.
     * 
     * @param weblog The weblog
     * @throws WebloggerException if update fails
     */
    void applyCommentDefaultsToEntries(Weblog weblog) throws WebloggerException;
    
    /**
     * Get count of all comments site-wide.
     * 
     * @return The count of comments
     * @throws WebloggerException if count fails
     */
    long getCommentCount() throws WebloggerException;
    
    /**
     * Get count of comments for a specific weblog.
     * 
     * @param weblog The weblog
     * @return The count of comments
     * @throws WebloggerException if count fails
     */
    long getCommentCount(Weblog weblog) throws WebloggerException;
}
