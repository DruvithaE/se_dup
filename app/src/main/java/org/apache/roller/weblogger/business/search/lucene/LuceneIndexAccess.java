package org.apache.roller.weblogger.business.search.lucene;

import java.io.IOException;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.store.Directory;

interface LuceneIndexAccess {

    IndexReader openReader() throws IOException;
    void deleteIndex() throws IOException;

    Directory openDirectory() throws IOException;

    Analyzer getAnalyzer();
}
