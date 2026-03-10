package org.apache.roller.weblogger.business.refactored.weblog;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.pojos.Weblog;

/**
 * Service interface for core weblog operations (CRUD).
 * Refactored to follow Single Responsibility Principle.
 */
public interface WeblogService {

    /**
     * Create a new weblog.
     * @param weblog The weblog to create
     * @throws WebloggerException if creation fails
     */
    void createWeblog(Weblog weblog) throws WebloggerException;

    /**
     * Update an existing weblog.
     * @param weblog The weblog to update
     * @throws WebloggerException if update fails
     */
    void updateWeblog(Weblog weblog) throws WebloggerException;

    /**
     * Delete a weblog.
     * @param weblogId The ID of the weblog to delete
     * @throws WebloggerException if deletion fails
     */
    void deleteWeblog(String weblogId) throws WebloggerException;
}