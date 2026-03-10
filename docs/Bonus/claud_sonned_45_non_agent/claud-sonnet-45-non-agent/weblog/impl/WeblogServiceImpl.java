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

package org.apache.roller.weblogger.business.refactored.weblog.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.jpa.JPAPersistenceStrategy;
import org.apache.roller.weblogger.business.refactored.weblog.WeblogContentRemovalService;
import org.apache.roller.weblogger.business.refactored.weblog.WeblogInitializationService;
import org.apache.roller.weblogger.business.refactored.weblog.WeblogService;
import org.apache.roller.weblogger.pojos.Weblog;

import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation of WeblogService.
 * Focuses solely on weblog CRUD operations.
 * Delegates content initialization to WeblogInitializationService.
 * Delegates content removal to WeblogContentRemovalService.
 */
@Singleton
public class WeblogServiceImpl implements WeblogService {
    
    private final JPAPersistenceStrategy strategy;
    private final WeblogContentRemovalService contentRemovalService;
    private final WeblogInitializationService initializationService;
    
    // Cache: handle -> weblog ID
    private final Map<String, String> handleToIdCache = new ConcurrentHashMap<>();
    
    @Inject
    public WeblogServiceImpl(
            JPAPersistenceStrategy strategy,
            WeblogContentRemovalService contentRemovalService,
            WeblogInitializationService initializationService) {
        this.strategy = strategy;
        this.contentRemovalService = contentRemovalService;
        this.initializationService = initializationService;
    }
    
    @Override
    public void createWeblog(Weblog weblog) throws WebloggerException {
        validateWeblog(weblog);
        
        // Store the weblog first
        strategy.store(weblog);
        strategy.flush();
        
        // Initialize weblog with default content
        initializationService.initializeWeblogContent(weblog);
        
        // Update cache
        handleToIdCache.put(weblog.getHandle(), weblog.getId());
    }
    
    @Override
    public void updateWeblog(Weblog weblog) throws WebloggerException {
        validateWeblog(weblog);
        
        weblog.setLastModified(new Date());
        strategy.store(weblog);
    }
    
    @Override
    public void deleteWeblog(Weblog weblog) throws WebloggerException {
        if (weblog == null) {
            throw new WebloggerException("Weblog cannot be null");
        }
        
        // Remove all content
        contentRemovalService.removeAllContent(weblog);
        
        // Remove the weblog itself
        strategy.remove(weblog);
        
        // Update cache
        handleToIdCache.remove(weblog.getHandle());
    }
    
    @Override
    public Weblog getWeblogById(String id) throws WebloggerException {
        if (id == null || id.trim().isEmpty()) {
            throw new WebloggerException("Weblog ID cannot be null or empty");
        }
        return (Weblog) strategy.load(Weblog.class, id);
    }
    
    @Override
    public Weblog getWeblogByHandle(String handle, boolean visibleOnly) throws WebloggerException {
        if (handle == null || handle.trim().isEmpty()) {
            throw new WebloggerException("Handle cannot be null or empty");
        }
        
        if (!isValidHandle(handle)) {
            throw new WebloggerException("Invalid handle: must be alphanumeric or underscore");
        }
        
        // Check cache first
        String cachedId = handleToIdCache.get(handle);
        if (cachedId != null) {
            Weblog weblog = getWeblogById(cachedId);
            if (weblog != null && (!visibleOnly || weblog.getVisible())) {
                return weblog;
            }
            // Cache entry is stale
            handleToIdCache.remove(handle);
        }
        
        // Query database
        Weblog weblog = queryWeblogByHandle(handle);
        if (weblog != null) {
            handleToIdCache.put(handle, weblog.getId());
            if (!visibleOnly || weblog.getVisible()) {
                return weblog;
            }
        }
        
        return null;
    }
    
    @Override
    public long getWeblogCount() throws WebloggerException {
        var results = strategy.getNamedQuery("Weblog.getCountAllDistinct", Long.class).getResultList();
        return results.isEmpty() ? 0 : results.get(0);
    }
    
    // Private helper methods
    
    private void validateWeblog(Weblog weblog) throws WebloggerException {
        if (weblog == null) {
            throw new WebloggerException("Weblog cannot be null");
        }
        if (weblog.getHandle() == null || weblog.getHandle().trim().isEmpty()) {
            throw new WebloggerException("Weblog handle cannot be null or empty");
        }
        if (!isValidHandle(weblog.getHandle())) {
            throw new WebloggerException("Invalid handle: must be alphanumeric or underscore");
        }
        if (weblog.getName() == null || weblog.getName().trim().isEmpty()) {
            throw new WebloggerException("Weblog name cannot be null or empty");
        }
    }
    
    private boolean isValidHandle(String handle) {
        if (handle == null || handle.isEmpty()) {
            return false;
        }
        for (char c : handle.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && c != '_') {
                return false;
            }
        }
        return true;
    }
    
    private Weblog queryWeblogByHandle(String handle) {
        var query = strategy.getNamedQuery("Weblog.getByHandle", Weblog.class);
        query.setParameter(1, handle);
        try {
            return query.getSingleResult();
        } catch (jakarta.persistence.NoResultException e) {
            return null;
        }
    }
}
