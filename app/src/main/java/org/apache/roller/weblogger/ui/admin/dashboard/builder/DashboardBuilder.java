package org.apache.roller.weblogger.ui.admin.dashboard.builder;

import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.roller.weblogger.ui.admin.dashboard.metrics.MetricCalculatorFactory;
import org.apache.roller.weblogger.ui.admin.dashboard.strategy.DashboardViewStrategy;
import java.util.*;

/**
 * Builder Pattern: Constructs complex dashboard configurations
 * 
 * Dashboard creation involves multiple steps and configurations.
 */
public class DashboardBuilder {
    
    private final String generatedByUser;
    private final MetricCalculatorFactory factory;
    private final List<MetricCalculatorFactory.MetricType> metricsToInclude;
    private DashboardViewStrategy viewStrategy;
    
    public DashboardBuilder(String generatedByUser, MetricCalculatorFactory factory) {
        this.generatedByUser = generatedByUser;
        this.factory = factory;
        this.metricsToInclude = new ArrayList<>();
    }
    
    /**
     * Add a single metric to the dashboard
     */
    public DashboardBuilder withMetric(MetricCalculatorFactory.MetricType metricType) {
        this.metricsToInclude.add(metricType);
        return this;
    }
    
    /**
     * Add multiple metrics to the dashboard
     */
    public DashboardBuilder withMetrics(MetricCalculatorFactory.MetricType... metricTypes) {
        for (MetricCalculatorFactory.MetricType type : metricTypes) {
            this.metricsToInclude.add(type);
        }
        return this;
    }
    
    /**
     * Set the view strategy (Minimalist or Full)
     */
    public DashboardBuilder withViewStrategy(DashboardViewStrategy strategy) {
        this.viewStrategy = strategy;
        return this;
    }
    
    /**
     * Build the complete dashboard
     * Validates configuration and applies view strategy
     */
    public DashboardMetrics build() {
        if (metricsToInclude.isEmpty()) {
            throw new IllegalStateException("No metrics specified for dashboard");
        }
        
        if (viewStrategy == null) {
            throw new IllegalStateException("No view strategy specified for dashboard");
        }
        
        // Create raw metrics object
        DashboardMetrics rawMetrics = new DashboardMetrics(generatedByUser);
        
        // Calculate all requested metrics
        for (MetricCalculatorFactory.MetricType metricType : metricsToInclude) {
            var calculator = factory.createCalculator(metricType);
            calculator.calculateAndAdd(rawMetrics);
        }
        
        // Apply view strategy to filter/format metrics
        return viewStrategy.buildView(rawMetrics);
    }
}