package org.apache.roller.weblogger.ui.admin.dashboard;

import org.apache.roller.weblogger.business.*;
import org.apache.roller.weblogger.ui.admin.dashboard.builder.DashboardBuilder;
import org.apache.roller.weblogger.ui.admin.dashboard.metrics.MetricCalculatorFactory;
import org.apache.roller.weblogger.ui.admin.dashboard.strategy.*;
import java.util.*;

/**
 * Main Dashboard Service - Orchestrates dashboard creation and view management
 * Uses Builder, Strategy, and Factory patterns for flexible dashboard configuration
 */
public class DashboardService {
    
    private final MetricCalculatorFactory factory;
    
    public DashboardService(
            UserManager userManager,
            WeblogManager weblogManager,
            WeblogEntryManager weblogEntryManager) {
        this.factory = new MetricCalculatorFactory(
            userManager,
            weblogManager,
            weblogEntryManager
        );
    }
    
    /**
     * Generate Minimalist Dashboard View
     * Shows only essential metrics: Total Users, Top Category
     */
    public DashboardMetrics generateMinimalistView(String adminUsername) {
        DashboardMetrics dashboard = new DashboardBuilder(adminUsername, factory)
            .withMetrics(
                MetricCalculatorFactory.MetricType.TOTAL_USERS,
                MetricCalculatorFactory.MetricType.TOP_CATEGORY
            )
            .withViewStrategy(new MinimalistViewStrategy())
            .build();
        
        return dashboard;
    }
    
    /**
     * Generate Full Dashboard View
     * Shows all metrics for comprehensive analysis
     */
    public DashboardMetrics generateFullView(String adminUsername) {
        DashboardMetrics dashboard = new DashboardBuilder(adminUsername, factory)
            .withMetrics(
                MetricCalculatorFactory.MetricType.TOTAL_USERS,
                MetricCalculatorFactory.MetricType.TOTAL_WEBLOGS,
                MetricCalculatorFactory.MetricType.TOTAL_POSTS,
                MetricCalculatorFactory.MetricType.TOTAL_COMMENTS,
                MetricCalculatorFactory.MetricType.TOP_CATEGORY,
                MetricCalculatorFactory.MetricType.TOP_BLOG,
                MetricCalculatorFactory.MetricType.ACTIVE_USERS,
                MetricCalculatorFactory.MetricType.AVERAGE_POSTS_PER_USER
            )
            .withViewStrategy(new FullViewStrategy())
            .build();
        
        return dashboard;
    }
    
    /**
     * Generate custom dashboard view with selected metrics
     */
    public DashboardMetrics generateCustomView(
            String adminUsername,
            List<MetricCalculatorFactory.MetricType> metrics,
            DashboardViewStrategy viewStrategy) {
        
        DashboardBuilder builder = new DashboardBuilder(adminUsername, factory);
        for (MetricCalculatorFactory.MetricType metric : metrics) {
            builder.withMetric(metric);
        }
        
        DashboardMetrics dashboard = builder
            .withViewStrategy(viewStrategy)
            .build();
        
        return dashboard;
    }
}