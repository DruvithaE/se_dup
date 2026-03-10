package org.apache.roller.weblogger.business.search.lucene;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.store.Directory;
import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.InitializationException;
import org.apache.roller.weblogger.business.URLStrategy;
import org.apache.roller.weblogger.business.Weblogger;
import org.apache.roller.weblogger.business.search.IndexManager;
import org.apache.roller.weblogger.business.search.SearchResultList;
import org.apache.roller.weblogger.config.WebloggerConfig;
import org.apache.roller.weblogger.config.WebloggerRuntimeConfig;
import org.apache.roller.weblogger.pojos.Weblog;
import org.apache.roller.weblogger.pojos.WeblogEntry;
import org.apache.lucene.index.IndexReader;


@com.google.inject.Singleton
public class LuceneIndexManager implements IndexManager {

    private static final Log logger =
            LogFactory.getLog(LuceneIndexManager.class);

    private final Weblogger roller;
    private final IndexOperationScheduler scheduler;
    private final LuceneIndexLifecycleService lifecycleService;
    private final IndexConsistencyService consistencyService;
    private final LuceneIndexAccess luceneAccess;

    private final ReadWriteLock rwl = new ReentrantReadWriteLock();

    private boolean searchEnabled = true;
    private boolean inconsistentAtStartup = false;

    private final String indexDir;

    @com.google.inject.Inject
    protected LuceneIndexManager(Weblogger roller) {

        this.roller = roller;

        String enabled = WebloggerConfig.getProperty("search.enabled");
        if ("false".equalsIgnoreCase(enabled)) {
            this.searchEnabled = false;
        }

        this.indexDir =
                WebloggerConfig.getProperty("search.index.dir")
                        .replace('/', File.separatorChar);

        this.luceneAccess = new DefaultLuceneIndexAccess(indexDir);

        this.scheduler = new IndexOperationScheduler(roller);
        this.lifecycleService =
                new LuceneIndexLifecycleService(luceneAccess);
        this.consistencyService =
                new IndexConsistencyService(indexDir);

        logger.info("search enabled: " + this.searchEnabled);
        logger.info("index dir: " + this.indexDir);
    }

    // ----------------------------------------------------------------
    // Initialization
    // ----------------------------------------------------------------

    @Override
    public void initialize() throws InitializationException {

        if (!searchEnabled) {
            return;
        }

        try {

            if (consistencyService.isMarkedInconsistent()) {
                inconsistentAtStartup = true;
                lifecycleService.deleteIndex();
            } else {
                new File(indexDir).mkdirs();
                consistencyService.mark();
            }

            if (indexExists()) {
                lifecycleService.getReader();
            } else {
                inconsistentAtStartup = true;
                lifecycleService.deleteIndex();

                Directory dir = luceneAccess.openDirectory();
                lifecycleService.createIndex(dir);
            }

            if (inconsistentAtStartup) {
                logger.info("Index inconsistent. Rebuilding...");
                rebuildWeblogIndex();
            } else {
                logger.info("Lucene index initialized.");
            }

        } catch (Exception e) {
            throw new InitializationException("Lucene init failed", e);
        }
    }

    private boolean indexExists() {
        try {
            return DirectoryReader.indexExists(luceneAccess.openDirectory());
        } catch (IOException e) {
            logger.error("Error checking index existence", e);
        }
        return false;
    }
    public synchronized IndexReader getSharedIndexReader() {
        try {
            return lifecycleService.getReader();
        } catch (IOException e) {
            throw new RuntimeException("Unable to open shared IndexReader", e);
        }
    }


    // ----------------------------------------------------------------
    // Index Operations
    // ----------------------------------------------------------------

    @Override
    public void rebuildWeblogIndex() throws WebloggerException {
        scheduler.schedule(new RebuildWebsiteIndexOperation(roller, this, null));
    }

    @Override
    public void rebuildWeblogIndex(Weblog website) throws WebloggerException {
        scheduler.schedule(new RebuildWebsiteIndexOperation(roller, this, website));
    }

    @Override
    public void removeWeblogIndex(Weblog website) throws WebloggerException {
        scheduler.schedule(new RemoveWebsiteIndexOperation(roller, this, website));
    }

    @Override
    public void addEntryIndexOperation(WeblogEntry entry) throws WebloggerException {
        scheduler.schedule(new AddEntryOperation(roller, this, entry));
    }

    @Override
    public void addEntryReIndexOperation(WeblogEntry entry) throws WebloggerException {
        scheduler.schedule(new ReIndexEntryOperation(roller, this, entry));
    }

    @Override
    public void removeEntryIndexOperation(WeblogEntry entry) throws WebloggerException {
        scheduler.executeNow(new RemoveEntryOperation(roller, this, entry));
    }

    // ----------------------------------------------------------------
    // Search
    // ----------------------------------------------------------------

    @Override
    public SearchResultList search(
            String term,
            String weblogHandle,
            String category,
            String locale,
            int pageNum,
            int entryCount,
            URLStrategy urlStrategy)
            throws WebloggerException {

        SearchOperation search = new SearchOperation(this);

        search.setTerm(term);

        boolean weblogSpecific =
                !WebloggerRuntimeConfig.isSiteWideWeblog(weblogHandle);

        if (weblogSpecific) {
            search.setWeblogHandle(weblogHandle);
        }

        if (category != null) {
            search.setCategory(category);
        }

        if (locale != null) {
            search.setLocale(locale);
        }

        scheduler.executeNow(search);

        if (search.getResultsCount() >= 0) {
            return SearchResultMapper.map(
                    search,
                    pageNum,
                    entryCount,
                    weblogHandle,
                    weblogSpecific,
                    urlStrategy);
        }

        throw new WebloggerException("Search execution failed");
    }

    // ----------------------------------------------------------------
    // Utilities
    // ----------------------------------------------------------------

    public Analyzer getAnalyzer() {
        return lifecycleService.getAnalyzer();
    }

    public Directory openDirectory() throws IOException {
        return luceneAccess.openDirectory();
    }

    public ReadWriteLock getReadWriteLock() {
        return rwl;
    }

    @Override
    public boolean isInconsistentAtStartup() {
        return inconsistentAtStartup;
    }

    public void resetSharedReader() {
        lifecycleService.resetReader();
    }

    // ----------------------------------------------------------------
    // Shutdown
    // ----------------------------------------------------------------

    @Override
    public void release() {
    }

    @Override
    public void shutdown() {
        consistencyService.clear();
    }
}
