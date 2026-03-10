package org.apache.roller.weblogger.business.entry.pipeline;

import java.util.ArrayList;
import java.util.List;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.pojos.WeblogEntry;

public class EntryProcessingPipeline {

    private final List<EntryProcessingStep> steps = new ArrayList<>();

    public EntryProcessingPipeline addStep(EntryProcessingStep step) {
        steps.add(step);
        return this;
    }

    public WeblogEntry process(WeblogEntry entry) throws WebloggerException {
        for (EntryProcessingStep step : steps) {
            entry = step.process(entry);
        }
        return entry;
    }
}