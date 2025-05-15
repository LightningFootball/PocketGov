package com.pocketgov.search.model.exp;


import com.pocketgov.search.model.accessor.SearchFieldAccessor;
/**
 * A binary expression node representing logical disjunction (OR) in a search query.
 *
 * <p>
 * {@code OrExp} evaluates to {@code true} if either the left or right subexpression evaluates to {@code true}.
 * It corresponds to expressions using the {@code |} operator (or the keyword {@code or}) in structured queries.
 * </p>
 *
 * <p>
 * Example representation:
 * <pre>{@code
 *     #expired or @2026-1+expiryDate
 * }</pre>
 * will be parsed into:
 * <pre>{@code
 *     new OrExp(
 *         new ValueExp(Token(TAG, "expired")),
 *         new ValueExp(Token(TIME, "2026-01", "expiryDate"))
 *     )
 * }</pre>
 * </p>
 *
 * @author Jinrui Liu @u7832189
 */
public class OrExp extends Exp {

    private final Exp left;
    private final Exp right;
    /**
     * Constructs an OrExp with a left and right subexpression.
     *
     * @param left  the left-hand side expression
     * @param right the right-hand side expression
     */
    public OrExp(Exp left, Exp right) {
        this.left = left;
        this.right = right;
    }

    public Exp getLeft() {
        return left;
    }

    public Exp getRight() {
        return right;
    }
    /**
     * Returns a string representation of this OR expression,
     * enclosed in parentheses and joined by '|'.
     *
     * @return string form of the expression, e.g., "(a | b)"
     */
    @Override
    public String show() {
        return "(" + left.show() + " | " + right.show() + ")";
    }
    /**
     * Evaluates this expression on the given object.
     * Returns true if either the left or right expression evaluates to true.
     *
     * @param obj the object to evaluate
     * @param accessor the field accessor
     * @param <T> the object type
     * @return true if any subexpression matches; false otherwise
     */
    @Override
    public <T> boolean evaluate(T obj, SearchFieldAccessor<T> accessor) {
        return left.evaluate(obj, accessor) || right.evaluate(obj, accessor);
    }
}
