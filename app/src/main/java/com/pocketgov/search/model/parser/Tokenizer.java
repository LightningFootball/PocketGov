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


        String[] parts = input.trim().split("\\s+");

        // Only allow to add a logical operator(and/or) if the previous token is a keyword, tag or time
        boolean canAddLogic = false;
        // Tracks open parentheses count for matching check
        int balance = 0;
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (part.isEmpty()) continue;
            String lowerPart = part.toLowerCase();
            // Skip stop words unless it's the last word
            if (STOP_WORDS.contains(lowerPart) && i != (parts.length - 1)) continue;


            // Handle logic explicitly
            if (lowerPart.equals("&") || lowerPart.equals("and")) {
                if (canAddLogic) {
                    tokens.add(new Token("&", Token.Type.AND));
                    canAddLogic = false;
                }
            } else if (lowerPart.equals("|") || lowerPart.equals("or")) {
                if (canAddLogic) {
                    tokens.add(new Token("|", Token.Type.OR));
                    canAddLogic = false;
                }
            }
            // Handle #
            else if (lowerPart.startsWith("#")) {
                if (lowerPart.startsWith("#asc") || lowerPart.startsWith("#desc")) {
                    // Handle Sorting: @asc(field) / @desc(field) / @asc / @asc()
                    boolean isAsc = lowerPart.startsWith("#asc");
                    int prefixLength = isAsc ? 5 : 6;
                    if (lowerPart.endsWith(")")) {
                        String field = lowerPart.substring(prefixLength, lowerPart.length() - 1);
                        String correctedField = LevenshteinDistanceUtil.findClosest(field, dictionary.getValidFields(), 2);
                        tokens.add(new Token(correctedField != null ? correctedField : field,
                                isAsc ? Token.Type.SORT_ASC : Token.Type.SORT_DESC));
                    } else {
                        tokens.add(new Token("", isAsc ? Token.Type.SORT_ASC : Token.Type.SORT_DESC));
                    }
                } else {
                    // Handle tag
                    tokens.add(new Token(lowerPart.substring(1), Token.Type.TAG));
                    canAddLogic = true;
                }
            }
            // Handle date token e.g. @2024-2 or @2024-05-30(field)
            else if (lowerPart.startsWith("@")) {
                String fullDatePart = lowerPart.substring(1);
                String field = null;
                if (fullDatePart.contains("(") && fullDatePart.endsWith(")")) {
                    int index = fullDatePart.indexOf("(");
                    field = fullDatePart.substring(index + 1, fullDatePart.length() - 1).trim();
                    String correctedField = LevenshteinDistanceUtil.findClosest(field, dictionary.getValidFields(), 2);
                    if (correctedField != null) {
                        field = correctedField;
                    }
                    fullDatePart = fullDatePart.substring(0, index).trim();
                }

                String[] dateParts = fullDatePart.split("-");

                if (dateParts.length == 0 || dateParts.length > 3) {
                    errors.add("Invalid date format: " + lowerPart);
                    continue;
                }

                try {
                    // Construct full token string
                    StringBuilder full = new StringBuilder(dateParts[0]);
                    // If month is provided
                    if (dateParts.length >= 2) {
                        int month = Integer.parseInt(dateParts[1]);
                        if (!(month < 1 || month > 12)) {
                            full.append("-").append(String.format("%02d", month));
                        }
                        // If day is provided
                        if (dateParts.length == 3) {
                            int day = Integer.parseInt(dateParts[2]);
                            if (!(day < 1 || day > 31)) {
                                full.append("-").append(String.format("%02d", day));
                            }
                        }
                    }
                    // Add the validated full date as a TIME token
                    tokens.add(new Token(full.toString(), Token.Type.TIME, field));
                    canAddLogic = true;
                } catch (NumberFormatException | DateTimeException e) {
                    errors.add("Invalid date input: " + e.getMessage());
                }
            }
            // Handle parenthesis
            else if (lowerPart.equals("(")) {
                tokens.add(new Token("(", Token.Type.LPAREN));
                balance++; // Increment for open parenthesis
            } else if (lowerPart.equals(")")) {
                if (balance > 0) {
                    tokens.add(new Token(")", Token.Type.RPAREN));
                    balance--; // Decrement for close parenthesis
                } else {
                    errors.add("Unmatched parenthesis: too many ')'");
                }
            }
            // Default: keyword
            else {
                tokens.add(new Token(lowerPart, Token.Type.KEYWORD));
                canAddLogic = true;
            }
        }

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
        }


    }
}
