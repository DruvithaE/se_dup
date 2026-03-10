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

import org.apache.roller.weblogger.business.InitializationException;

/**
 * Service responsible for search index lifecycle management.
 * Refactored from LuceneIndexManager to separate lifecycle from operations.
 * Handles initialization, consistency checking, and shutdown.
 */
public interface IndexLifecycleManager {
    
    /**
     * Initialize the search index.
     * Checks for consistency, rebuilds if necessary.
     * 
     * @throws InitializationException if initialization fails
     */
    void initialize() throws InitializationException;
    
    /**
     * Shutdown the search index.
     * Closes readers, removes consistency marker.
     */
    void shutdown();
    
    /**
     * Check if the index was inconsistent at startup.
     * 
     * @return True if index required rebuild at startup
     */
    boolean wasInconsistentAtStartup();
    
    /**
     * Check if the index currently exists.
     * 
     * @return True if index exists
     */
    boolean indexExists();
}
