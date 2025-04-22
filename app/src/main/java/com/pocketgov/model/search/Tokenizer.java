package com.pocketgov.model.search;


import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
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
//    /**
//     * Current scanning position.
//     */
//    int pos = 0;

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


    private static final Set<String> STOP_WORDS = Set.of(
            "an", "a", "the"
    );


    /**
     * Scans the entire input and fills.
     */
    private void tokenizeAll() {


        String[] parts = input.trim().split("\\s+");


        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (part.isEmpty()) continue;
            String lower = part.toLowerCase();
            // Skip stop words if not the end word
            if (STOP_WORDS.contains(lower) && i != (parts.length - 1)) continue;


            // Only allow to add a logical operator(and/or) if the previous token is a keyword
            boolean canAddLogic = false;
            if (!tokens.isEmpty()) {
                Token last = tokens.get(tokens.size() - 1);
                if (last.getType() == Token.Type.KEYWORD) {
                    canAddLogic = true;
                }
            }

            // Handle logic explicitly
            if (lower.equals("&") || lower.equals("and")) {
                if (canAddLogic) tokens.add(new Token("&", Token.Type.AND));
                else continue;
            } else if (lower.equals("|") || lower.equals("or")) {
                if (canAddLogic) tokens.add(new Token("|", Token.Type.OR));
                else continue;
            }
            // Handle tag
            else if (lower.startsWith("#")) {
                tokens.add(new Token(lower.substring(1), Token.Type.TAG));
            }
            // Split date string after '@' into components (year[-month[-day]])
            else if (lower.startsWith("@")) {
                String[] dateParts = lower.substring(1).split("-");

                if (dateParts.length == 0 || dateParts.length > 3) {
                    System.out.println("Invalid date format: " + lower);
                    continue;
                }

                try {// Parse and validate year
                    int year = Integer.parseInt(dateParts[0]);
                    int currentYear = LocalDate.now().getYear();
                    if (year > currentYear) {
                        System.out.println("Year cannot be in the future: " + year);
                        continue;// skip invalid future year
                    }
                    // Construct full token string
                    StringBuilder full = new StringBuilder(dateParts[0]);
                    // If month is provided
                    if (dateParts.length >= 2) {
                        int month = Integer.parseInt(dateParts[1]);
                        if (month < 1 || month > 12) {
                            System.out.println("Month out of bounds: " + month);
                            continue;// skip invalid month
                        }
                        // Check if the YearMonth is in the future
                        YearMonth inputYM = YearMonth.of(year, month);
                        if (inputYM.isAfter(YearMonth.now())) {
                            System.out.println("Date is in the future: " + inputYM);
                            continue;
                        }
                        full.append("-").append(String.format("%02d", month));
                        // If day is provided
                        if (dateParts.length == 3) {
                            int day = Integer.parseInt(dateParts[2]);
                            if (day < 1 || day > 31) {
                                System.out.println("Day out of bounds: " + day);
                                continue;
                            }
                            // Check full date validity
                            LocalDate inputDate = LocalDate.of(year, month, day);
                            if (inputDate.isAfter(LocalDate.now())) {
                                System.out.println("Full date is in the future: " + inputDate);
                                continue;
                            }
                            full.append("-").append(String.format("%02d", day));
                        }
                    }
                    // Add the validated full date as a TIME token
                    tokens.add(new Token(full.toString(), Token.Type.TIME));
                } catch (NumberFormatException | DateTimeException e) {
                    System.out.println("Invalid date input: " + e.getMessage());
                }
            }
            // Default: keyword
            else {
                tokens.add(new Token(lower, Token.Type.KEYWORD));
            }
        }

        if (!tokens.isEmpty()) {
            Token last = tokens.get(tokens.size() - 1);
            if (last.getType() == Token.Type.AND || last.getType() == Token.Type.OR) {
                tokens.remove(tokens.size() - 1);
            }
        }


    }
}
