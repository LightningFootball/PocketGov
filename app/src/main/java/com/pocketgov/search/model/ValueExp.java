package com.pocketgov.search.model;

import com.pocketgov.passport.model.PassportInfo;

import java.time.LocalDate;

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
    public boolean evaluate(PassportInfo passport) {
        String value = token.getValue().toLowerCase();

        switch (token.getType()) {
            case KEYWORD:
                return contains(passport.getFirstName(), value)
                        || contains(passport.getLastName(), value)
                        || contains(passport.getPassportNumber(), value)
                        || contains(passport.getNationality(), value);
            case TAG:
                return evaluateTag(passport, value);
            case TIME:
                return matchDate(passport.getDateOfBirth(), value)
                        || matchDate(passport.getIssueDate(), value)
                        || matchDate(passport.getExpiryDate(), value);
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

    private boolean evaluateTag(PassportInfo passport, String value) {
        if (passport.getExpiryDate() == null) return false;
        try {
            LocalDate expiry = LocalDate.parse(passport.getExpiryDate());
            LocalDate today = LocalDate.now();
            switch (value) {
                case "expired": {
                    if (expiry.isBefore(today))
                        return true;
                }
                case "unexpired": {
                    if (!expiry.isBefore(today))
                        return true;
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
