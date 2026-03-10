package org.apache.roller.weblogger.business.entry.pipeline;

import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.util.ProfanityChecker;

public class ProfanityFilterStep implements EntryProcessingStep {

    private final ProfanityChecker checker = new ProfanityChecker();

    @Override
    public WeblogEntry process(WeblogEntry entry) throws WebloggerException {
        // Censor profanity in title, summary, and text
        entry.setText(checker.censorProfanityWords(entry.getText()));
        entry.setSummary(checker.censorProfanityWords(entry.getSummary()));
        entry.setTitle(checker.censorProfanityWords(entry.getTitle()));
        return entry;
    }
}