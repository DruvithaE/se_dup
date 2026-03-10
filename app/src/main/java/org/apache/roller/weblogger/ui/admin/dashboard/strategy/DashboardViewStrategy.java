package org.apache.roller.weblogger.ui.admin.dashboard.strategy;

import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;

/**
 * Strategy Pattern: Defines different ways to construct and display dashboard
 * Allows runtime switching between view types without modifying
 * client code. 
 */
public interface DashboardViewStrategy {
    /**
     * Build dashboard view based on strategy
     * @param rawMetrics All available metrics
     * @return Filtered metrics suitable for this view
     */
    DashboardMetrics buildView(DashboardMetrics rawMetrics);
    
    String getViewName();
}