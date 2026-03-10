package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.business.WeblogEntryManager;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import java.util.List;

/**
 * Metric Calculator: Top Category
 * 
 * Calculates the category with the highest number of published entries.
 */
public class TopCategoryCalculator implements MetricCalculator {
    
    private static final Log LOG = LogFactory.getLog(TopCategoryCalculator.class);
    private WeblogEntryManager weblogEntryManager;
    
    public TopCategoryCalculator(WeblogEntryManager weblogEntryManager) {
        this.weblogEntryManager = weblogEntryManager;
    }
    
    @Override
    public void calculateAndAdd(DashboardMetrics metrics) {
        try {
            String topCategory = fetchTopCategory();
            metrics.addMetric("topCategory", 
                topCategory != null ? topCategory : "No Data Available");
        } catch (Exception e) {
            LOG.error("Error calculating top category metric", e);
            metrics.addMetric("topCategory", "N/A - Error: " + e.getMessage());
        }
    }
    
    private String fetchTopCategory() {
        try {
            List<Object[]> results = weblogEntryManager.getEntriesCountByCategory();
            
            if (results == null || results.isEmpty()) {
                LOG.debug("No published entries found for top category");
                return null;
            }
            
            // First result has highest count (due to ORDER BY DESC)
            Object[] topRow = results.get(0);
            String categoryName = (String) topRow[0];
            long count = ((Number) topRow[1]).longValue();
            
            LOG.info("Top category: " + categoryName + " with " + count + " entries");
            return categoryName;
            
        } catch (Exception e) {
            LOG.error("Exception in fetchTopCategory", e);
            throw new RuntimeException("Failed to fetch top category: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String getMetricName() {
        return "Top Category";
    }
}