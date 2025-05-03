package com.pocketgov.search.model.parser;

import java.util.Objects;

/**
 * Represents a single token in a structured search query.
 *
 * <p>
 * Breaks down user input such as "ACT & #tax | ( @2025-4 )" into
 * atomic parts (tokens) that the parser can understand.
 * Each Token has:
 * - a Type to indicate its role (KEYWORD, TAG, YEAR, MONTH, AND, OR, LPAREN, RPAREN)
 * - a String value carrying the exact text (e.g. "ACT", "tax", "2025", "4")
 * </p>
 *
 * @author Jinrui Liu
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
     * Token type definitions.
     */
    public enum Type {
        KEYWORD,   // plain word, e.g. "ACT"
        TAG,       // tag starting with '#', e.g. "#tax"
        YEAR,      // numeric year from '@', e.g. "2025"
        MONTH,     // numeric month after '-', e.g. "4"
        AND,       // logical conjunction '&'
        OR,        // logical disjunction '|'
        TIME,       // numeric time from '@', e.g. "2024-5", "2024-05"
        LPAREN,    // left parenthesis '('
        RPAREN,     // right parenthesis ')'
        SORT_ASC,   // sorting type
        SORT_DESC,   // sorting type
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
     * Constructs a new Token with a given value and type.
     *
     * @param value the string value of the token
     * @param type  the type of the token
     */
    public Token(String value, Type type) {
        this(value, type, null);
    }

    public Token(String value, Type type, String field) {
        this.value = value;
        this.type = type;
        this.field = field;
    }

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
