package org.apache.roller.weblogger.ui.admin.dashboard;

import java.time.LocalDateTime;
import java.util.*;

public class DashboardMetrics {
    private String reportGeneratedAt;
    private String generatedByUser;
    private Map<String, Object> metrics;

    public DashboardMetrics(String generatedByUser) {
        this.reportGeneratedAt = LocalDateTime.now().toString();
        this.generatedByUser = generatedByUser;
        this.metrics = new LinkedHashMap<>();
    }

    public void addMetric(String key, Object value) {
        this.metrics.put(key, value);
    }

    public Object getMetric(String key) {
        return this.metrics.get(key);
    }

    public Map<String, Object> getAllMetrics() {
        return Collections.unmodifiableMap(metrics);
    }

    public String getReportGeneratedAt() { return reportGeneratedAt; }
    public String getGeneratedByUser() { return generatedByUser; }
}