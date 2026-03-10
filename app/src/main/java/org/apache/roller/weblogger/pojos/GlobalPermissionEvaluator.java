package org.apache.roller.weblogger.pojos;

import java.security.Permission;

public class GlobalPermissionEvaluator {

    boolean implies(GlobalPermission source, Permission target) {

        if (source.getActionsAsList().isEmpty()) {
            return false;
        }

        if (target instanceof WeblogPermission) {
            return source.hasAction(GlobalPermission.ADMIN);
        }

        if (!(target instanceof RollerPermission)) {
            return false;
        }

        RollerPermission rperm = (RollerPermission) target;

        if (source.hasAction(GlobalPermission.ADMIN)) {
            return true;
        }

        if (source.hasAction(GlobalPermission.WEBLOG)) {
            return !rperm.getActionsAsList().contains(GlobalPermission.ADMIN);
        }

        if (source.hasAction(GlobalPermission.LOGIN)) {
            return rperm.getActionsAsList().stream()
                    .noneMatch(a -> a.equals(GlobalPermission.WEBLOG)
                                 || a.equals(GlobalPermission.ADMIN));
        }

        return false;
    }
}
