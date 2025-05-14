package com.pocketgov.search.model.engine;

import java.util.List;

/**
 * A generic interface for executing structured search queries over a list of objects.
 *
 * <p>
 * Implementations of this interface are expected to:
 * <ul>
 *   <li>Parse the input query string using a defined grammar</li>
 *   <li>Evaluate the resulting expression tree against each object in the list</li>
 *   <li>Optionally support sorting and collect error messages from parsing</li>
 * </ul>
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 *     SearchEngine<PassportInfo> engine = SearchEngineFactory.forPassport();
 *     List<PassportInfo> results = engine.search("Noah & #expired", passportList);
 * }</pre>
 *
 * @param <T> the type of objects to be searched
 *
 * @author Jinrui Liu @u7832189
 */
public interface SearchEngine<T> {
    /**
     * Executes a structured query over a list of items.
     *
     * @param query the structured query string to be parsed and evaluated
     * @param list  the list of objects to filter
     * @return a list of items that match the query
     * @throws Exception if the query is malformed or parsing fails
     */
    List<T> search(String query, List<T> list) throws Exception;
    /**
     * Returns any parsing or evaluation errors encountered during the last search.
     *
     * @return list of error messages
     */
    List<String> getErrors();
}