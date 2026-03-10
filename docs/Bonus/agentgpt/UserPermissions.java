package org.apache.roller.weblogger.pojos;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.WebloggerFactory;
import org.apache.roller.weblogger.pojos.GlobalPermission;

import java.util.Collections;
import java.util.List;

/**
 * Handles permission-related logic for a user.
 */
public class UserPermissions {

    private final User user;

    public UserPermissions(User user) {
        this.user = user;
    }

    /**
     * Checks if the user has a specific global permission.
     *
     * @param action The action to check.
     * @return True if the user has the permission, false otherwise.
     */
    public boolean hasGlobalPermission(String action) {
        return hasGlobalPermissions(Collections.singletonList(action));
    }

    /**
     * Checks if the user has all specified global permissions.
     *
     * @param actions The list of actions to check.
     * @return True if the user has all permissions, false otherwise.
     */
    public boolean hasGlobalPermissions(List<String> actions) {
        try {
            GlobalPermission perm = new GlobalPermission(actions);
            return WebloggerFactory.getWeblogger().getUserManager().checkPermission(perm, user);
        } catch (WebloggerException ex) {
            return false;
        }
    }
}