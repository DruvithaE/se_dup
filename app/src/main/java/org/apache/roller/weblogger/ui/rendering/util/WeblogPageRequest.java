/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.
 */

package org.apache.roller.weblogger.ui.rendering.util;

import java.util.Collections;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.WeblogEntryManager;
import org.apache.roller.weblogger.business.WebloggerFactory;
import org.apache.roller.weblogger.pojos.ThemeTemplate;
import org.apache.roller.weblogger.pojos.WeblogCategory;
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.pojos.WeblogTemplate;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a request for a Roller weblog page.
 *
 * REFACTORED:
 * Path parsing and parameter parsing responsibilities were extracted
 * into RequestPathParser and RequestParameterParser to resolve
 * Multifaceted Abstraction design smell.
 */
public class WeblogPageRequest extends WeblogRequest {

    private static Log log = LogFactory.getLog(WeblogPageRequest.class);
    private static final String PAGE_SERVLET = "/roller-ui/rendering/page";

    // lightweight attributes
    private String context = null;
    private String weblogAnchor = null;
    private String weblogPageName = null;
    private String weblogCategoryName = null;
    private String weblogDate = null;
    private List<String> tags = null;
    private int pageNum = 0;
    private Map<String, String[]> customParams = Collections.emptyMap();

    // heavyweight attributes
    private WeblogEntry weblogEntry = null;
    private ThemeTemplate weblogPage = null;
    private WeblogCategory weblogCategory = null;

    private boolean websitePageHit = false;
    private boolean otherPageHit = false;

    public WeblogPageRequest() {}

    /**
     * Refactored constructor — delegates parsing responsibilities.
     */
    public WeblogPageRequest(HttpServletRequest request)
            throws InvalidRequestException {

        super(request);

        String servlet = request.getServletPath();
        String pathInfo = this.getPathInfo();

        log.debug("parsing path " + pathInfo);

        if (!isValidDestination(servlet)) {
            throw new InvalidRequestException(
                    "invalid destination for request, " + request.getRequestURL());
        }

        // Delegated responsibilities
        new RequestPathParser(this).parse(pathInfo, request);
        new RequestParameterParser(this).parse(pathInfo, request);

        buildCustomParams(request);
    }

    private void buildCustomParams(HttpServletRequest request) {
        customParams = new HashMap<>(request.getParameterMap());
        customParams.remove("entry");
        customParams.remove("anchor");
        customParams.remove("date");
        customParams.remove("cat");
        customParams.remove("page");
        customParams.remove("tags");
    }

    boolean isValidDestination(String servlet) {
        return (servlet != null && PAGE_SERVLET.equals(servlet));
    }

    // ---------------- GETTERS / SETTERS ----------------

    public String getContext() { return context; }
    public void setContext(String context) { this.context = context; }

    public String getWeblogAnchor() { return weblogAnchor; }
    public void setWeblogAnchor(String weblogAnchor) { this.weblogAnchor = weblogAnchor; }

    public String getWeblogPageName() { return weblogPageName; }
    public void setWeblogPageName(String weblogPage) { this.weblogPageName = weblogPage; }

    public String getWeblogCategoryName() { return weblogCategoryName; }
    public void setWeblogCategoryName(String weblogCategory) { this.weblogCategoryName = weblogCategory; }

    public String getWeblogDate() { return weblogDate; }
    public void setWeblogDate(String weblogDate) { this.weblogDate = weblogDate; }

    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }

    public Map<String, String[]> getCustomParams() { return customParams; }
    public void setCustomParams(Map<String, String[]> customParams) { this.customParams = customParams; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public boolean isWebsitePageHit() { return websitePageHit; }
    public void setWebsitePageHit(boolean websitePageHit) { this.websitePageHit = websitePageHit; }

    public boolean isOtherPageHit() { return otherPageHit; }
    public void setOtherPageHit(boolean otherPageHit) { this.otherPageHit = otherPageHit; }

    // ---------------- Lazy loading logic (UNCHANGED) ----------------

    public WeblogEntry getWeblogEntry() {
        if (weblogEntry == null && weblogAnchor != null) {
            try {
                WeblogEntryManager wmgr =
                        WebloggerFactory.getWeblogger().getWeblogEntryManager();
                weblogEntry = wmgr.getWeblogEntryByAnchor(getWeblog(), weblogAnchor);
            } catch (WebloggerException ex) {
                log.error("Error getting weblog entry " + weblogAnchor, ex);
            }
        }
        return weblogEntry;
    }

    public void setWeblogEntry(WeblogEntry weblogEntry) {
        this.weblogEntry = weblogEntry;
    }

    public ThemeTemplate getWeblogPage() {
        if (weblogPage == null && weblogPageName != null) {
            try {
                weblogPage = getWeblog().getTheme().getTemplateByLink(weblogPageName);
            } catch (WebloggerException ex) {
                log.error("Error getting weblog page " + weblogPageName, ex);
            }
        }
        return weblogPage;
    }

    public void setWeblogPage(WeblogTemplate weblogPage) {
        this.weblogPage = weblogPage;
    }

    public WeblogCategory getWeblogCategory() {
        if (weblogCategory == null && weblogCategoryName != null) {
            try {
                WeblogEntryManager wmgr =
                        WebloggerFactory.getWeblogger().getWeblogEntryManager();
                weblogCategory =
                        wmgr.getWeblogCategoryByName(getWeblog(), weblogCategoryName);
            } catch (WebloggerException ex) {
                log.error("Error getting weblog category " + weblogCategoryName, ex);
            }
        }
        return weblogCategory;
    }

    public void setWeblogCategory(WeblogCategory weblogCategory) {
        this.weblogCategory = weblogCategory;
    }
}
