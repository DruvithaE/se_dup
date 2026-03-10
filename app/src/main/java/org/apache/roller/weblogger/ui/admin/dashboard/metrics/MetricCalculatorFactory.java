package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.business.*;

/**
 * Factory Pattern: Creates appropriate metric calculator instances
 */
public class MetricCalculatorFactory {
    
    private UserManager userManager;
    private WeblogManager weblogManager;
    private WeblogEntryManager weblogEntryManager;
    
    public MetricCalculatorFactory(
            UserManager userManager,
            WeblogManager weblogManager,
            WeblogEntryManager WeblogEntryManager) {
        this.userManager = userManager;
        this.weblogManager = weblogManager;
        this.weblogEntryManager = weblogEntryManager;
    }
    
    /**
     * Factory method to create metric calculators
     */
    public MetricCalculator createCalculator(MetricType type) {
        switch (type) {
            case TOTAL_USERS:
                return new TotalUsersCalculator(userManager);
            case TOTAL_WEBLOGS:
                return new TotalWeblogsCalculator(weblogManager);
            case TOTAL_POSTS:
                return new TotalPostsCalculator(weblogEntryManager);
            case TOTAL_COMMENTS:
                return new TotalCommentsCalculator(weblogEntryManager);
            case TOP_CATEGORY:
                return new TopCategoryCalculator(weblogEntryManager);
            case TOP_BLOG:
                return new TopBlogCalculator(weblogEntryManager);
            case ACTIVE_USERS:
                return new ActiveUsersLeaderboardCalculator(weblogEntryManager);
            case AVERAGE_POSTS_PER_USER:
                return new AveragePostsCalculator(userManager, weblogEntryManager);
            default:
                throw new IllegalArgumentException("Unknown metric type: " + type);
        }
    }
    
    public enum MetricType {
        TOTAL_USERS,
        TOTAL_WEBLOGS,
        TOTAL_POSTS,
        TOTAL_COMMENTS,
        TOP_CATEGORY,
        TOP_BLOG,
        ACTIVE_USERS,
        AVERAGE_POSTS_PER_USER
    }
}