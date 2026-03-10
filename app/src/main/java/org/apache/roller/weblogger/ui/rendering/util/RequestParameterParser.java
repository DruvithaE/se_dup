package org.apache.roller.weblogger.ui.rendering.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.roller.weblogger.util.URLUtilities;

import javax.servlet.http.HttpServletRequest;

public class RequestParameterParser {

    private final WeblogPageRequest pageRequest;

    public RequestParameterParser(WeblogPageRequest pageRequest) {
        this.pageRequest = pageRequest;
    }

    public void parse(String pathInfo, HttpServletRequest request)
            throws InvalidRequestException {

        boolean allowParams =
                (pathInfo == null || pageRequest.getWeblogPageName() != null);

        if (!allowParams) {
            resolvePageNumber(request);
            return;
        }

        resolveAnchor(request);

        if (pageRequest.getWeblogAnchor() == null
                && pageRequest.getTags() == null) {

            resolveDate(request);
            resolveCategory(request);
        }

        resolvePageNumber(request);
    }

    private void resolveAnchor(HttpServletRequest request) {
        String anchor = request.getParameter("entry");
        if (StringUtils.isNotEmpty(anchor)) {
            pageRequest.setWeblogAnchor(anchor);
            return;
        }

        anchor = request.getParameter("anchor");
        if (StringUtils.isNotEmpty(anchor)) {
            pageRequest.setWeblogAnchor(anchor);
        }
    }

    private void resolveDate(HttpServletRequest request)
            throws InvalidRequestException {

        String date = request.getParameter("date");

        if (date != null) {
            if (!isValidDateString(date)) {
                throw new InvalidRequestException(
                        "invalid date, " + request.getRequestURL());
            }
            pageRequest.setWeblogDate(date);
        }
    }

    private void resolveCategory(HttpServletRequest request) {
        if (request.getParameter("cat") != null) {
            pageRequest.setWeblogCategoryName(
                    URLUtilities.decode(request.getParameter("cat")));
        }
    }

    private void resolvePageNumber(HttpServletRequest request) {
        try {
            if (request.getParameter("page") != null) {
                pageRequest.setPageNum(
                        Integer.parseInt(request.getParameter("page")));
            }
        } catch (NumberFormatException ignored) {}
    }

    private boolean isValidDateString(String dateString) {
        return (dateString != null
                && StringUtils.isNumeric(dateString)
                && (dateString.length() == 6 || dateString.length() == 8));
    }
}
