package org.apache.roller.weblogger.business.refactored.user;

/**
 * Service for managing user roles and permissions.
 */
public interface RoleService {

    /**
     * Assign a role to a user.
     * @param userId The ID of the user
     * @param role The role to assign
     */
    void assignRole(String userId, String role);

    /**
     * Remove a role from a user.
     * @param userId The ID of the user
     * @param role The role to remove
     */
    void removeRole(String userId, String role);
}