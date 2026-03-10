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
import org.apache.roller.weblogger.pojos.RollerPermission;
import org.apache.roller.weblogger.pojos.WeblogPermission;
import org.apache.roller.weblogger.pojos.User;
import org.apache.roller.weblogger.pojos.Weblog;

import java.util.List;

/**
 * Service for managing weblog-specific permissions.
 * Separated from UserManager to follow Single Responsibility Principle.
 * Uses Strategy pattern for permission checking instead of complex conditionals.
 */
public interface PermissionService {
    
    /**
     * Check if a user has a specific permission.
     * Uses permission hierarchy and implication rules.
     * 
     * @param permission The permission to check
     * @param user The user
     * @return True if user has the permission
     * @throws WebloggerException if check fails
     */
    boolean hasPermission(RollerPermission permission, User user) throws WebloggerException;
    
    /**
     * Grant weblog permission to a user.
     * If permission already exists, adds new actions to it.
     * 
     * @param weblog The weblog
     * @param user The user
     * @param actions The actions to grant
     * @throws WebloggerException if grant fails
     */
    void grantPermission(Weblog weblog, User user, List<String> actions) throws WebloggerException;
    
    /**
     * Grant weblog permission as pending (requires confirmation).
     * 
     * @param weblog The weblog
     * @param user The user
     * @param actions The actions to grant
     * @throws WebloggerException if grant fails or permission already exists
     */
    void grantPendingPermission(Weblog weblog, User user, List<String> actions) 
            throws WebloggerException;
    
    /**
     * Confirm a pending permission.
     * 
     * @param weblog The weblog
     * @param user The user
     * @throws WebloggerException if confirmation fails or permission not found
     */
    void confirmPermission(Weblog weblog, User user) throws WebloggerException;
    
    /**
     * Decline a pending permission.
     * 
     * @param weblog The weblog
     * @param user The user
     * @throws WebloggerException if decline fails or permission not found
     */
    void declinePermission(Weblog weblog, User user) throws WebloggerException;
    
    /**
     * Revoke specific actions from a user's weblog permission.
     * If no actions remain, removes the permission entirely.
     * 
     * @param weblog The weblog
     * @param user The user
     * @param actions The actions to revoke
     * @throws WebloggerException if revoke fails
     */
    void revokePermission(Weblog weblog, User user, List<String> actions) throws WebloggerException;
    
    /**
     * Get a user's permission for a weblog (confirmed permissions only).
     * 
     * @param weblog The weblog
     * @param user The user
     * @return The permission, or null if none
     * @throws WebloggerException if retrieval fails
     */
    WeblogPermission getPermission(Weblog weblog, User user) throws WebloggerException;
    
    /**
     * Get a user's permission for a weblog (including pending).
     * 
     * @param weblog The weblog
     * @param user The user
     * @return The permission, or null if none
     * @throws WebloggerException if retrieval fails
     */
    WeblogPermission getPermissionIncludingPending(Weblog weblog, User user) 
            throws WebloggerException;
    
    /**
     * Get all permissions for a user.
     * 
     * @param user The user
     * @return List of permissions
     * @throws WebloggerException if retrieval fails
     */
    List<WeblogPermission> getPermissionsForUser(User user) throws WebloggerException;
    
    /**
     * Get all pending permissions for a user.
     * 
     * @param user The user
     * @return List of pending permissions
     * @throws WebloggerException if retrieval fails
     */
    List<WeblogPermission> getPendingPermissionsForUser(User user) throws WebloggerException;
    
    /**
     * Get all permissions for a weblog.
     * 
     * @param weblog The weblog
     * @return List of permissions
     * @throws WebloggerException if retrieval fails
     */
    List<WeblogPermission> getPermissionsForWeblog(Weblog weblog) throws WebloggerException;
    
    /**
     * Get all pending permissions for a weblog.
     * 
     * @param weblog The weblog
     * @return List of pending permissions
     * @throws WebloggerException if retrieval fails
     */
    List<WeblogPermission> getPendingPermissionsForWeblog(Weblog weblog) throws WebloggerException;
    
    /**
     * Get all permissions (pending and confirmed) for a weblog.
     * 
     * @param weblog The weblog
     * @return List of all permissions
     * @throws WebloggerException if retrieval fails
     */
    List<WeblogPermission> getAllPermissionsForWeblog(Weblog weblog) throws WebloggerException;
}
