package org.apache.roller.weblogger.ui.admin.dashboard.metrics;

import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;

public interface MetricCalculator {
    /**
     * Calculate a specific metric
     */
    void calculateAndAdd(DashboardMetrics metrics);
    
    String getMetricName();
}