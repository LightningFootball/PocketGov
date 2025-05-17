package com.pocketgov.search.model.parser;


import com.pocketgov.search.util.LevenshteinDistanceUtil;
import com.pocketgov.search.util.ValidDictionary;

import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tokenizer is a lexical analyzer for structured search queries.
 *
 * <p>
 * It processes a raw user query string and converts it into a list of {@link Token} objects,
 * each representing a distinct syntactic unit such as a keyword, tag, operator, date filter, or sorting directive.
 * </p>
 *
 * <h2>Supported Syntax</h2>
 * The following token formats are recognized:
 * <ul>
 *   <li><b>Keyword</b> — any word not prefixed (e.g., {@code Noah})</li>
 *   <li><b>Tag</b> — prefixed with {@code #} (e.g., {@code #expired})</li>
 *   <li><b>Logical Operators</b> — {@code &}, {@code |}, {@code and}, {@code or}</li>
 *   <li><b>Parentheses</b> — {@code (}, {@code )} for grouping</li>
 *   <li><b>Date Filters</b> — prefixed with {@code @}, supporting optional field (e.g., {@code @2026-1+expiryDate})</li>
 *   <li><b>Sorting</b> — prefixed with {@code #asc+field} or {@code #desc+field}</li>
 * </ul>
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
 * <h2>Features</h2>
 * <ul>
 *   <li>Validates logical operator placement (e.g., prevents {@code a & | b})</li>
 *   <li>Tracks and checks parentheses balance</li>
 *   <li>Supports fuzzy correction of field names using Levenshtein distance</li>
 *   <li>Accumulates all lexical/structural errors into an internal error list</li>
 *   <li>Ignores case (input is normalized to lowercase)</li>
 * </ul>
 *
 * @author Jinrui Liu @u7832189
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
    private final List<Token> tokens;

    public Tokenizer(String input, ValidDictionary dictionary) {
        this.input = input;
        this.dictionary = dictionary;
        errors = new ArrayList<>();
        tokens = new ArrayList<>();
        tokenizeAll();
    }

    /**
     * Returns the list of parsed tokens in sequential order.
     *
     * @return list of Token objects representing the input query
     */
    public List<Token> getTokens() {
        return tokens;
    }


    private static final Set<String> STOP_WORDS = Set.of(
            "an", "a", "the"
    );

    /**
     * Returns the list of syntax or semantic errors encountered during tokenization.
     *
     * @return list of human-readable error messages
     */
    public List<String> getErrors() {
        return errors;
    }


    /**
     * Scans the entire input string and converts it into tokens.
     * Populates both the `tokens` and `errors` lists.
     * Handles logical operators, parentheses, tags, time fields, and keywords.
     * Also validates parentheses balance and logical operator placement.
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
        } else {
            errors.add("Token list is empty; cannot process logical operators.");
        }


    }

    /**
     * Processes the buffered string fragment and classifies it into a Token.
     * Handles:
     * - Logical operators (and/or)
     * - Tags (starting with #)
     * - Date/time filters (starting with @)
     * - Default keywords
     *
     * @param buffer the StringBuilder that holds the current token fragment
     */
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
                    // fuzzy match
                    String correctedField = LevenshteinDistanceUtil.findClosest(field, dictionary.getValidFields(), 2);
                    if (correctedField != null && !field.equals(correctedField)) {
                        errors.add("Field name corrected from '" + field + "' to '" + correctedField + "'");
                        field = correctedField;
                    }
                }
                tokens.add(new Token(field, isAsc ? Token.Type.SORT_ASC : Token.Type.SORT_DESC));
            } else {
                // Handle tag
                String tagString = lowerPart.substring(1);
                // fuzzy match
                String correctedField = LevenshteinDistanceUtil.findClosest(tagString, dictionary.getValidTags(), 2);
                if (correctedField != null && !tagString.equals(correctedField)) {
                    errors.add("Field name corrected from '" + tagString + "' to '" + correctedField + "'");
                    tagString = correctedField;
                }
                tokens.add(new Token(tagString, Token.Type.TAG));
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
            // fuzzy match
            String correctedField = LevenshteinDistanceUtil.findClosest(lowerPart, dictionary.getValidKeywords(), 2);
            if (correctedField != null && !lowerPart.equals(correctedField)) {
                errors.add("Field name corrected from '" + lowerPart + "' to '" + correctedField + "'");
                lowerPart = correctedField;
            }
            tokens.add(new Token(lowerPart, Token.Type.KEYWORD));
            canAddLogic = true;
        }
    }
}
