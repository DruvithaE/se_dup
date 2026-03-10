package org.apache.roller.weblogger.ui.admin.dashboard.strategy;

import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;

/**
 * Minimalist View Strategy: Shows only essential metrics
 * Includes: Total Users, Top Category
 */
public class MinimalistViewStrategy implements DashboardViewStrategy {
    
    @Override
    public DashboardMetrics buildView(DashboardMetrics rawMetrics) {
        DashboardMetrics minimalistView = new DashboardMetrics(
            rawMetrics.getGeneratedByUser()
        );
        
        // Only include essential metrics
        minimalistView.addMetric("totalUsers", rawMetrics.getMetric("totalUsers"));
        minimalistView.addMetric("topCategory", rawMetrics.getMetric("topCategory"));
        
        return minimalistView;
    }
    
    @Override
    public String getViewName() {
        return "MINIMALIST";
    }
}