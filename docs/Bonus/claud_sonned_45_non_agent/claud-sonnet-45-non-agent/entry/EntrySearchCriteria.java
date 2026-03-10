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

package org.apache.roller.weblogger.business.refactored.entry;

import org.apache.roller.weblogger.business.refactored.common.PageRequest;
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.WeblogCategory;
import org.apache.roller.weblogger.pojos.WeblogEntry.PubStatus;
import org.apache.roller.weblogger.pojos.User;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Criteria for searching weblog entries.
 * Eliminates Long Parameter List and Data Clumps smells.
 * Provides fluent builder API.
 */
public class EntrySearchCriteria {
    
    public enum SortBy {
        PUBLICATION_TIME,
        UPDATE_TIME
    }
    
    public enum SortOrder {
        ASCENDING,
        DESCENDING
    }
    
    private Weblog weblog;
    private User user;
    private Date startDate;
    private Date endDate;
    private WeblogCategory category;
    private String categoryName;
    private List<String> tags;
    private PubStatus status;
    private String locale;
    private String text;
    private PageRequest pageRequest;
    private SortBy sortBy;
    private SortOrder sortOrder;
    
    private EntrySearchCriteria() {
        this.tags = new ArrayList<>();
        this.pageRequest = PageRequest.unlimited();
        this.sortBy = SortBy.PUBLICATION_TIME;
        this.sortOrder = SortOrder.DESCENDING;
    }
    
    public static EntrySearchCriteria builder() {
        return new EntrySearchCriteria();
    }
    
    // Fluent builder methods
    
    public EntrySearchCriteria weblog(Weblog weblog) {
        this.weblog = weblog;
        return this;
    }
    
    public EntrySearchCriteria user(User user) {
        this.user = user;
        return this;
    }
    
    public EntrySearchCriteria startDate(Date startDate) {
        this.startDate = startDate;
        return this;
    }
    
    public EntrySearchCriteria endDate(Date endDate) {
        this.endDate = endDate;
        return this;
    }
    
    public EntrySearchCriteria category(WeblogCategory category) {
        this.category = category;
        return this;
    }
    
    public EntrySearchCriteria categoryName(String categoryName) {
        this.categoryName = categoryName;
        return this;
    }
    
    public EntrySearchCriteria tags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
        return this;
    }
    
    public EntrySearchCriteria addTag(String tag) {
        this.tags.add(tag);
        return this;
    }
    
    public EntrySearchCriteria status(PubStatus status) {
        this.status = status;
        return this;
    }
    
    public EntrySearchCriteria locale(String locale) {
        this.locale = locale;
        return this;
    }
    
    public EntrySearchCriteria text(String text) {
        this.text = text;
        return this;
    }
    
    public EntrySearchCriteria page(PageRequest pageRequest) {
        this.pageRequest = pageRequest;
        return this;
    }
    
    public EntrySearchCriteria sortBy(SortBy sortBy) {
        this.sortBy = sortBy;
        return this;
    }
    
    public EntrySearchCriteria sortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
        return this;
    }
    
    public EntrySearchCriteria publishedOnly() {
        this.status = PubStatus.PUBLISHED;
        return this;
    }
    
    // Getters
    
    public Weblog getWeblog() {
        return weblog;
    }
    
    public User getUser() {
        return user;
    }
    
    public Date getStartDate() {
        return startDate != null ? (Date) startDate.clone() : null;
    }
    
    public Date getEndDate() {
        return endDate != null ? (Date) endDate.clone() : null;
    }
    
    public WeblogCategory getCategory() {
        return category;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public List<String> getTags() {
        return new ArrayList<>(tags);
    }
    
    public PubStatus getStatus() {
        return status;
    }
    
    public String getLocale() {
        return locale;
    }
    
    public String getText() {
        return text;
    }
    
    public PageRequest getPageRequest() {
        return pageRequest;
    }
    
    public SortBy getSortBy() {
        return sortBy;
    }
    
    public SortOrder getSortOrder() {
        return sortOrder;
    }
}
