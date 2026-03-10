/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 *  contributor license agreements.  The ASF licenses this file to You
 * under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.  For additional information regarding
 * copyright in this work, please see the NOTICE file in the top level
 * directory of this distribution.
 */

package org.apache.roller.weblogger.ui.struts2.admin;

import java.util.Collections;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.WebloggerFactory;
import org.apache.roller.weblogger.pojos.GlobalPermission;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardService;
import org.apache.roller.weblogger.ui.admin.dashboard.DashboardMetrics;
import org.apache.roller.weblogger.ui.struts2.util.UIAction;
import org.apache.struts2.convention.annotation.AllowedMethods;
import org.apache.struts2.interceptor.ServletRequestAware;

/**
 * Action for Admin Dashboard.
 * Displays site summary metrics with configurable view modes.
 */
// TODO: make this work @AllowedMethods({"execute"})
public class AdminDashboardAction extends UIAction implements ServletRequestAware {
    
    private static final Log LOG = LogFactory.getLog(AdminDashboardAction.class);
    
    private DashboardService dashboardService;
    private DashboardMetrics dashboard;
    private String viewMode = "FULL";
    private HttpServletRequest servletRequest;
    
    public AdminDashboardAction() {
        this.actionName = "dashboard";
        this.desiredMenu = "admin";
        this.pageTitle = "dashboard.title";
    }
    
    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.servletRequest = request;
    }
    
    @Override
    public void myPrepare() {
        // No special preparation needed
    }
    
    @Override
    public List<String> requiredGlobalPermissionActions() {
        return Collections.singletonList(GlobalPermission.ADMIN);
    }
    
    @Override
    public boolean isWeblogRequired() {
        return false;
    }
    
    @Override
    public String execute() throws Exception {
        try {
            // Initialize service
            initializeService();
            
            // Get admin username from authenticated user
            String adminUsername = getAuthenticatedUser().getUserName();
            
            // Get view mode from request parameter
            String requestViewMode = servletRequest.getParameter("viewMode");
            if (requestViewMode != null) {
                viewMode = requestViewMode;
            }
            
            // Generate dashboard based on view mode
            if ("MINIMALIST".equalsIgnoreCase(viewMode)) {
                dashboard = dashboardService.generateMinimalistView(adminUsername);
            } else {
                dashboard = dashboardService.generateFullView(adminUsername);
                viewMode = "FULL";
            }
            
            return SUCCESS;
            
        } catch (Exception e) {
            LOG.error("Error generating dashboard", e);
            addActionError("dashboard.error.generate");
            return INPUT;
        }
    }
    
    /**
     * Initialize DashboardService with required managers
     */
    private void initializeService() throws WebloggerException {
        if (dashboardService == null) {
            dashboardService = new DashboardService(
                WebloggerFactory.getWeblogger().getUserManager(),
                WebloggerFactory.getWeblogger().getWeblogManager(),
                WebloggerFactory.getWeblogger().getWeblogEntryManager()
            );
        }
    }
    
    // Getters for JSP
    public DashboardMetrics getDashboard() {
        return dashboard;
    }
    
    public String getViewMode() {
        return viewMode;
    }
    
    public void setViewMode(String viewMode) {
        this.viewMode = viewMode;
    }
}