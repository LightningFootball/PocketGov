package com.pocketgov.model.search;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tokenizer for structured search queries.
 *
 * <p>
 * Supports the following grammar tokens:
 * - '&'       → AND
 * - '|'       → OR
 * - '(' / ')' → LPAREN / RPAREN
 * - '#tag'    → TAG
 * - '@YYYY'   → YEAR
 * - '@YYYY-MM'→ (YEAR&MONTH) (validated month: 1–12)
 * - keyword   → KEYWORD
 * </p>
 * <p>
 * Example:
 * Input: "(ACT & #tax) | @2025-4"
 * Output tokens:
 * LPAREN "(", KEYWORD "ACT", AND "&", TAG "tax", RPAREN ")", OR "|", LPAREN "(", YEAR "2025", AND "&", MONTH "04", RPAREN ")"

 * @author Jinrui Liu
 */
public class Tokenizer {

    /**
     * The string value of the token.
     */
    private final String input;
    /**
     * Current scanning position.
     */
    int pos = 0;

    /**
     * collected tokens
     */
    private List<Token> tokens = new ArrayList<>();

    public Tokenizer(String input) {
        this.input = input;
        tokenizeAll();
    }

    /**
     * @return the list of tokens in order.
     */
    public List<Token> getTokens() {
        return tokens;
    }


    /**
     * Scans the entire input and fills.
     */
    private void tokenizeAll() {
        while (pos < input.length()) {
            // Skip whitespace
            while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
                pos++;
            }

            if (pos >= input.length()) break;

            char c = input.charAt(pos);

            // Single character
            if (c == '&') {
                tokens.add(new Token("&", Token.Type.AND));
                pos++;
            } else if (c == '|') {
                tokens.add(new Token("|", Token.Type.OR));
                pos++;
            } else if (c == '(') {
                tokens.add(new Token("(", Token.Type.LPAREN));
                pos++;
            } else if (c == ')') {
                tokens.add(new Token(")", Token.Type.RPAREN));
                pos++;
            }
            // Tags: starts with '#'
            else if (c == '#') {
                pos++;
                int start = pos;
                while (pos < input.length() && (Character.isLetterOrDigit(input.charAt(pos)) || input.charAt(pos) == '-')) {
                    pos++;
                }
                String tag = input.substring(start, pos);
                if (tag.isEmpty()) {
                    throw new Token.IllegalTokenException("Empty tag at position " + pos);
                }
                tokens.add(new Token(tag, Token.Type.TAG));
            }
            // Date: '@YYYY' or '@YYYY-MM'
            else if (c == '@') {
                pos++;
                int start = pos;
                // Read 4-digit year
                while (pos < input.length() && Character.isDigit(input.charAt(pos))) {
                    pos++;
                }
                if ((pos - start) != 4) {
                    throw new Token.IllegalTokenException("Invalid year after '@' at pos " + start);
                }
                String yearStr = input.substring(start, pos);
                int yearVal = Integer.parseInt(yearStr);
                int currentYear = LocalDate.now().getYear();
                if (yearVal > currentYear) {
                    throw new Token.IllegalTokenException("Year cannot be in the future: " + yearStr + " (current: " + currentYear + ")");
                }

                // Month: '-' + 1–2 digit month
                if (pos < input.length() && input.charAt(pos) == '-') {
                    pos++;
                    start = pos;
                    while (pos < input.length() && Character.isDigit(input.charAt(pos))) {
                        pos++;
                    }
                    if ((pos - start) < 1 || (pos - start) > 2) {
                        throw new Token.IllegalTokenException("Invalid month after '-' at pos " + start);
                    }
                    String monthStr = input.substring(start, pos);
                    int monVal = Integer.parseInt(monthStr);
                    if (monVal < 1 || monVal > 12) {
                        throw new Token.IllegalTokenException("Month out of range (1–12): " + monthStr);
                    }
                    tokens.add(new Token("(", Token.Type.LPAREN));
                    tokens.add(new Token(yearStr, Token.Type.YEAR));
                    tokens.add(new Token("&", Token.Type.AND));
                    tokens.add(new Token(monthStr, Token.Type.MONTH));
                    tokens.add(new Token(")", Token.Type.RPAREN));
                }else {
                    tokens.add(new Token(yearStr, Token.Type.YEAR));
                }

            }
            // Keywords: letter or digit or dash
            else if (Character.isLetter(c)) {

                int start = pos;
                while (pos < input.length() && (Character.isLetterOrDigit(input.charAt(pos)) || input.charAt(pos) == '-')) {
                    pos++;
                }
                String word = input.substring(start, pos);
                tokens.add(new Token(word, Token.Type.KEYWORD));
            }
            // Invalid character
            else {
                throw new Token.IllegalTokenException("Illegal character '" + c + "' at position " + pos);
            }
        }
    }


}
