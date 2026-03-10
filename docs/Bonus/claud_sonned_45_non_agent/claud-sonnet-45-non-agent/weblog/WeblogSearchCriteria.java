/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  The ASF licenses this file to You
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
 * limitations under the License.
 */

package org.apache.roller.weblogger.business.refactored.weblog;

import org.apache.roller.weblogger.business.refactored.common.DateRange;
import org.apache.roller.weblogger.business.refactored.common.PageRequest;
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.User;

/**
 * Builder for weblog search criteria.
 * Eliminates the Data Clumps and Long Parameter List smells.
 * Provides a fluent API for constructing search queries.
 */
public class WeblogSearchCriteria {
    private Boolean enabled;
    private Boolean active;
    private DateRange dateRange;
    private PageRequest pageRequest;
    private User user;
    
    private WeblogSearchCriteria() {
        this.dateRange = DateRange.unbounded();
        this.pageRequest = PageRequest.unlimited();
    }
    
    public static WeblogSearchCriteria builder() {
        return new WeblogSearchCriteria();
    }
    
    public WeblogSearchCriteria enabled(Boolean enabled) {
        this.enabled = enabled;
        return this;
    }
    
    public WeblogSearchCriteria active(Boolean active) {
        this.active = active;
        return this;
    }
    
    public WeblogSearchCriteria dateRange(DateRange dateRange) {
        this.dateRange = dateRange;
        return this;
    }
    
    public WeblogSearchCriteria page(PageRequest pageRequest) {
        this.pageRequest = pageRequest;
        return this;
    }
    
    public WeblogSearchCriteria user(User user) {
        this.user = user;
        return this;
    }
    
    // Getters
    public Boolean getEnabled() {
        return enabled;
    }
    
    public Boolean getActive() {
        return active;
    }
    
    public DateRange getDateRange() {
        return dateRange;
    }
    
    public PageRequest getPageRequest() {
        return pageRequest;
    }
    
    public User getUser() {
        return user;
    }
}
