package com.pocketgov.search.presenter;

import com.pocketgov.search.SearchContract;
import com.pocketgov.search.model.engine.SearchEngine;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Generic implementation of SearchContract.Presenter.
 * Acts as the bridge between the View and the SearchEngine.
 *
 * @param <T> the type of search result items (e.g., PassportInfo, User)
 * @author Jinrui Liu @u7832189
 * @author Ying Chang @u7905019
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
            List<T> results = searchEngine.search(query, data);

            return results;
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * When fuzzy search is implemented and the entered content cannot be searched directly, return
     * the error String set.
     * Just a notice, the results will be displayed at the same time.
     *
     * @return a Set<String> containing unique error messages, or null if an error occurs
     * @author Ying Chang @u7905019
     */
    @Override
    public Set<String> getErrorList() {
        try {
            List<String> errors;
            errors = searchEngine.getErrors();
            Set<String> errorSet=new HashSet<>(errors);
            return errorSet;
        } catch (Exception e) {
            return null;
        }
    }
}
