package pocketgov.model.search;

import java.util.Objects;

/**
 * Represents a single token in a structured search query.
 * <p>
 * A token is a meaningful part of the user's input, such as a keyword,
 * a tag (e.g. #urgent), a year (e.g. @2024), a month (-1 or -2), or logical operators like "and" or "or".
 * </p>
 *
 * <p>
 * Each token has a type and a string value. This class is used by the tokenizer
 * and parser in the search module.
 * </p>
 *
 * Example: Input <code>"ACT and #tax and @2025-4"</code>
 * will be tokenized into:
 * <ul>
 *     <li>KEYWORD: "ACT"</li>
 *     <li>AND: "and"</li>
 *     <li>TAG: "tax"</li>
 *     <li>AND: "and"</li>
 *     <li>YEAR: "2025"</li>
 *     <li>MONTH: "4"</li>
 * </ul>
 *
 * @author Jinrui Liu
 */
public class Token {

    /**
     * The original string content of the token.
     */
    private final String token;


    /**
     * The type/category of the token (e.g. KEYWORD, TAG, YEAR, etc.).
     */
    private final Type type;

    /**
     * Token type definitions.
     */
    public enum Type {KEYWORD, TAG, YEAR, MONTH, AND, OR}


    /**
     * Exception thrown when an illegal or unrecognized token is encountered.
     */
    public static class IllegalTokenException extends IllegalArgumentException {
        public IllegalTokenException(String errorMessage) {
            super(errorMessage);
        }
    }

    /**
     * Constructs a new Token with a given value and type.
     *
     * @param token the string value of the token
     * @param type  the type of the token
     */
    public Token(String token, Type type) {
        this.token = token;
        this.type = type;
    }

    /**
     * @return the token string value
     */
    public String getToken() {
        return token;
    }

    /**
     * @return the token type
     */
    public Type getType() {
        return type;
    }

    /**
     * Returns a human-readable representation of the token.
     *
     */
    @Override
    public String toString() {
        return token + " : " + type;
    }

    /**
     * Two tokens are equal if both their value and type are the same.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Token token1 = (Token) o;
        return token.equals(token1.token) && type == token1.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(token, type);
    }
}
