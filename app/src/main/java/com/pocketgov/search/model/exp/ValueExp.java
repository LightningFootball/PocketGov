package com.pocketgov.search.model.exp;

import com.pocketgov.search.model.accessor.SearchFieldAccessor;
import com.pocketgov.search.model.parser.Token;
import com.pocketgov.search.util.LevenshteinDistanceUtil;

import java.time.LocalDate;
import java.util.function.Function;

/**
 * A leaf node in the expression tree representing a single value-based token
 * such as a keyword, tag, or time filter.
 *
 * <p>
 * {@code ValueExp} evaluates to true or false for a given object based on its {@link Token} type
 * and corresponding field values accessed via a {@link SearchFieldAccessor}.
 * </p>
 *
 * <p>Supported evaluation logic:</p>
 * <ul>
 *   <li><b>KEYWORD</b>: performs fuzzy keyword match across all searchable fields</li>
 *   <li><b>TAG</b>: currently supports "expired" or "unexpired" check on expiryDate</li>
 *   <li><b>TIME</b>: checks whether a date field starts with the given prefix (e.g., "2026-01")</li>
 *   <li><b>NULL</b>: always returns true (used for empty or default query)</li>
 * </ul>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 *     ValueExp e = new ValueExp(new Token("expired", Token.Type.TAG));
 *     e.evaluate(someObj, accessor); // true if expiryDate is before today
 * }</pre>
 *
 * @author Jinrui Liu @u7832189
 */
public class ValueExp extends Exp {
    private final Token token;
    /**
     * Constructs a ValueExp with a specific token.
     *
     * @param token the token representing the search condition
     */
    public ValueExp(Token token) {
        this.token = token;
    }

    public Token getToken() {
        return token;
    }
    /**
     * Returns a displayable string representation of this expression.
     *
     * @return the token's raw value
     */
    @Override
    public String show() {
        return token.getValue();
    }

    /**
     * Evaluates this value expression against the given object.
     * Delegates logic based on token type:
     * <ul>
     *   <li><b>KEYWORD</b>: performs fuzzy match in all searchable fields</li>
     *   <li><b>TAG</b>: checks "expired" or "unexpired" based on expiry date</li>
     *   <li><b>TIME</b>: checks if a date field starts with the specified prefix</li>
     *   <li><b>NULL</b>: always returns true</li>
     * </ul>
     *
     * @param obj      the object to be evaluated
     * @param accessor the accessor used to retrieve fields from the object
     * @param <T>      the type of the input object
     * @return true if the expression matches, false otherwise
     */
    @Override
    public <T> boolean evaluate(T obj, SearchFieldAccessor<T> accessor) {
        String value = token.getValue().toLowerCase();

        switch (token.getType()) {
            case KEYWORD: {
                return accessor.getSearchableFields(obj).stream()
                        .anyMatch(field -> field.toLowerCase().contains(value));
//                if (foundExact) return true;
//                String closest = LevenshteinDistanceUtil.findClosest(value, accessor.getValidKeywords(), 2);
//                if (closest == null)
//                    return false;
//                return accessor.getSearchableFields(obj).stream()
//                        .anyMatch(field -> field.toLowerCase().contains(closest));
            }
            case TAG: {
                Function<T, String> getter = accessor.getFieldGetter("expiryDate");
                if (getter == null) return false;
                String expiryDate = getter.apply(obj);
//                String closest = LevenshteinDistanceUtil.findClosest(value, accessor.getValidTags(), 3);
                return evaluateTag(expiryDate, value);
            }
            case TIME: {
                String field = token.getField();
                if (field == null) {
                    return accessor.getDateFields(obj).stream()
                            .anyMatch(fieldVal -> matchDate(fieldVal, value));
                } else {
                    Function<T, String> getter = accessor.getFieldGetter(field);
                    if (getter == null) return false;
                    return matchDate(getter.apply(obj), value);
                }

            }
            case NULL: {
                return true;
            }
            default:
                return false;
        }
    }

    private boolean contains(String field, String keyword) {
        return field != null && field.toLowerCase().contains(keyword);
    }

    private boolean matchDate(String dateStr, String value) {
        return dateStr != null && dateStr.startsWith(value);
    }

    private boolean evaluateTag(String expiryDate, String value) {
        if (expiryDate == null) return false;
        try {
            LocalDate expiry = LocalDate.parse(expiryDate);
            LocalDate today = LocalDate.now();
            switch (value) {
                case "expired": {
                    return expiry.isBefore(today);
                }
                case "unexpired": {
                    return !expiry.isBefore(today);
                }
                default: {
                    return false;
                }
            }
        } catch (Exception e) {
            return false;
        }
    }
}
