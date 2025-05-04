package com.pocketgov.search.presenter;

import com.pocketgov.search.SearchContract;
import com.pocketgov.search.model.engine.SearchEngine;

import java.util.List;
import java.util.Objects;

/**
 * Generic implementation of SearchContract.Presenter
 *
 * @param <T> the type of items being searched (e.g., PassportInfo, User)
 *
 * @author Jinrui Liu
 *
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

    @Override
    public void performSearch(String query, List<T> data) {
        if (query == null || query.trim().isEmpty()) {
            view.showEmptyQueryMessage();
            return;
        }

        try {
            List<T> results = searchEngine.search(query, data);

            if (results.isEmpty()) {
                view.showSearchError("No results found.");
            } else {
                view.showSearchResults(results);
            }
        } catch (Exception e) {
            view.showSearchError("Search failed: " + e.getMessage());
        }
    }

    @Override
    public void detachView() {
        this.view = null; // Release the view reference
        // Optionally, cancel any ongoing background tasks associated with the view
        System.out.println("SearchPresenterImpl: View detached.");
    }
}
