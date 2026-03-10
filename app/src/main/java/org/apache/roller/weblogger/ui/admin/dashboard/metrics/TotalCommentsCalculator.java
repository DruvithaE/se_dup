package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.business.WeblogEntryManager;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Metric Calculator: Total Comments
 * 
 * Fetches total count of approved comments across all entries.
 */
public class TotalCommentsCalculator implements MetricCalculator {
    
    private static final Log LOG = LogFactory.getLog(TotalCommentsCalculator.class);
    private WeblogEntryManager weblogEntryManager;
    
    public TotalCommentsCalculator(WeblogEntryManager weblogEntryManager) {
        this.weblogEntryManager = weblogEntryManager;
    }
    
    @Override
    public void calculateAndAdd(DashboardMetrics metrics) {
        try {
            long totalComments = weblogEntryManager.getCommentCount();
            metrics.addMetric("totalComments", totalComments);
        } catch (Exception e) {
            LOG.error("Error calculating total comments metric", e);
            metrics.addMetric("totalComments", "N/A - Error: " + e.getMessage());
        }
    }
    
    @Override
    public String getMetricName() {
        return "Total Comments";
    }
}