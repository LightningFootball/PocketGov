package com.pocketgov.search.model.parser;

import java.util.Objects;

/**
 * Represents a single token in a structured search query.
 *
 * <p>
 * A Token is the atomic unit of meaning extracted from the user's input. It can represent a keyword,
 * tag, logical operator, time filter, grouping symbol, or sort instruction.
 * </p>
 *
 * <p>For example, the query:</p>
 * <pre>
 *     Noah & (#expired or @2026-1+expiryDate) #desc+expiryDate
 * </pre>
 * will be tokenized into:
 * <ul>
 *   <li>KEYWORD "Noah"</li>
 *   <li>AND "&"</li>
 *   <li>LPAREN "("</li>
 *   <li>TAG "expired"</li>
 *   <li>OR "|"</li>
 *   <li>TIME "2026-01" with field "expiryDate"</li>
 *   <li>RPAREN ")"</li>
 *   <li>SORT_DESC "expiryDate"</li>
 * </ul>
 *
 * <p>
 * Each Token contains:
 * <ul>
 *   <li>a {@link Type} — the syntactic role (e.g., {@code KEYWORD}, {@code TIME}, {@code SORT_DESC})</li>
 *   <li>a {@code value} — the string representation of the token</li>
 *   <li>an optional {@code field} — only applicable for {@code TIME}</li>
 * </ul>
 * </p>
 *
 * <p>
 * Tokens are produced by {@link Tokenizer} and consumed by a parser or evaluator to interpret the query meaning.
 * </p>
 *
 * @author Jinrui Liu @u7832189
 */
public class Token {

    /**
     * The string value of the token.
     */
    private final String value;

    /**
     * The category of the token.
     */
    private final Type type;

    /**
     * optional field for things like time field (e.g., expiryDate)
     */
    private String field;

    /**
     * Token type definitions representing the possible elements in a structured query.
     */
    public enum Type {
        /**
         * A generic search keyword (e.g. "Noah").
         */
        KEYWORD,
        /**
         * A tag prefixed with '#' (e.g. "#expired").
         */
        TAG,
        /**
         * Logical AND operator, represented by '&' or "and".
         */
        AND,
        /**
         * Logical OR operator, represented by '|' or "or".
         */
        OR,
        /**
         * A temporal filter(e.g. "@2025", "@2025-04", "@2025-4", "@2025-04-23"), optionally with +field( e,g. @2025-4+expiryDate).
         */
        TIME,
        /**
         * Left parenthesis, used for grouping subexpressions: '('.
         */
        LPAREN,
        /**
         * Right parenthesis: ')'.
         */
        RPAREN,
        /**
         * Sorting directive: ascending, e.g. "#asc+expiryDate".
         */
        SORT_ASC,
        /**
         * Sorting directive: descending, e.g. "#desc+firstname".
         */
        SORT_DESC,
        /**
         * no query.
         */
        NULL,
    }


    /**
     * Thrown when trying to construct or consume a token that does not match any legal pattern.
     */
    public static class IllegalTokenException extends IllegalArgumentException {
        public IllegalTokenException(String errorMsg) {
            super(errorMsg);
        }
    }

    /**
     * Constructs a new token with a specified value and type.
     *
     * @param value the string value of the token
     * @param type  the {@link Type} of the token
     */
    public Token(String value, Type type) {
        this(value, type, null);
    }

    /**
     * Constructs a new token with a value, type, and associated field.
     *
     * @param value the string value of the token
     * @param type  the {@link Type} of the token
     * @param field optional field name for TIME tokens
     */
    public Token(String value, Type type, String field) {
        this.value = value;
        this.type = type;
        this.field = field;
    }

    /**
     * Returns the associated field name, if any.
     *
     * @return field name or null
     */
    public String getField() {
        return field;
    }

    /**
     * @return the string value of this token.
     */
    public String getValue() {
        return value;
    }

    /**
     * @return the type of this token.
     */
    public Type getType() {
        return type;
    }

    @Override
    public String toString() {
        return value + " : " + type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Token token1 = (Token) o;
        return value.equals(token1.value) && type == token1.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, type);
    }
}
