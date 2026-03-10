package org.apache.roller.weblogger.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class ProfanityChecker {

    private static final Log mLogger = LogFactory.getLog(ProfanityChecker.class);
    private static final String PROFANITYWORDS_FILE = "profanitywords.txt";

    public String censorProfanityWords(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        try {
            List<String> profanityWords = loadProfanityWords();
            for (String word : profanityWords) {
                // Use regex to replace whole words only, case-insensitive
                text = text.replaceAll("(?i)\\b" + Pattern.quote(word) + "\\b", "****");
            }
        } catch (Exception e) {
            mLogger.error("Error loading profanity words list", e);
        }
        return text;
    }

    private List<String> loadProfanityWords() throws Exception {
        List<String> profanityWords = new ArrayList<>();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(PROFANITYWORDS_FILE);

        if (inputStream == null) {
            throw new RuntimeException("Could not find " + PROFANITYWORDS_FILE + " in classpath");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                profanityWords.add(line);
            }
        }
        mLogger.info("Loaded " + profanityWords.size() + " profanity words");
        return profanityWords;
    }
}