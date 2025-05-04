package com.pocketgov.search;

import com.pocketgov.authentication.model.User;
import com.pocketgov.passport.model.PassportInfo;

import java.util.List;

import javax.annotation.Syntax;

import kotlin.collections.Grouping;
/**
 * MVP Contract for Search functionality.
 * Defines interfaces for Search View and Presenter.
 *
 * Supported Search Syntax:
 *
 * 1. Keyword Search:
 *    - Type plain words for general keyword matching
 *      e.g., `passport`, `Anderson`
 *
 * 2. Tag Search:
 *    - Use # to specify tags
 *      e.g., `#expired`
 *
 * 3. Date Filter:
 *    - Use @ to specify a date (year, month, day), optionally followed by +field
 *      e.g., `@2025`, `@2024-03`, `@1990-12-01+expiryDate`
 *
 * 4. Sorting:
 *    - Use #asc+field or #desc+field for ascending or descending sort
 *      e.g., `#asc+Firstname`, `#desc+expiryDate`
 *
 * 5. Logical Operators:
 *    - AND: use `&` or `and` (both are supported)
 *    - OR:  use `|` or `or`
 *      e.g., `ACT & #tax`, `Noah | Smith`
 *
 * 6. Grouping:
 *    - Use parentheses () to group expressions and control precedence
 *      e.g., `(ACT & #tax) | @2025+issueDate`
 *
 * ⚠ Notes:
 * - Always use spaces to separate different tokens (except: ')','(')
 * - Date filters must use `+field` to specify the target date field
 * - Only one sorting field is allowed per query
 *
 * @param <T> the type of search result item (e.g., PassportInfo, User)
 * @author Jinrui Liu
 */
public interface SearchContract<T> {

    /**
     * View interface to be implemented by the UI (e.g., Activity/Fragment).
     */
    interface View<T> {
        /**
         * Displays the search results when the query is successful.
         *
         * @param results a list of matched items
         */
        void showSearchResults(List<T> results);

        /**
         * Displays an error message when the query is invalid or internal errors occur.
         *
         * @param results partial results (if any)
         * @param message a list of error descriptions
         */
        void showSearchError(List<T> results, List<String> message);


        /**
         * Called when the query is valid but yields no results.
         *
         * @param message explanation of why no results were found
         */
        void showSearchEmpty(List<String> message);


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
