package org.apache.roller.weblogger.ui.admin.dashboard.strategy;

import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;

/**
 * Full View Strategy: Shows comprehensive metrics
 * Includes all calculated metrics for detailed analysis
 */
public class FullViewStrategy implements DashboardViewStrategy {
    
    @Override
    public DashboardMetrics buildView(DashboardMetrics rawMetrics) {
        // Return complete metrics as-is
        return rawMetrics;
    }
    
    @Override
    public String getViewName() {
        return "FULL";
    }
}