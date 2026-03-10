package org.apache.roller.weblogger.pojos;

import java.io.Serializable;

/**
 * Represents the content-related information of a weblog entry.
 * Fixes Missing Abstraction design smell.
 */
public class EntryContent implements Serializable {

    private String title;
    private String link;
    private String text;
    private String anchor;

    public EntryContent(String title, String link, String text, String anchor) {
        this.title = title;
        this.link = link;
        this.text = text;
        this.anchor = anchor;
    }

    public String getTitle() {
        return title;
    }

    public String getLink() {
        return link;
    }

    public String getText() {
        return text;
    }

    public String getAnchor() {
        return anchor;
    }
}
