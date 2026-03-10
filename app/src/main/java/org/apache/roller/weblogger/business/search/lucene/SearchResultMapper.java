package org.apache.roller.weblogger.business.search.lucene;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.lucene.document.Document;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopFieldDocs;
import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.URLStrategy;
import org.apache.roller.weblogger.business.WeblogEntryManager;
import org.apache.roller.weblogger.business.Weblogger;
import org.apache.roller.weblogger.business.WebloggerFactory;
import org.apache.roller.weblogger.business.search.SearchResultList;
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.roller.weblogger.pojos.wrapper.WeblogEntryWrapper;

public class SearchResultMapper {

    public static SearchResultList map(
            SearchOperation search,
            int pageNum,
            int entryCount,
            String weblogHandle,
            boolean websiteSpecificSearch,
            URLStrategy urlStrategy)
            throws WebloggerException {

        TopFieldDocs docs = search.getResults();
        ScoreDoc[] hits = docs.scoreDocs;

        List<WeblogEntryWrapper> results = new ArrayList<>();
        Set<String> categories = new TreeSet<>();
        TreeSet<String> categorySet = new TreeSet<>();

        int offset = pageNum * entryCount;
        if (offset >= hits.length) {
            offset = 0;
        }

        int limit = Math.min(entryCount, hits.length - offset);

        try {
            Weblogger roller = WebloggerFactory.getWeblogger();
            WeblogEntryManager weblogMgr = roller.getWeblogEntryManager();

            Timestamp now = new Timestamp(new Date().getTime());

            for (int i = offset; i < offset + limit; i++) {

                Document doc = search.getSearcher().doc(hits[i].doc);

                WeblogEntry entry =
                        weblogMgr.getWeblogEntry(
                                doc.getField(FieldConstants.ID).stringValue());

                if (entry != null && entry.getPubTime().before(now)) {
                    results.add(WeblogEntryWrapper.wrap(entry, urlStrategy));
                }
            }

            if (!categorySet.isEmpty()) {
                categories = categorySet;
            }

            return new SearchResultList(results, categories, limit, offset);

        } catch (IOException e) {
            throw new WebloggerException(e);
        }
    }
}
