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

/**
 * Value object representing pagination parameters.
 * Eliminates the Data Clumps smell for offset/length pairs.
 */
public class PageRequest {
    private final int offset;
    private final int pageSize;
    
    private PageRequest(int offset, int pageSize) {
        if (offset < 0) {
            throw new IllegalArgumentException("Offset must be non-negative");
        }
        if (pageSize < -1 || pageSize == 0) {
            throw new IllegalArgumentException("Page size must be positive or -1 for unlimited");
        }
        this.offset = offset;
        this.pageSize = pageSize;
    }
    
    public static PageRequest of(int offset, int pageSize) {
        return new PageRequest(offset, pageSize);
    }
    
    public static PageRequest ofPage(int pageNumber, int pageSize) {
        if (pageNumber < 0) {
            throw new IllegalArgumentException("Page number must be non-negative");
        }
        return new PageRequest(pageNumber * pageSize, pageSize);
    }
    
    public static PageRequest unlimited() {
        return new PageRequest(0, -1);
    }
    
    public static PageRequest first(int pageSize) {
        return new PageRequest(0, pageSize);
    }
    
    public int getOffset() {
        return offset;
    }
    
    public int getPageSize() {
        return pageSize;
    }
    
    public boolean isUnlimited() {
        return pageSize == -1;
    }
    
    public int getPageNumber() {
        if (pageSize <= 0) {
            return 0;
        }
        return offset / pageSize;
    }
    
    public PageRequest next() {
        if (isUnlimited()) {
            throw new UnsupportedOperationException("Cannot get next page of unlimited request");
        }
        return new PageRequest(offset + pageSize, pageSize);
    }
    
    public PageRequest previous() {
        if (isUnlimited()) {
            throw new UnsupportedOperationException("Cannot get previous page of unlimited request");
        }
        int newOffset = Math.max(0, offset - pageSize);
        return new PageRequest(newOffset, pageSize);
    }
}
