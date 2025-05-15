package com.pocketgov.search.model.exp;


import com.pocketgov.search.model.accessor.SearchFieldAccessor;
/**
 * The abstract base class for all expression nodes in the search query tree.
 *
 * <p>
 * Subclasses of {@code Exp} represent different types of query expressions,
 * such as value expressions ({@link ValueExp}) and composite expressions
 * like logical AND ({@link AndExp}) or OR ({@link OrExp}).
 * </p>
 *
 * <p>
 * Each expression can be:
 * <ul>
 *   <li>Displayed as a string using {@link #show()}</li>
 *   <li>Evaluated against an object using {@link #evaluate(Object, SearchFieldAccessor)}</li>
 * </ul>
 * </p>
 *
 * <p>
 * This class defines the core interface used by the parser and evaluator to handle
 * structured search queries.
 * </p>
 *
 * @author Jinrui Liu @u7832189
 */
public abstract class Exp {
    /**
     * Returns a string representation of the expression.
     *
     * @return textual representation of the expression
     */
    public abstract String show();
    /**
     * Evaluates the expression on the given object using a field accessor.
     *
     * @param obj the object to evaluate
     * @param accessor provides field access for evaluation
     * @param <T> the type of the input object
     * @return true if the expression matches the object; false otherwise
     */
    public abstract <T> boolean evaluate(T obj, SearchFieldAccessor<T> accessor);

}
