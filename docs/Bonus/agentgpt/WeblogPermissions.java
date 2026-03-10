package org.apache.roller.weblogger.pojos;

import org.apache.roller.weblogger.business.UserManager;
import org.apache.roller.weblogger.business.WebloggerFactory;
import org.apache.roller.weblogger.pojos.User;
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.WeblogPermission;
import org.apache.roller.weblogger.util.WebloggerException;

import java.util.Collections;
import java.util.List;

/**
 * Handles permission-related logic for a weblog.
 */
public class WeblogPermissions {

    private final Weblog weblog;

    public WeblogPermissions(Weblog weblog) {
        this.weblog = weblog;
    }

    /**
     * Returns true if user has all permission actions specified.
     */
    public boolean hasUserPermission(User user, String action) {
        return hasUserPermissions(user, Collections.singletonList(action));
    }

    /**
     * Returns true if user has all permissions actions specified in the weblog.
     */
    public boolean hasUserPermissions(User user, List<String> actions) {
        try {
            // look for user in website's permissions
            UserManager umgr = WebloggerFactory.getWeblogger().getUserManager();
            WeblogPermission userPerms = new WeblogPermission(weblog, user, actions);
            return umgr.checkPermission(userPerms, user);

        } catch (WebloggerException ex) {
            // something is going seriously wrong, not much we can do here
            System.err.println("ERROR checking user permission: " + ex.getMessage());
        }
        return false;
    }
}