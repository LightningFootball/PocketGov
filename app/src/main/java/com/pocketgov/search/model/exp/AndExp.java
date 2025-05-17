package com.pocketgov.search.model.exp;


import com.pocketgov.search.model.accessor.SearchFieldAccessor;
/**
 * A binary expression node representing logical conjunction (AND) in a search query.
 *
 * <p>
 * {@code AndExp} evaluates to {@code true} if both the left and right subexpressions evaluate to {@code true}.
 * It corresponds to expressions using the {@code &} operator (or the keyword {@code and}) in structured queries.
 * </p>
 *
 * <p>
 * Example representation:
 * <pre>{@code
 *     Noah & #expired
 * }</pre>
 * will be parsed into:
 * <pre>{@code
 *     new AndExp(
 *         new ValueExp(Token(KEYWORD, "Noah")),
 *         new ValueExp(Token(TAG, "expired"))
 *     )
 * }</pre>
 * </p>
 *
 * @author Jinrui Liu @u7832189
 */
public class AndExp extends Exp {
    private final Exp left;
    private final Exp right;
    /**
     * Constructs an AndExp with a left and right subexpression.
     *
     * @param left  the left-hand side expression
     * @param right the right-hand side expression
     */
    public AndExp(Exp left, Exp right) {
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
     * Returns a string representation of this AND expression,
     * enclosed in parentheses and joined by '&'.
     *
     * @return string form of the expression, e.g., "(a & b)"
     */
    @Override
    public String show() {
        return "(" + left.show() + " & " + right.show() + ")";
    }
    /**
     * Evaluates this expression on the given object.
     * Returns true only if both left and right expressions evaluate to true.
     *
     * @param obj the object to evaluate
     * @param accessor the field accessor
     * @param <T> the object type
     * @return true if both subexpressions match; false otherwise
     */
    @Override
    public <T> boolean evaluate(T obj, SearchFieldAccessor<T> accessor) {
        return left.evaluate(obj, accessor) && right.evaluate(obj, accessor);
    }
}
