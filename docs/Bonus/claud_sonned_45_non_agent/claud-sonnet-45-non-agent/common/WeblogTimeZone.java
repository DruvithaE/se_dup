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

import java.util.TimeZone;
import java.util.Objects;

/**
 * Value object representing a timezone.
 * Eliminates Primitive Obsession for timezone strings.
 * Provides validation and type safety.
 */
public class WeblogTimeZone {
    private final TimeZone timeZone;
    
    private WeblogTimeZone(TimeZone timeZone) {
        this.timeZone = Objects.requireNonNull(timeZone, "TimeZone cannot be null");
    }
    
    public static WeblogTimeZone of(String timeZoneId) {
        if (timeZoneId == null || timeZoneId.trim().isEmpty()) {
            return defaultTimeZone();
        }
        
        TimeZone tz = TimeZone.getTimeZone(timeZoneId);
        // TimeZone.getTimeZone returns GMT if invalid, so validate
        if (!tz.getID().equals(timeZoneId) && !"GMT".equals(timeZoneId)) {
            throw new IllegalArgumentException("Invalid timezone: " + timeZoneId);
        }
        
        return new WeblogTimeZone(tz);
    }
    
    public static WeblogTimeZone of(TimeZone timeZone) {
        return new WeblogTimeZone(timeZone);
    }
    
    public static WeblogTimeZone defaultTimeZone() {
        return new WeblogTimeZone(TimeZone.getDefault());
    }
    
    public TimeZone toJavaTimeZone() {
        return (TimeZone) timeZone.clone();
    }
    
    public String getId() {
        return timeZone.getID();
    }
    
    public int getOffset(long date) {
        return timeZone.getOffset(date);
    }
    
    public String getDisplayName() {
        return timeZone.getDisplayName();
    }
    
    @Override
    public String toString() {
        return timeZone.getID();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WeblogTimeZone that = (WeblogTimeZone) o;
        return timeZone.getID().equals(that.timeZone.getID());
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(timeZone.getID());
    }
}
