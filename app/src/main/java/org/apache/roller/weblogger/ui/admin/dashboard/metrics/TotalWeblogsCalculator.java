package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.business.WeblogManager;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Metric Calculator: Total Weblogs
 * 
 * Fetches total count of active weblogs on the site.
 */
public class TotalWeblogsCalculator implements MetricCalculator {
    
    private static final Log LOG = LogFactory.getLog(TotalWeblogsCalculator.class);
    private WeblogManager weblogManager;
    
    public TotalWeblogsCalculator(WeblogManager weblogManager) {
        this.weblogManager = weblogManager;
    }
    
    @Override
    public void calculateAndAdd(DashboardMetrics metrics) {
        try {
            long totalWeblogs = weblogManager.getWeblogCount();
            metrics.addMetric("totalWeblogs", totalWeblogs);
        } catch (Exception e) {
            LOG.error("Error calculating total weblogs metric", e);
            metrics.addMetric("totalWeblogs", "N/A - Error: " + e.getMessage());
        }
    }
    
    @Override
    public String getMetricName() {
        return "Total Weblogs";
    }
}