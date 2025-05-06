package com.pocketgov.search.model.parser;


import com.pocketgov.search.util.LevenshteinDistanceUtil;
import com.pocketgov.search.util.ValidDictionary;

import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tokenizer for structured search queries.
 *
 * <p>
 * Supports the following grammar tokens:
 * - '&'       → AND
 * - '|'       → OR
 * - '(' / ')' → LPAREN / RPAREN
 * - '#tag'    → TAG
 * - '@year[-month[-day]]'   → DATE
 * - keyword   → KEYWORD
 * </p>
 * <p>
 * Example:
 * Input: "(ACT & #tax) | @2025-4"
 * Output tokens:
 * LPAREN "(", KEYWORD "ACT", AND "&", TAG "tax", RPAREN ")", OR "|", LPAREN "(", YEAR "2025", AND "&", MONTH "04", RPAREN ")"
 *
 * @author Jinrui Liu
 */
public class Tokenizer {

    /**
     * The string value of the token.
     */
    private final String input;
    private final ValidDictionary dictionary;
    private final List<String> errors;

    private boolean canAddLogic;


    /**
     * collected tokens
     */
    private final List<Token> tokens = new ArrayList<>();

    public Tokenizer(String input, ValidDictionary dictionary) {
        this.input = input;
        this.dictionary = dictionary;
        errors = new ArrayList<>();
        tokenizeAll();
    }

    /**
     * @return the list of tokens in order.
     */
    public List<Token> getTokens() {
        return tokens;
    }


    private static final Set<String> STOP_WORDS = Set.of(
            "an", "a", "the"
    );

    public List<String> getErrors() {
        return errors;
    }

    /**
     * Scans the entire input and fills.
     */
    private void tokenizeAll() {

        StringBuilder buffer = new StringBuilder();
        // Only allow to add a logical operator(and/or) if the previous token is a ")", keyword, tag or time
        canAddLogic = false;
        // Tracks open parentheses count for matching check
        int balance = 0;
        // Scan input one character at a time
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            // Flush the buffer when encountering whitespace
            if (Character.isWhitespace(c)) {
                flushBuffer(buffer);
            }
            // Special symbols act as standalone tokens
            else if (c == '(' || c == ')' || c == '&' || c == '|') {
                flushBuffer(buffer);  // Process any buffered keyword/tag/etc.
                if (c == '(') {
                    tokens.add(new Token("(", Token.Type.LPAREN));
                    balance++;
                } else if (c == ')') {
                    if (balance > 0) {
                        if (canAddLogic) {
                            tokens.add(new Token(")", Token.Type.RPAREN));
                            balance--;
                        } else {
                            errors.add("Invalid expression: ')' cannot follow an operator");// e.g., (a&b&)c
                        }
                    } else {
                        errors.add("Unmatched parenthesis: too many ')'");
                    }
                } else if (c == '&' || c == '|') {
                    if (canAddLogic) {
                        tokens.add(new Token(String.valueOf(c), c == '&' ? Token.Type.AND : Token.Type.OR));
                        canAddLogic = false;
                    } else {
                        errors.add("Operator '" + c + "' cannot appear before '(' or without left-hand operand");
                    }
                }
            } else {
                buffer.append(c);
            }
        }
        flushBuffer(buffer);

        // Final check: parentheses must be balanced
        if (balance != 0) {
            errors.add("Unmatched parentheses: check '(' and ')'");
            // Remove all parentheses tokens if mismatch is found
            tokens.removeIf(t -> t.getType() == Token.Type.LPAREN || t.getType() == Token.Type.RPAREN);
        }

        if (!tokens.isEmpty()) {
            Token last = tokens.get(tokens.size() - 1);
            if (last.getType() == Token.Type.AND || last.getType() == Token.Type.OR) {
                tokens.remove(tokens.size() - 1);
            }
        }else{
            errors.add("Token list is empty; cannot process logical operators.");
        }


    }


    private void flushBuffer(StringBuilder buffer) {
        if (buffer.length() == 0) return;
        String part = buffer.toString();
        // Clear buffer after extraction
        buffer.setLength(0);
        String lowerPart = part.toLowerCase();

//        // Skip stop words like "a", "an", "the"
//        if (STOP_WORDS.contains(lowerPart) && !tokens.isEmpty())
//            return;


        // Handle logical words ("and", "or") as operators
        if (lowerPart.equals("and") || lowerPart.equals("or")) {
            if (canAddLogic) {
                tokens.add(new Token(lowerPart.equals("and") ? "&" : "|",
                        lowerPart.equals("and") ? Token.Type.AND : Token.Type.OR));
                canAddLogic = false;

            } else {
                errors.add("Operator '" + lowerPart + "' cannot appear before '(' or without left-hand operand");
            }
        } else if (lowerPart.startsWith("#")) {
            if (lowerPart.startsWith("#asc") || lowerPart.startsWith("#desc")) {
                // Handle sorting: #asc, #asc+field, #desc+field
                boolean isAsc = lowerPart.startsWith("#asc");
                int prefixLength = isAsc ? 4 : 5;
                String field = "";
                // New syntax: +field for sorting fields
                if (lowerPart.length() > prefixLength) {
                    if (lowerPart.charAt(prefixLength) == '+') {
                        prefixLength++;
                    } else {
                        errors.add("Need + after tag.");
                    }
                    field = lowerPart.substring(prefixLength);
                    String correctedField = LevenshteinDistanceUtil.findClosest(field, dictionary.getValidFields(), 2);
                    if (correctedField != null && !field.equals(correctedField)) {
                        errors.add("Field name corrected from '" + field + "' to '" + correctedField + "'");
                        field = correctedField;
                    }
                }
                tokens.add(new Token(field, isAsc ? Token.Type.SORT_ASC : Token.Type.SORT_DESC));
            } else {
                // Handle tag
                tokens.add(new Token(lowerPart.substring(1), Token.Type.TAG));
                canAddLogic = true;
            }
        } else if (lowerPart.startsWith("@")) {
            // Handle time: @year[-month[-day]]+field
            String fullDatePart = lowerPart.substring(1);
            String field = null;
            if (fullDatePart.contains("+")) {
                String[] split = fullDatePart.split("\\+");
                if (split.length != 2) {
                    errors.add("Invalid date format: " + part);
                }
                fullDatePart = split[0];
                field = split[1];

                String correctedField = LevenshteinDistanceUtil.findClosest(field, dictionary.getValidFields(), 2);
                if (correctedField != null) {
                    field = correctedField;
                }
            }

            String[] dateParts = fullDatePart.split("-");
            if (dateParts.length > 3) {
                errors.add("Invalid date format: @" + fullDatePart);
            }

            try {
                if (!dateParts[0].matches("\\d{4}")) {
                    errors.add("Invalid year format: '" + dateParts[0] + "'. Year must be 4-digit.");
                    return;
                }
                // Construct full token string
                StringBuilder full = new StringBuilder(dateParts[0]);
                // If month is provided
                if (dateParts.length >= 2) {
                    int month = Integer.parseInt(dateParts[1]);
                    if (month < 1 || month > 12) {
                        errors.add("Month out of range");
                    } else {
                        full.append("-").append(String.format("%02d", month));
                        // If day is provided
                        if (dateParts.length == 3) {
                            int day = Integer.parseInt(dateParts[2]);
                            if (day < 1 || day > 31) {
                                errors.add("Day out of range");
                            } else {
                                full.append("-").append(String.format("%02d", day));
                            }
                        }
                    }
                }
                // Add the validated full date as a TIME token
                tokens.add(new Token(full.toString(), Token.Type.TIME, field));
                canAddLogic = true;
            } catch (NumberFormatException | DateTimeException e) {
                errors.add("Invalid date input: " + e.getMessage());
            }
        } else {
            // Default: treat as keyword
            tokens.add(new Token(lowerPart, Token.Type.KEYWORD));
            canAddLogic = true;
        }
    }
}
