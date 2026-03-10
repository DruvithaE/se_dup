package org.apache.roller.weblogger.pojos;

/**
 * Represents settings for a weblog.
 */
public class WeblogSettings {

    private String defaultPlugins;
    private String editorTheme;
    private String bannedwordslist;
    private Boolean allowComments;
    private Boolean defaultAllowComments;
    private int defaultCommentDays;
    private Boolean moderateComments;
    private Boolean emailComments;
    private String emailAddress;
    private Boolean visible;
    private Boolean active;
    private boolean enableMultiLang;
    private boolean showAllLangs;

    // Getters and Setters
    public String getDefaultPlugins() {
        return defaultPlugins;
    }

    public void setDefaultPlugins(String defaultPlugins) {
        this.defaultPlugins = defaultPlugins;
    }

    public String getEditorTheme() {
        return editorTheme;
    }

    public void setEditorTheme(String editorTheme) {
        this.editorTheme = editorTheme;
    }

    public String getBannedwordslist() {
        return bannedwordslist;
    }

    public void setBannedwordslist(String bannedwordslist) {
        this.bannedwordslist = bannedwordslist;
    }

    public Boolean getAllowComments() {
        return allowComments;
    }

    public void setAllowComments(Boolean allowComments) {
        this.allowComments = allowComments;
    }

    public Boolean getDefaultAllowComments() {
        return defaultAllowComments;
    }

    public void setDefaultAllowComments(Boolean defaultAllowComments) {
        this.defaultAllowComments = defaultAllowComments;
    }

    public int getDefaultCommentDays() {
        return defaultCommentDays;
    }

    public void setDefaultCommentDays(int defaultCommentDays) {
        this.defaultCommentDays = defaultCommentDays;
    }

    public Boolean getModerateComments() {
        return moderateComments;
    }

    public void setModerateComments(Boolean moderateComments) {
        this.moderateComments = moderateComments;
    }

    public Boolean getEmailComments() {
        return emailComments;
    }

    public void setEmailComments(Boolean emailComments) {
        this.emailComments = emailComments;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public boolean isEnableMultiLang() {
        return enableMultiLang;
    }

    public void setEnableMultiLang(boolean enableMultiLang) {
        this.enableMultiLang = enableMultiLang;
    }

    public boolean isShowAllLangs() {
        return showAllLangs;
    }

    public void setShowAllLangs(boolean showAllLangs) {
        this.showAllLangs = showAllLangs;
    }
}