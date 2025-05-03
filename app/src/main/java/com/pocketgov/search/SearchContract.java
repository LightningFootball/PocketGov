package com.pocketgov.search;

import java.util.List;

/**
 * MVP Contract for Search functionality.
 * Defines interfaces for Search View and Presenter.
 *
 * @param <T> the type of search result item (e.g., PassportInfo, User)
 *
 * @author Jinrui Liu
 */
public interface SearchContract<T> {

    /**
     * View interface to be implemented by the UI (e.g., Activity/Fragment).
     */
    interface View<T> {
        /**
         * Called when search succeeds with results.
         */
        void showSearchResults(List<T> results);

        /**
         * Called when search fails due to invalid input or internal error.
         */
        void showSearchError(String message);

        /**
         * Called when the search input is empty or incomplete.
         */
        void showEmptyQueryMessage();
    }

    /**
     * Presenter interface to be implemented by the business logic class.
     */
    interface Presenter<T> {
        /**
         * Performs the actual search based on the input query and dataset.
         *
         * @param query the search query string
         * @param data  the list of all possible items to search within
         */
        void performSearch(String query, List<T> data);

        /**
         * Called when the view is detached/destroyed.
         */
        void detachView();
    }
}
