package org.apache.roller.weblogger.pojos;

import org.apache.roller.weblogger.WebloggerException;

public class Weblog {

    // ... existing fields and methods ...

    /**
     * Remove all tags associated with this weblog.
     * @throws WebloggerException if removal fails
     */
    public void removeTags() throws WebloggerException {
        // Logic for removing tags
    }

    /**
     * Remove all tag aggregates for this weblog.
     * @throws WebloggerException if removal fails
     */
    public void removeTagAggregates() throws WebloggerException {
        // Logic for removing tag aggregates
    }
}