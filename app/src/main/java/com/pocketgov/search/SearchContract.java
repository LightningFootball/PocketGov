package com.pocketgov.search;

import java.util.List;
import java.util.Set;

/**
 * MVP Contract for structured search functionality.
 * Defines interfaces for Search View and Presenter.
 *
 * <p>
 * Supported Search Syntax:
 * </p>
 *
 * <h3>1. Keyword Search</h3>
 * <ul>
 *   <li>Plain text for general keyword match</li>
 *   <li>Example: {@code Noah}, {@code China}</li>
 * </ul>
 *
 * <h3>2. Tag Search</h3>
 * <ul>
 *   <li>Use {@code #} to indicate tags</li>
 *   <li>Example: {@code #expired}, {@code #unexpired}</li>
 * </ul>
 *
 * <h3>3. Date Filter</h3>
 * <ul>
 *   <li>Use {@code @YYYY[-MM[-DD]][+field]}</li>
 *   <li>Examples: {@code @2026}, {@code @2024-03+expiryDate}, {@code @1990-12-01+dateOfBirth}</li>
 * </ul>
 *
 * <h3>4. Sorting</h3>
 * <ul>
 *   <li>Use {@code #asc+field} or {@code #desc+field}</li>
 *   <li>Example: {@code #asc+firstName}, {@code #desc+expiryDate}</li>
 * </ul>
 *
 * <h3>5. Logical Operators</h3>
 * <ul>
 *   <li>AND: {@code &} or {@code and}</li>
 *   <li>OR: {@code |} or {@code or}</li>
 *   <li>Example: {@code Noah & #expired}, {@code China or #unexpired}</li>
 * </ul>
 *
 * <h3>6. Grouping</h3>
 * <ul>
 *   <li>Use parentheses to group conditions</li>
 *   <li>Example: {@code (Noah & #expired) | @2026+expiryDate}</li>
 * </ul>
 *
 * @param <T> the type of search result (e.g., PassportInfo)
 *
 * @author Jinrui Liu @u7832189
 */
public interface SearchContract<T> {

    /**
     * View interface to be implemented by the UI (e.g., Activity/Fragment).
     */
    interface View<T> {
        void showSearchResults(List<T> results);

        void showSearchError(List<T> results, List<String> message);

        void showSearchEmpty(List<String> message);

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
        List<T> performSearch(String query, List<T> data);

        Set<String> getErrorList();
    }
}
