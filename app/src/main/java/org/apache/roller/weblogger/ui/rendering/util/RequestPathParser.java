package org.apache.roller.weblogger.ui.rendering.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.roller.weblogger.config.WebloggerConfig;
import org.apache.roller.weblogger.util.URLUtilities;
import org.apache.roller.weblogger.util.Utilities;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public class RequestPathParser {

    private final WeblogPageRequest pageRequest;

    public RequestPathParser(WeblogPageRequest pageRequest) {
        this.pageRequest = pageRequest;
    }

    public void parse(String pathInfo, HttpServletRequest request)
            throws InvalidRequestException {

        if (pathInfo == null || pathInfo.isBlank()) {
            pageRequest.setWebsitePageHit(true);
            return;
        }

        String[] pathElements = pathInfo.split("/", 2);
        pageRequest.setContext(pathElements[0]);

        if (pathElements.length == 2) {
            handleContext(pathElements[0], pathElements[1], request);
        } else if (!"tags".equals(pathElements[0])) {
            throw new InvalidRequestException(
                    "invalid index page, " + request.getRequestURL());
        }
    }

    private void handleContext(String context, String value,
                               HttpServletRequest request)
            throws InvalidRequestException {

        switch (context) {

            case "entry":
                pageRequest.setWeblogAnchor(URLUtilities.decode(value));
                pageRequest.setOtherPageHit(true);
                break;

            case "date":
                if (!isValidDateString(value)) {
                    throw new InvalidRequestException(
                            "invalid date, " + request.getRequestURL());
                }
                pageRequest.setWeblogDate(value);
                pageRequest.setOtherPageHit(true);
                break;

            case "category":
                pageRequest.setWeblogCategoryName(URLUtilities.decode(value));
                pageRequest.setOtherPageHit(true);
                break;

            case "page":
                handlePageContext(value, request);
                break;

            case "tags":
                handleTagsContext(value, request);
                break;

            default:
                throw new InvalidRequestException(
                        "context " + context + " not supported, "
                                + request.getRequestURL());
        }
    }

    private void handlePageContext(String value, HttpServletRequest request) {
        pageRequest.setWeblogPageName(value);

        String tagsString = request.getParameter("tags");
        if (tagsString != null) {
            List<String> tags =
                    Utilities.splitStringAsTags(URLUtilities.decode(tagsString));
            pageRequest.setTags(tags);
        }

        if (!value.contains(".")) {
            pageRequest.setOtherPageHit(true);
        }
    }

    private void handleTagsContext(String value, HttpServletRequest request)
            throws InvalidRequestException {

        String tagsString = value.replace('+', ' ');
        List<String> tags =
                Utilities.splitStringAsTags(URLUtilities.decode(tagsString));

        int maxSize = WebloggerConfig.getIntProperty(
                "tags.queries.maxIntersectionSize", 3);

        if (tags.size() > maxSize) {
            throw new InvalidRequestException(
                    "max number of tags allowed is " + maxSize + ", "
                            + request.getRequestURL());
        }

        pageRequest.setTags(tags);
        pageRequest.setOtherPageHit(true);
    }

    private boolean isValidDateString(String dateString) {
        return (dateString != null
                && StringUtils.isNumeric(dateString)
                && (dateString.length() == 6 || dateString.length() == 8));
    }
}
