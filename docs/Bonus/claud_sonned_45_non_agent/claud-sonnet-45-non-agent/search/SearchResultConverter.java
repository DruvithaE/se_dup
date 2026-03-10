/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  The ASF licenses this file to You
 * under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.roller.weblogger.business.refactored.search;

import org.apache.lucene.search.ScoreDoc;
import org.apache.roller.weblogger.WebloggerException;
import org.apache.roller.weblogger.business.URLStrategy;
import org.apache.roller.weblogger.business.search.SearchResultList;
import org.apache.roller.weblogger.business.search.lucene.SearchOperation;

/**
 * Converts Lucene search hits to weblog entry results.
 * Extracted from LuceneIndexManager.convertHitsToEntryList() which exhibited Feature Envy.
 * This class belongs with result processing, not index management.
 */
public class SearchResultConverter {
    
    /**
     * Convert Lucene hits to weblog entry wrapper list.
     * 
     * @param hits The Lucene score documents
     * @param search The search operation with searcher
     * @param criteria The search criteria
     * @param urlStrategy The URL strategy for links
     * @return Search result list
     * @throws WebloggerException if conversion fails
     */
    public SearchResultList convertHits(
            ScoreDoc[] hits,
            SearchOperation search,
            SearchCriteria criteria,
            URLStrategy urlStrategy) throws WebloggerException {
        
        validateInputs(hits, search, criteria);
        
        PaginationCalculator pagination = new PaginationCalculator(
            hits.length,
            criteria.getPageNumber(),
            criteria.getResultsPerPage()
        );
        
        HitProcessor processor = new HitProcessor(search, urlStrategy);
        var results = processor.processHits(
            hits,
            pagination.getOffset(),
            pagination.getLimit(),
            criteria.getWeblogHandle(),
            !criteria.isSiteWide()
        );
        
        return new SearchResultList(
            results.getEntries(),
            results.getCategories(),
            pagination.getLimit(),
            pagination.getOffset()
        );
    }
    
    private void validateInputs(ScoreDoc[] hits, SearchOperation search, SearchCriteria criteria) {
        if (hits == null) {
            throw new IllegalArgumentException("Hits cannot be null");
        }
        if (search == null) {
            throw new IllegalArgumentException("Search operation cannot be null");
        }
        if (criteria == null) {
            throw new IllegalArgumentException("Search criteria cannot be null");
        }
    }
    
    /**
     * Helper class to calculate pagination parameters.
     * Eliminates complex calculation logic from main method.
     */
    private static class PaginationCalculator {
        private final int offset;
        private final int limit;
        
        public PaginationCalculator(int totalHits, int pageNumber, int resultsPerPage) {
            this.offset = calculateOffset(totalHits, pageNumber, resultsPerPage);
            this.limit = calculateLimit(totalHits, offset, resultsPerPage);
        }
        
        private int calculateOffset(int totalHits, int pageNumber, int resultsPerPage) {
            int calculatedOffset = pageNumber * resultsPerPage;
            return (calculatedOffset >= totalHits) ? 0 : calculatedOffset;
        }
        
        private int calculateLimit(int totalHits, int offset, int resultsPerPage) {
            return Math.min(resultsPerPage, totalHits - offset);
        }
        
        public int getOffset() {
            return offset;
        }
        
        public int getLimit() {
            return limit;
        }
    }
}
