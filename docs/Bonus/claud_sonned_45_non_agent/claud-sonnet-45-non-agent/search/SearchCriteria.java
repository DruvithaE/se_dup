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

package org.apache.roller.weblogger.business.refactored.search;

/**
 * Search criteria builder.
 * Eliminates Long Parameter List and Primitive Obsession smells.
 */
public class SearchCriteria {
    private final String searchTerm;
    private final String weblogHandle;
    private final String category;
    private final String locale;
    private final int pageNumber;
    private final int resultsPerPage;
    private final boolean siteWide;
    
    private SearchCriteria(Builder builder) {
        this.searchTerm = builder.searchTerm;
        this.weblogHandle = builder.weblogHandle;
        this.category = builder.category;
        this.locale = builder.locale;
        this.pageNumber = builder.pageNumber;
        this.resultsPerPage = builder.resultsPerPage;
        this.siteWide = builder.siteWide;
    }
    
    public static Builder builder(String searchTerm) {
        return new Builder(searchTerm);
    }
    
    public String getSearchTerm() {
        return searchTerm;
    }
    
    public String getWeblogHandle() {
        return weblogHandle;
    }
    
    public String getCategory() {
        return category;
    }
    
    public String getLocale() {
        return locale;
    }
    
    public int getPageNumber() {
        return pageNumber;
    }
    
    public int getResultsPerPage() {
        return resultsPerPage;
    }
    
    public boolean isSiteWide() {
        return siteWide;
    }
    
    public static class Builder {
        private final String searchTerm;
        private String weblogHandle;
        private String category;
        private String locale;
        private int pageNumber = 0;
        private int resultsPerPage = 20;
        private boolean siteWide = false;
        
        public Builder(String searchTerm) {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                throw new IllegalArgumentException("Search term cannot be null or empty");
            }
            this.searchTerm = searchTerm.trim();
        }
        
        public Builder weblogHandle(String weblogHandle) {
            this.weblogHandle = weblogHandle;
            this.siteWide = false;
            return this;
        }
        
        public Builder category(String category) {
            this.category = category;
            return this;
        }
        
        public Builder locale(String locale) {
            this.locale = locale;
            return this;
        }
        
        public Builder page(int pageNumber) {
            if (pageNumber < 0) {
                throw new IllegalArgumentException("Page number must be non-negative");
            }
            this.pageNumber = pageNumber;
            return this;
        }
        
        public Builder resultsPerPage(int resultsPerPage) {
            if (resultsPerPage <= 0) {
                throw new IllegalArgumentException("Results per page must be positive");
            }
            this.resultsPerPage = resultsPerPage;
            return this;
        }
        
        public Builder siteWide() {
            this.siteWide = true;
            this.weblogHandle = null;
            return this;
        }
        
        public SearchCriteria build() {
            return new SearchCriteria(this);
        }
    }
}
