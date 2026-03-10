package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.business.WeblogEntryManager;
import org.apache.roller.weblogger.business.UserManager;
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.pojos.WeblogEntrySearchCriteria;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Metric Calculator: Average Posts Per User
 * 
 * Calculates average number of published entries per active user.
 */
public class AveragePostsCalculator implements MetricCalculator {
    
    private static final Log LOG = LogFactory.getLog(AveragePostsCalculator.class);
    private WeblogEntryManager weblogEntryManager;
    private UserManager userManager;
    
    public AveragePostsCalculator(
            UserManager userManager,
            WeblogEntryManager weblogEntryManager) {
        this.weblogEntryManager = weblogEntryManager;
        this.userManager = userManager;
    }
    
    @Override
    public void calculateAndAdd(DashboardMetrics metrics) {
        try {
            double avgPosts = calculateAveragePosts();
            metrics.addMetric("averagePostsPerUser", 
                String.format("%.2f", avgPosts));
        } catch (Exception e) {
            LOG.error("Error calculating average posts metric", e);
            metrics.addMetric("averagePostsPerUser", "N/A - Error: " + e.getMessage());
        }
    }
    
    private double calculateAveragePosts() {
        try {
            // Get total users
            long totalUsers = userManager.getUserCount();
            if (totalUsers == 0) {
                return 0.0;
            }
            
            // Get total published posts
            WeblogEntrySearchCriteria wesc = new WeblogEntrySearchCriteria();
            wesc.setWeblog(null);
            wesc.setStatus(WeblogEntry.PubStatus.PUBLISHED);
            wesc.setMaxResults(-1);  // Get all
            
            var entries = weblogEntryManager.getWeblogEntries(wesc);
            int totalPosts = entries != null ? entries.size() : 0;
            
            double average = (double) totalPosts / totalUsers;
            
            LOG.info("Average posts per user: " + average + 
                " (Total: " + totalPosts + " posts, " + totalUsers + " users)");
            
            return average;
            
        } catch (Exception e) {
            LOG.error("Exception in calculateAveragePosts", e);
            return 0.0;
        }
    }
    
    @Override
    public String getMetricName() {
        return "Average Posts Per User";
    }
}