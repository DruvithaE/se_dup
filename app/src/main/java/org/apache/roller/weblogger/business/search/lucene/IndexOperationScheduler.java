package org.apache.roller.weblogger.business.search.lucene;

import org.apache.roller.weblogger.business.Weblogger;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class IndexOperationScheduler {

    private static final Log logger =
            LogFactory.getLog(IndexOperationScheduler.class);

    private final Weblogger roller;

    public IndexOperationScheduler(Weblogger roller) {
        this.roller = roller;
    }

    public void schedule(IndexOperation op) {
        try {
            roller.getThreadManager().executeInBackground(op);
        } catch (InterruptedException e) {
            logger.error("Error executing background index operation", e);
        }
    }

    public void executeNow(IndexOperation op) {
        try {
            roller.getThreadManager().executeInForeground(op);
        } catch (InterruptedException e) {
            logger.error("Error executing foreground index operation", e);
        }
    }
}
