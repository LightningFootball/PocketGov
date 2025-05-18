package com.pocketgov.search.model.engine;


import com.pocketgov.search.model.exp.Exp;
import com.pocketgov.search.model.parser.Parser;
import com.pocketgov.search.model.accessor.SearchFieldAccessor;
import com.pocketgov.search.model.parser.Tokenizer;
import com.pocketgov.search.util.ValidDictionary;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The default implementation of the {@link SearchEngine} interface.
 *
 * <p>
 * This class processes a structured query string and filters a list of objects {@code T}
 * by tokenizing, parsing, and evaluating it against the object’s fields using a {@link SearchFieldAccessor}.
 * It also optionally applies sorting based on the query.
 * </p>
 *
 * <h2>Workflow</h2>
 * <ol>
 *   <li>Builds a {@link ValidDictionary} from the object list</li>
 *   <li>Tokenizes the input query using {@link Tokenizer}</li>
 *   <li>Parses tokens into an expression tree using {@link Parser}</li>
 *   <li>Evaluates each object using the resulting {@link Exp}</li>
 *   <li>Optionally sorts the result if the query includes a {@code #asc+field} or {@code #desc+field}</li>
 * </ol>
 *
 * <h2>Example Query</h2>
 * <pre>{@code
 *     Noah & (#expired or @2026-1+expiryDate) #desc+expiryDate
 * }</pre>
 *
 * @param <T> the type of object to search
 *
 * @author Jinrui Liu @u7832189
 */
public class SearchEngineImpl<T> implements SearchEngine<T> {

    private final SearchFieldAccessor<T> accessor;
    private List<String> errors;

    /**
     * Constructs a search engine with the given field accessor.
     *
     * @param accessor an accessor that provides field values from type {@code T}
     */
    public SearchEngineImpl(SearchFieldAccessor<T> accessor) {
        this.accessor = accessor;
        errors = new ArrayList<>();
    }

    /**
     * Executes a structured search query on the provided list of objects.
     *
     * <p>
     * The query is parsed and evaluated, and results may be sorted using embedded directives
     * such as {@code #asc+field} or {@code #desc+field}.
     * </p>
     *
     * @param query the query string to execute
     * @param list the list of objects to search from
     * @return a filtered (and possibly sorted) list of results
     * @throws Exception if parsing fails
     */
    @Override
    public List<T> search(String query, List<T> list) throws Exception {
        errors.clear();
        ValidDictionary dict = new ValidDictionary(
                accessor.getValidFields(), accessor.getValidTags(), accessor.setValidKeywords(list));
//        ValidDictionary dict = new ValidDictionary(null,null,null);

        Tokenizer tokenizer = new Tokenizer(query, dict);
        errors.addAll(tokenizer.getErrors());
        if(tokenizer.getTokens().isEmpty()){
            return List.of();
        }
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();

        Stream<T> stream = list.stream().filter(item -> exp.evaluate(item, accessor));

        String sortDirection = parser.getSortDirection();
        if (sortDirection != "") {
            String sortField = parser.getSortField();

            Comparator<T> comparator = Comparator.comparing(accessor.getFieldGetter(sortField));

            if (sortDirection != null && sortDirection.equalsIgnoreCase("desc")) {
                comparator = comparator.reversed();
            }
            stream = stream.sorted(comparator);
        }

        return stream.collect(Collectors.toList());

    }
    /**
     * Returns any tokenization or structural errors encountered during query processing.
     *
     * @return list of error messages
     */
    public List<String> getErrors() {
        return errors;
    }
}