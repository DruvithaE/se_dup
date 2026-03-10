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

import java.util.Locale;
import java.util.Objects;

/**
 * Value object representing a user or weblog locale.
 * Eliminates Primitive Obsession for locale strings.
 * Provides validation and type safety.
 */
public class WeblogLocale {
    private final Locale locale;
    
    private WeblogLocale(Locale locale) {
        this.locale = Objects.requireNonNull(locale, "Locale cannot be null");
    }
    
    public static WeblogLocale of(String localeString) {
        if (localeString == null || localeString.trim().isEmpty()) {
            return defaultLocale();
        }
        
        String[] parts = localeString.split("_");
        Locale locale;
        
        switch (parts.length) {
            case 1:
                locale = new Locale(parts[0]);
                break;
            case 2:
                locale = new Locale(parts[0], parts[1]);
                break;
            case 3:
                locale = new Locale(parts[0], parts[1], parts[2]);
                break;
            default:
                throw new IllegalArgumentException("Invalid locale format: " + localeString);
        }
        
        return new WeblogLocale(locale);
    }
    
    public static WeblogLocale of(Locale locale) {
        return new WeblogLocale(locale);
    }
    
    public static WeblogLocale defaultLocale() {
        return new WeblogLocale(Locale.getDefault());
    }
    
    public Locale toJavaLocale() {
        return locale;
    }
    
    public String getLanguage() {
        return locale.getLanguage();
    }
    
    public String getCountry() {
        return locale.getCountry();
    }
    
    public String getVariant() {
        return locale.getVariant();
    }
    
    public String toLanguageTag() {
        return locale.toLanguageTag();
    }
    
    @Override
    public String toString() {
        return locale.toString();
    }
    
    public boolean matches(String pattern) {
        return toString().startsWith(pattern);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WeblogLocale that = (WeblogLocale) o;
        return locale.equals(that.locale);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(locale);
    }
}
