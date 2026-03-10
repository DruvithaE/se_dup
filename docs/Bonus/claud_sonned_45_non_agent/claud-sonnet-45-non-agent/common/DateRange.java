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

package org.apache.roller.weblogger.business.refactored.common;

import java.util.Date;

/**
 * Value object representing a date range for queries.
 * Eliminates the Data Clumps smell.
 */
public class DateRange {
    private final Date startDate;
    private final Date endDate;
    
    private DateRange(Date startDate, Date endDate) {
        this.startDate = startDate != null ? (Date) startDate.clone() : null;
        this.endDate = endDate != null ? (Date) endDate.clone() : null;
    }
    
    public static DateRange of(Date startDate, Date endDate) {
        return new DateRange(startDate, endDate);
    }
    
    public static DateRange unbounded() {
        return new DateRange(null, null);
    }
    
    public static DateRange from(Date startDate) {
        return new DateRange(startDate, null);
    }
    
    public static DateRange until(Date endDate) {
        return new DateRange(null, endDate);
    }
    
    public Date getStartDate() {
        return startDate != null ? (Date) startDate.clone() : null;
    }
    
    public Date getEndDate() {
        return endDate != null ? (Date) endDate.clone() : null;
    }
    
    public boolean hasStartDate() {
        return startDate != null;
    }
    
    public boolean hasEndDate() {
        return endDate != null;
    }
    
    public boolean isBounded() {
        return startDate != null && endDate != null;
    }
    
    public boolean contains(Date date) {
        if (date == null) {
            return false;
        }
        boolean afterStart = !hasStartDate() || !date.before(startDate);
        boolean beforeEnd = !hasEndDate() || !date.after(endDate);
        return afterStart && beforeEnd;
    }
}
