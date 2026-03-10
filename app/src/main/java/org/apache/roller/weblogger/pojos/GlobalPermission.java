package org.apache.roller.weblogger.pojos;

import java.security.Permission;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.WebloggerFactory;
import org.apache.roller.weblogger.config.WebloggerConfig;
import org.apache.roller.weblogger.util.Utilities;

/**
 * Represents a permission that applies globally to the entire web application.
 */
public class GlobalPermission extends RollerPermission {

    protected String actions;
    private final GlobalPermissionEvaluator evaluator = new GlobalPermissionEvaluator();

    public static final String LOGIN  = "login";
    public static final String WEBLOG = "weblog";
    public static final String ADMIN  = "admin";

    public GlobalPermission(User user) throws WebloggerException {
        super("GlobalPermission user: " + user.getUserName());
        setActionsAsList(resolveActionsFromRoles(user));
    }

    public GlobalPermission(List<String> actions) throws WebloggerException {
        super("GlobalPermission user: N/A");
        setActionsAsList(actions);
    }

    public GlobalPermission(User user, List<String> actions) throws WebloggerException {
        super("GlobalPermission user: " + user.getUserName());
        setActionsAsList(actions);
    }

    @Override
    public boolean implies(Permission perm) {
        return evaluator.implies(this, perm);
    }

    private List<String> resolveActionsFromRoles(User user) throws WebloggerException {
        List<String> actionsList = new ArrayList<>();
        List<String> roles = WebloggerFactory.getWeblogger()
                .getUserManager()
                .getRoles(user);

        for (String role : roles) {
            String implied = WebloggerConfig.getProperty("role.action." + role);
            if (implied != null) {
                for (String action : Utilities.stringToStringList(implied, ",")) {
                    if (!actionsList.contains(action)) {
                        actionsList.add(action);
                    }
                }
            }
        }
        return actionsList;
    }

    @Override
    public void setActions(String actions) {
        this.actions = actions;
    }

    @Override
    public String getActions() {
        return actions;
    }

    @Override
    public String toString() {
        return "GlobalPermission: " + String.join(" ", getActionsAsList());
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof GlobalPermission)) {
            return false;
        }
        GlobalPermission o = (GlobalPermission) other;
        return new EqualsBuilder()
                .append(getActions(), o.getActions())
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder()
                .append(getActions())
                .toHashCode();
    }
}
