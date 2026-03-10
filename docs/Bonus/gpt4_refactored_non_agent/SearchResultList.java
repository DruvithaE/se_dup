package org.apache.roller.weblogger.business.search;

import org.apache.roller.weblogger.business.URLStrategy;

public class SearchResultList {

    private URLStrategy urlStrategy;

    public SearchResultList(URLStrategy urlStrategy) {
        this.urlStrategy = urlStrategy;
    }

    // Logic for generating URLs using the strategy
}