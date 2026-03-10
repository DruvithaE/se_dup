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
import org.apache.roller.weblogger.business.refactored.common.DateRange;
import org.apache.roller.weblogger.business.refactored.common.PageRequest;
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.User;
import org.apache.roller.weblogger.pojos.StatCount;

import java.util.List;
import java.util.Map;

/**
 * Service interface for querying weblogs.
 * Separated from WeblogService to follow Interface Segregation Principle.
 * Clients that only need to query don't depend on modification methods.
 */
public interface WeblogQueryService {
    
    /**
     * Query weblogs with flexible criteria.
     * Uses builder pattern to eliminate long parameter lists.
     * 
     * @param criteria The search criteria
     * @return List of matching weblogs
     * @throws WebloggerException if query fails
     */
    List<Weblog> findWeblogs(WeblogSearchCriteria criteria) throws WebloggerException;
    
    /**
     * Get weblogs for a specific user.
     * 
     * @param user The user
     * @param enabledOnly If true, return only enabled weblogs
     * @return List of user's weblogs
     * @throws WebloggerException if query fails
     */
    List<Weblog> getWeblogsForUser(User user, boolean enabledOnly) throws WebloggerException;
    
    /**
     * Get users who have access to a weblog.
     * 
     * @param weblog The weblog
     * @param enabledOnly If true, return only enabled users
     * @return List of users with access
     * @throws WebloggerException if query fails
     */
    List<User> getUsersForWeblog(Weblog weblog, boolean enabledOnly) throws WebloggerException;
    
    /**
     * Get weblogs ordered by comment count.
     * 
     * @param dateRange The date range to consider
     * @param page The pagination parameters
     * @return List of stat counts ordered by comment count
     * @throws WebloggerException if query fails
     */
    List<StatCount> getMostCommentedWeblogs(DateRange dateRange, PageRequest page) 
            throws WebloggerException;
    
    /**
     * Get map of weblog counts by first letter of handle.
     * 
     * @return Map of letter to count
     * @throws WebloggerException if query fails
     */
    Map<String, Long> getWeblogCountByLetter() throws WebloggerException;
    
    /**
     * Get weblogs whose handle starts with a specific letter.
     * 
     * @param letter The starting letter
     * @param page The pagination parameters
     * @return List of matching weblogs
     * @throws WebloggerException if query fails
     */
    List<Weblog> getWeblogsByLetter(char letter, PageRequest page) throws WebloggerException;
}
