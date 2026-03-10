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

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.WeblogTemplate;
import org.apache.roller.weblogger.pojos.CustomTemplateRendition;
import org.apache.roller.weblogger.pojos.ThemeTemplate.ComponentType;

import java.util.List;

/**
 * Service interface for managing weblog templates.
 * Separated from WeblogService to follow Single Responsibility Principle.
 */
public interface WeblogTemplateService {
    
    /**
     * Save a weblog template.
     * 
     * @param template The template to save
     * @throws WebloggerException if save fails
     */
    void saveTemplate(WeblogTemplate template) throws WebloggerException;
    
    /**
     * Delete a weblog template.
     * 
     * @param template The template to delete
     * @throws WebloggerException if deletion fails
     */
    void deleteTemplate(WeblogTemplate template) throws WebloggerException;
    
    /**
     * Get a template by its ID.
     * 
     * @param id The template ID
     * @return The template, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogTemplate getTemplateById(String id) throws WebloggerException;
    
    /**
     * Get a template by its action/component type.
     * 
     * @param weblog The weblog
     * @param action The component type
     * @return The template, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogTemplate getTemplateByAction(Weblog weblog, ComponentType action) throws WebloggerException;
    
    /**
     * Get a template by its name.
     * 
     * @param weblog The weblog
     * @param name The template name
     * @return The template, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogTemplate getTemplateByName(Weblog weblog, String name) throws WebloggerException;
    
    /**
     * Get a template by its link.
     * 
     * @param weblog The weblog
     * @param link The template link
     * @return The template, or null if not found
     * @throws WebloggerException if retrieval fails
     */
    WeblogTemplate getTemplateByLink(Weblog weblog, String link) throws WebloggerException;
    
    /**
     * Get all templates for a weblog.
     * 
     * @param weblog The weblog
     * @return List of all templates
     * @throws WebloggerException if retrieval fails
     */
    List<WeblogTemplate> getAllTemplates(Weblog weblog) throws WebloggerException;
    
    /**
     * Save a custom template rendition.
     * 
     * @param rendition The rendition to save
     * @throws WebloggerException if save fails
     */
    void saveTemplateRendition(CustomTemplateRendition rendition) throws WebloggerException;
}
