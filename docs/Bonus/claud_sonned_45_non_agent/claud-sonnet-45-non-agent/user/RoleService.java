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
import org.apache.roller.weblogger.pojos.User;

import java.util.List;

/**
 * Service for managing user roles.
 * Separated from UserManager to follow Single Responsibility Principle.
 * Note: In refactored code, roles should be replaced with permissions where possible.
 * This service exists for backward compatibility.
 */
public interface RoleService {
    
    /**
     * Grant a role to a user.
     * 
     * @param roleName The role name (e.g., "editor", "admin")
     * @param user The user
     * @throws WebloggerException if grant fails
     */
    void grantRole(String roleName, User user) throws WebloggerException;
    
    /**
     * Revoke a role from a user.
     * 
     * @param roleName The role name
     * @param user The user
     * @throws WebloggerException if revoke fails or role not found
     */
    void revokeRole(String roleName, User user) throws WebloggerException;
    
    /**
     * Check if a user has a specific role.
     * 
     * @param roleName The role name
     * @param user The user
     * @return True if user has the role
     * @throws WebloggerException if check fails
     * @deprecated Use PermissionService.hasPermission() instead
     */
    @Deprecated
    boolean hasRole(String roleName, User user) throws WebloggerException;
    
    /**
     * Get all roles for a user.
     * 
     * @param user The user
     * @return List of role names
     * @throws WebloggerException if retrieval fails
     * @deprecated Use PermissionService methods instead
     */
    @Deprecated
    List<String> getRoles(User user) throws WebloggerException;
}
