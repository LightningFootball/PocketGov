package com.pocketgov.search.presenter;

import com.pocketgov.search.SearchContract;
import com.pocketgov.search.model.engine.SearchEngine;

import java.util.List;
import java.util.Objects;

/**
 * Generic implementation of SearchContract.Presenter.
 * Acts as the bridge between the View and the SearchEngine.
 *
 * @param <T> the type of search result items (e.g., PassportInfo, User)
 * @author Jinrui Liu @u7832189
 */
public class SearchPresenter<T> implements SearchContract.Presenter<T> {
    private final SearchEngine<T> searchEngine;

    public SearchPresenter(SearchEngine<T> searchEngine) {
        this.searchEngine = Objects.requireNonNull(searchEngine, "SearchEngine cannot be null");
    }


    /**
     * Performs the search using the provided query and dataset.
     * Validates query and handles both results and error feedback.
     *
     * @param query the raw input query string
     * @param data  the list of data items to search against
     */
    @Override
    public List<T> performSearch(String query, List<T> data) {
        if (query == null || query.trim().isEmpty()) {
            return data;
        }

        try {
            List<String> errors;
            List<T> results = searchEngine.search(query, data);
            errors = searchEngine.getErrors();

            if (!errors.isEmpty()) {
                // todo: figure out how to show errors
            }

            return results;
        } catch (Exception e) {
            return List.of();
        }
    }
}
