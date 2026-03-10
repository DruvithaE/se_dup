package org.apache.roller.weblogger.business.search.lucene;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import org.apache.commons.beanutils.ConstructorUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.apache.roller.weblogger.config.WebloggerConfig;

class DefaultLuceneIndexAccess implements LuceneIndexAccess {

    private final String indexDir;

    DefaultLuceneIndexAccess(String indexDir) {
        this.indexDir = indexDir;
    }

    @Override
    public IndexReader openReader() throws IOException {
        return DirectoryReader.open(openDirectory());
    }
    @Override
    public void deleteIndex() throws IOException {
        try (FSDirectory directory = FSDirectory.open(Path.of(indexDir))) {
            for (String file : directory.listAll()) {
                Files.delete(Path.of(indexDir, file));
            }
        }
    }

    @Override
    public Directory openDirectory() throws IOException {
        return FSDirectory.open(Path.of(indexDir));
    }

    @Override
    public Analyzer getAnalyzer() {
        return new StandardAnalyzer();
    }

}
