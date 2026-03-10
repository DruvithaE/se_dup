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
 * Service for managing users (CRUD operations).
 * Refactored from JPAUserManagerImpl to separate user management from roles and permissions.
 * Follows Single Responsibility Principle.
 */
public interface UserService {
    
    /**
     * Create a new user.
     * Automatically assigns appropriate roles based on configuration.
     * 
     * @param user The user to create
     * @throws WebloggerException if creation fails or username is duplicate
     */
    void createUser(User user) throws WebloggerException;
    
    /**
     * Update an existing user.
     * 
     * @param user The user to update
     * @throws WebloggerException if update fails
     */
    void updateUser(User user) throws WebloggerException;
    
    /**
     * Delete a user and all associated permissions.
     * 
     * @param user The user to delete
     * @throws WebloggerException if deletion fails
     */
    void deleteUser(User user) throws WebloggerException;
    
    /**
     * Get a user by ID.
     * 
     * @param id The user ID
     * @return The user, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    User getUserById(String id) throws WebloggerException;
    
    /**
     * Get a user by username.
     * Default behavior returns only enabled users.
     * 
     * @param username The username
     * @return The user, or null if not found or disabled
     * @throws WebloggerException if retrieval fails
     */
    User getUserByUsername(String username) throws WebloggerException;
    
    /**
     * Get a user by username with specific enabled status.
     * 
     * @param username The username
     * @param enabledOnly If true, return only enabled users; if false, only disabled; if null, any
     * @return The user, or null if not found or doesn't match enabled status
     * @throws WebloggerException if retrieval fails
     */
    User getUserByUsername(String username, Boolean enabledOnly) throws WebloggerException;
    
    /**
     * Get a user by OpenID URL.
     * 
     * @param openIdUrl The OpenID URL
     * @return The user, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    User getUserByOpenId(String openIdUrl) throws WebloggerException;
    
    /**
     * Get a user by activation code.
     * 
     * @param activationCode The activation code
     * @return The user, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    User getUserByActivationCode(String activationCode) throws WebloggerException;
    
    /**
     * Get count of enabled users.
     * 
     * @return The count
     * @throws WebloggerException if count fails
     */
    long getUserCount() throws WebloggerException;
}
