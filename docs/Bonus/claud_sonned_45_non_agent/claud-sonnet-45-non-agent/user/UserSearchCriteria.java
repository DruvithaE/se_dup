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

package org.apache.roller.weblogger.business.refactored user;

import org.apache.roller.weblogger.business.refactored.common.DateRange;
import org.apache.roller.weblogger.business.refactored.common.PageRequest;

/**
 * Criteria for searching users.
 * Eliminates Long Parameter List smell.
 */
public class UserSearchCriteria {
    private Boolean enabled;
    private DateRange dateRange;
    private PageRequest pageRequest;
    
    private UserSearchCriteria() {
        this.dateRange = DateRange.unbounded();
        this.pageRequest = PageRequest.unlimited();
    }
    
    public static UserSearchCriteria builder() {
        return new UserSearchCriteria();
    }
    
    public UserSearchCriteria enabled(Boolean enabled) {
        this.enabled = enabled;
        return this;
    }
    
    public UserSearchCriteria dateRange(DateRange dateRange) {
        this.dateRange = dateRange;
        return this;
    }
    
    public UserSearchCriteria page(PageRequest pageRequest) {
        this.pageRequest = pageRequest;
        return this;
    }
    
    // Getters
    
    public Boolean getEnabled() {
        return enabled;
    }
    
    public DateRange getDateRange() {
        return dateRange;
    }
    
    public PageRequest getPageRequest() {
        return pageRequest;
    }
}
