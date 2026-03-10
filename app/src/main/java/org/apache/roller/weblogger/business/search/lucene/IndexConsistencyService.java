package org.apache.roller.weblogger.business.search.lucene;

import java.io.File;
import java.io.IOException;

public class IndexConsistencyService {

    private final File marker;

    public IndexConsistencyService(String indexDir) {
        this.marker =
                new File(indexDir + File.separator + ".index-inconsistent");
    }

    public boolean isMarkedInconsistent() {
        return marker.exists();
    }

    public void mark() throws IOException {
        marker.createNewFile();
    }

    public void clear() {
        marker.delete();
    }
}
