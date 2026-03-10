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

package org.apache.roller.weblogger.business.refactored.user;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.refactored.common.DateRange;
import org.apache.roller.weblogger.business.refactored.common.PageRequest;
import org.apache.roller.weblogger.pojos.User;

import java.util.List;
import java.util.Map;

/**
 * Service for querying users.
 * Separated from UserService following Interface Segregation Principle.
 */
public interface UserQueryService {
    
    /**
     * Find users matching criteria.
     * 
     * @param criteria The search criteria
     * @return List of matching users
     * @throws WebloggerException if query fails
     */
    List<User> findUsers(UserSearchCriteria criteria) throws WebloggerException;
    
    /**
     * Get users whose username or email starts with a string.
     * 
     * @param prefix The prefix to match
     * @param enabledOnly If true, return only enabled users
     * @param page Pagination parameters
     * @return List of matching users
     * @throws WebloggerException if query fails
     */
    List<User> getUsersStartingWith(String prefix, Boolean enabledOnly, PageRequest page) 
            throws WebloggerException;
    
    /**
     * Get map of user counts by first letter of username.
     * 
     * @return Map of letter to count
     * @throws WebloggerException if query fails
     */
    Map<String, Long> getUserCountByLetter() throws WebloggerException;
    
    /**
     * Get users whose username starts with a specific letter.
     * 
     * @param letter The starting letter
     * @param page Pagination parameters
     * @return List of matching users
     * @throws WebloggerException if query fails
     */
    List<User> getUsersByLetter(char letter, PageRequest page) throws WebloggerException;
}
