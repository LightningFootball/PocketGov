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
 * @author Jinrui Liu
 */
public class SearchPresenter<T> implements SearchContract.Presenter<T> {

    private SearchContract.View<T> view;
    private final SearchEngine<T> searchEngine;

    /**
     * Constructs a SearchPresenter.
     *
     * @param view the view to be updated with search results or errors
     * @param searchEngine the engine that performs the actual search
     */
    public SearchPresenter(SearchContract.View<T> view, SearchEngine<T> searchEngine) {
        this.view = Objects.requireNonNull(view, "SearchPresenter view cannot be null");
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
    public void performSearch(String query, List<T> data) {
        if (query == null || query.trim().isEmpty()) {
            view.showEmptyQueryMessage();
            return;
        }

        try {
            List<String> errors;
            List<T> results = searchEngine.search(query, data);
            errors = searchEngine.getErrors();

            // If results are empty but parser had errors, show empty with explanations
            if (results.isEmpty()) {
                view.showSearchEmpty(errors);
            } else if (!errors.isEmpty()) {
                view.showSearchError(results, errors);
            } else {
                view.showSearchResults(results);
            }
        } catch (Exception e) {
            view.showSearchEmpty(List.of("Unexpected search error: " + e.getMessage()));
        }
    }

    @Override
    public void detachView() {
        this.view = null; // Release the view reference
        // Optionally, cancel any ongoing background tasks associated with the view
        System.out.println("SearchPresenterImpl: View detached.");
    }
}
