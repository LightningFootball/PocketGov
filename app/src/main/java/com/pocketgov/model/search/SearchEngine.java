package com.pocketgov.model.search;

import com.pocketgov.repository.FileInfo;

import java.util.List;

/**
 * SearchEngine is a factory-style wrapper for executing structured search queries.
 * It simplifies access to Tokenizer, Parser, Evaluator via SearchProcessor.
 *
 * Usage:
 *   SearchEngine engine = SearchEngine.createDefault();
 *   List<FileInfo> results = engine.search("tax & @2024-04", files);
 *
 * @author Jinrui
 */
public class SearchEngine {

    private final SearchProcessor processor;

    private SearchEngine(SearchProcessor processor) {
        this.processor = processor;
    }

    /**
     * Creates a default SearchEngine instance using the default processor.
     *
     * @return SearchEngine instance
     */
    public static SearchEngine createDefault() {
        return new SearchEngine(new SearchProcessor());
    }

    /**
     * Search given files with a structured query string.
     *
     * @param query structured query like "tax & @2024-04"
     * @param files list of files to be searched
     * @return matched FileInfo list
     */
    public List<FileInfo> search(String query, List<FileInfo> files) {
        return processor.process(query, files);
    }
}
