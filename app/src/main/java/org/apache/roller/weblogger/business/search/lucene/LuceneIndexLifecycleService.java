package org.apache.roller.weblogger.business.search.lucene;

import java.io.IOException;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.miscellaneous.LimitTokenCountAnalyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;

public class LuceneIndexLifecycleService {

    private final LuceneIndexAccess luceneAccess;
    private IndexReader reader;

    public LuceneIndexLifecycleService(LuceneIndexAccess luceneAccess) {
        this.luceneAccess = luceneAccess;
    }

    public synchronized IndexReader getReader() throws IOException {
        if (reader == null) {
            reader = luceneAccess.openReader();
        }
        return reader;
    }

    public synchronized void resetReader() {
        reader = null;
    }

    public void deleteIndex() throws IOException {
        luceneAccess.deleteIndex();
    }

    public void createIndex(Directory dir) throws IOException {

        IndexWriterConfig config =
                new IndexWriterConfig(
                        new LimitTokenCountAnalyzer(
                                luceneAccess.getAnalyzer(), 128));

        try (IndexWriter writer = new IndexWriter(dir, config)) {
            // initialize empty index
        }
    }

    public Analyzer getAnalyzer() {
        return luceneAccess.getAnalyzer();
    }
}
