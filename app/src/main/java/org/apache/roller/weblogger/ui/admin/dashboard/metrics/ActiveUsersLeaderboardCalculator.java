package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.business.WeblogEntryManager;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import java.util.*;

/**
 * Metric Calculator: Top 3 Active Users
 * 
 * Identifies most active users based on posts + comments.
 */
public class ActiveUsersLeaderboardCalculator implements MetricCalculator {
    
    private static final Log LOG = LogFactory.getLog(ActiveUsersLeaderboardCalculator.class);
    private WeblogEntryManager weblogEntryManager;
    
    public ActiveUsersLeaderboardCalculator(WeblogEntryManager weblogEntryManager) {
        this.weblogEntryManager = weblogEntryManager;
    }
    
    @Override
    public void calculateAndAdd(DashboardMetrics metrics) {
        try {
            List<UserActivity> topUsers = fetchTopActiveUsers(3);
            metrics.addMetric("topActiveUsers", topUsers);
        } catch (Exception e) {
            LOG.error("Error calculating active users metric", e);
            metrics.addMetric("topActiveUsers", new ArrayList<>());
        }
    }
    
    private List<UserActivity> fetchTopActiveUsers(int limit) {
        try {
            List<Object[]> results = weblogEntryManager.getUserActivityAggregation();
            
            if (results == null || results.isEmpty()) {
                LOG.debug("No user activity data available");
                return new ArrayList<>();
            }
            
            List<UserActivity> activities = new ArrayList<>();
            
            // Result format: [userId, username, postsCount, commentsCount]
            for (int i = 0; i < Math.min(limit, results.size()); i++) {
                Object[] row = results.get(i);
                String username = (String) row[1];
                long posts = ((Number) row[2]).longValue();
                long comments = ((Number) row[3]).longValue();
                
                activities.add(new UserActivity(username, (int) posts, (int) comments));
                
                LOG.info("Active user #" + (i+1) + ": " + username + 
                    " (Posts: " + posts + ", Comments: " + comments + ")");
            }
            
            return activities;
            
        } catch (Exception e) {
            LOG.error("Exception in fetchTopActiveUsers", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public String getMetricName() {
        return "Top Active Users";
    }
    
    /**
     * Inner class representing user activity metrics
     */
    public static class UserActivity {
        private String username;
        private int posts;
        private int comments;
        
        public UserActivity(String username, int posts, int comments) {
            this.username = username;
            this.posts = posts;
            this.comments = comments;
        }
        
        public String getUsername() { return username; }
        public int getPosts() { return posts; }
        public int getComments() { return comments; }
        public int getTotalActivity() { return posts + comments; }
        
        @Override
        public String toString() {
            return username + " (Posts: " + posts + ", Comments: " + comments + 
                ", Total: " + getTotalActivity() + ")";
        }
    }
}