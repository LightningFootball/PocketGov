package com.pocketgov.search.model.exp;

import com.pocketgov.search.model.accessor.SearchFieldAccessor;
import com.pocketgov.search.model.parser.Token;
import com.pocketgov.search.util.LevenshteinDistanceUtil;

import java.time.LocalDate;
import java.util.function.Function;

public class ValueExp extends Exp {
    private final Token token;

    public ValueExp(Token token) {
        this.token = token;
    }

    public Token getToken() {
        return token;
    }

    @Override
    public String show() {
        return token.getValue();
    }

    @Override
    public <T> boolean evaluate(T obj, SearchFieldAccessor<T> accessor) {
        String value = token.getValue().toLowerCase();

        switch (token.getType()) {
            case KEYWORD: {
                boolean foundExact = accessor.getSearchableFields(obj).stream()
                        .anyMatch(field -> field.toLowerCase().contains(value));
                if (foundExact) return true;
                String closest = LevenshteinDistanceUtil.findClosest(value, accessor.getValidKeywords(), 2);
                if (closest == null)
                    return false;
                return accessor.getSearchableFields(obj).stream()
                        .anyMatch(field -> field.toLowerCase().contains(closest));
            }
            case TAG: {
                Function<T, String> getter = accessor.getFieldGetter("expiryDate");
                if (getter == null) return false;
                String expiryDate = getter.apply(obj);
                String closest = LevenshteinDistanceUtil.findClosest(value, accessor.getValidTags(), 3);
                return evaluateTag(expiryDate, closest);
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
