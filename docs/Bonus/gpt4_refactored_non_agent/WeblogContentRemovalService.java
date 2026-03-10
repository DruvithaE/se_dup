package org.apache.roller.weblogger.business.refactored.weblog;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.pojos.Weblog;

/**
 * Service responsible for removing weblog content during deletion.
 */
public interface WeblogContentRemovalService {

    /**
     * Remove all content associated with a weblog.
     * @param weblog The weblog whose content should be removed
     * @throws WebloggerException if removal fails
     */
    void removeAllContent(Weblog weblog) throws WebloggerException;
}