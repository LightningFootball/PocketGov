package com.pocketgov.presenter;


/**
 * Interface for SearchPresenter.
 * Presenter handles logic from the View (SearchFragment),
 * processes the search query, and returns results via the View interface.
 */
public interface SearchPresenter {

    /**
     * Called when user submits a search query.
     * @param query structured user input query, e.g. "tax & @2025-04"
     */
    void onSearch(String query);

}
