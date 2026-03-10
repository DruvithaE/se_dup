package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.business.UserManager;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Metric Calculator: Total Users
 * 
 * Fetches total count of users in the system.
 */
public class TotalUsersCalculator implements MetricCalculator {
    
    private static final Log LOG = LogFactory.getLog(TotalUsersCalculator.class);
    private UserManager userManager;
    
    public TotalUsersCalculator(UserManager userManager) {
        this.userManager = userManager;
    }
    
    @Override
    public void calculateAndAdd(DashboardMetrics metrics) {
        try {
            long totalUsers = userManager.getUserCount();
            metrics.addMetric("totalUsers", totalUsers);
        } catch (Exception e) {
            LOG.error("Error calculating total users metric", e);
            metrics.addMetric("totalUsers", "N/A - Error: " + e.getMessage());
        }
    }
    
    @Override
    public String getMetricName() {
        return "Total Users";
    }
}