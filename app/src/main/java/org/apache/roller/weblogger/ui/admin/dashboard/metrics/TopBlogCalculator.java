package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.business.WeblogEntryManager;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import java.util.List;

/**
 * Metric Calculator: Top Blog (Most Active)
 * 
 * Identifies the weblog with highest number of published entries.
 */
public class TopBlogCalculator implements MetricCalculator {
    
    private static final Log LOG = LogFactory.getLog(TopBlogCalculator.class);
    private WeblogEntryManager weblogEntryManager;
    
    public TopBlogCalculator(WeblogEntryManager weblogEntryManager) {
        this.weblogEntryManager = weblogEntryManager;
    }
    
    @Override
    public void calculateAndAdd(DashboardMetrics metrics) {
        try {
            String topBlog = fetchTopBlog();
            metrics.addMetric("topBlog", 
                topBlog != null ? topBlog : "No Data Available");
        } catch (Exception e) {
            LOG.error("Error calculating top blog metric", e);
            metrics.addMetric("topBlog", "N/A - Error: " + e.getMessage());
        }
    }
    
    private String fetchTopBlog() {
        try {
            List<Object[]> results = weblogEntryManager.getWeblogsCountByEntries();
            
            if (results == null || results.isEmpty()) {
                LOG.debug("No weblogs with entries found");
                return null;
            }
            
            // Result format: [weblogId, weblogName, weblogHandle, entryCount]
            Object[] topRow = results.get(0);
            String weblogName = (String) topRow[1];
            String weblogHandle = (String) topRow[2];
            long count = ((Number) topRow[3]).longValue();
            
            LOG.info("Top blog: " + weblogName + " (" + weblogHandle + ") with " + count + " entries");
            return weblogName;
            
        } catch (Exception e) {
            LOG.error("Exception in fetchTopBlog", e);
            throw new RuntimeException("Failed to fetch top blog: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String getMetricName() {
        return "Top Blog";
    }
}