package org.apache.roller.weblogger.business.entry.pipeline;

import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.WebloggerException;

public interface EntryProcessingStep {
    WeblogEntry process(WeblogEntry entry) throws WebloggerException;
}