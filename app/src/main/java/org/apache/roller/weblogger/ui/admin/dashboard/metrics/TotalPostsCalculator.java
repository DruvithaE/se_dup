package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import java.util.*;

import org.apache.roller.weblogger.business.WeblogEntryManager;
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.pojos.WeblogEntrySearchCriteria;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Metric Calculator: Total Posts
 * 
 * Fetches total count of published weblog entries across all weblogs.
 */
public class TotalPostsCalculator implements MetricCalculator {
    
    private static final Log LOG = LogFactory.getLog(TotalPostsCalculator.class);
    private WeblogEntryManager weblogEntryManager;
    
    public TotalPostsCalculator(WeblogEntryManager weblogEntryManager) {
        this.weblogEntryManager = weblogEntryManager;
    }
    
    @Override
    public void calculateAndAdd(DashboardMetrics metrics) {
        try {
            // Use search criteria to count only published entries
            WeblogEntrySearchCriteria wesc = new WeblogEntrySearchCriteria();
            wesc.setWeblog(null);  // All weblogs
            wesc.setStatus(WeblogEntry.PubStatus.PUBLISHED);
            wesc.setMaxResults(0);
            
            // Count is obtained from query result size
            List<WeblogEntry> entries = weblogEntryManager.getWeblogEntries(wesc);
            int totalPosts = entries != null ? entries.size() : 0;
            
            metrics.addMetric("totalPosts", totalPosts);
        } catch (Exception e) {
            LOG.error("Error calculating total posts metric", e);
            metrics.addMetric("totalPosts", "N/A - Error: " + e.getClass().getName());
            }
    }
    
    @Override
    public String getMetricName() {
        return "Total Posts";
    }
}