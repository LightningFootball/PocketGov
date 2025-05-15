package com.pocketgov.search.model.parser;

import com.pocketgov.search.model.exp.*;
import com.pocketgov.search.util.ValidDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * A recursive descent parser for structured search expressions.
 *
 * <h2>Supported Grammar</h2>
 *
 * <pre>
 *
 * final    ::= sort exp | exp sort | exp
 * exp       ::= term | term AND term | term OR term
 * term      ::= keyword | tag | time | ( exp )
 * sort      ::= #asc+field | #desc+field
 * keyword   ::= string
 * tag       ::= #string
 * time      ::= @date | @date+field
 * field     ::= string
 * date      ::= year | year-month | year-month-day
 * year      ::= digitdigitdigitdigit
 * month     ::= 0nonzero | nonzero | 10 | 11 | 12
 * day       ::= 0nonzero | nonzero | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 | 19 | 20 | 21 | 22 | 23 | 24 | 25 | 26 | 27 | 28 | 29 | 30 | 31
 * nonzero   ::= 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9
 * digit     ::= 0 | nonzero
 * string    ::= letter string | letter
 * letter    ::= [a-zA-Z0-9_]
 *
 *
 * </pre>
 *
 * <p>
 * Sorting directives (e.g., {@code #asc+field}, {@code #desc+field}) are parsed out-of-band and stored
 * via {@link #getSortField()} and {@link #getSortDirection()} for external use.
 * </p>
 *
 * <h2>Example Input</h2>
 * <pre>{@code
 *     Noah & (#expired or @2026-1+expiryDate) #desc+expiryDate
 * }</pre>
 *
 * <h2>Produces Expression Tree</h2>
 * <ul>
 *   <li>AND</li>
 *   <ul>
 *     <li>KEYWORD "noah"</li>
 *     <li>OR</li>
 *     <ul>
 *       <li>TAG "expired"</li>
 *       <li>TIME "2026-01" with field "expiryDate"</li>
 *     </ul>
 *   </ul>
 *   <li>SORT_DESC "expiryDate"</li>
 * </ul>
 *
 * @author Jinrui Liu @u7832189
 */
public class Parser {

    private final List<Token> tokens;
    private int pos = 0;

    private String sortField;
    private String sortDirection;

    private final ValidDictionary dictionary;

    /**
     * Returns the sort field extracted from the query, if specified.
     *
     * @return the field to be used for sorting, or an empty string if none
     */
    public String getSortField() {
        return sortField;
    }

    /**
     * Returns the sorting direction (e.g., "asc" or "desc") extracted from the query.
     *
     * @return sorting direction or an empty string if none
     */
    public String getSortDirection() {
        return sortDirection;
    }

    /**
     * Exception thrown when an illegal structure is found during parsing.
     */
    public static class IllegalProductionException extends IllegalArgumentException {
        public IllegalProductionException(String errorMessage) {
            super(errorMessage);
        }
    }

    /**
     * Constructs a parser instance from a tokenizer and field dictionary.
     *
     * @param tokens     the list of {@link Token}s
     * @param dictionary the dictionary used for validating and correcting fields
     */
    public Parser(List<Token> tokens, ValidDictionary dictionary) {
        this.tokens = tokens;
        this.dictionary = dictionary;
        sortField = "";
        sortDirection = "";
    }


    /**
     * Parses a full expression based on the defined grammar:
     * <pre>
     *     exp   ::= term | term&exp | term|exp
     * </pre>
     * <p>
     * This method builds a recursive {@link Exp} tree representing the logical structure of the query.
     * It also captures sorting directives like {@code #asc+expiryDate} or {@code #desc+score}.
     *
     * @return the root expression of the query
     * @throws IllegalProductionException if an invalid token sequence is encountered
     */
    public Exp parseExp() {
        Exp leftTerm = parseTerm();
        Token currentToken = peek();
        if (currentToken != null) {
            if (currentToken.getType() == Token.Type.AND) {
                pos++;
                Exp rightExp = parseExp(); // <exp> -> <term> & <exp>
                return new AndExp(leftTerm, rightExp);
            } else if (currentToken.getType() == Token.Type.OR) {
                pos++;
                Exp right = parseExp(); // <exp> -> <term> | <exp>
                return new OrExp(leftTerm, right);
            } else if (currentToken.getType() == Token.Type.SORT_ASC || currentToken.getType() == Token.Type.SORT_DESC) {
                sortField = currentToken.getValue();
                sortDirection = currentToken.getType() == Token.Type.SORT_ASC ? "asc" : "desc";
                pos++;
            } else {
                if (Stream.of(Token.Type.KEYWORD, Token.Type.TIME, Token.Type.TAG, Token.Type.LPAREN).anyMatch(type -> currentToken.getType() == type)) {
                    // loss logical operation, default &
                    Exp rightExp = parseExp(); // <exp> -> <term> & <exp>
                    return new AndExp(leftTerm, rightExp);
                } else
                    throw new IllegalProductionException("Unexpected token after expression: " + currentToken.getValue());
            }
        }
        return leftTerm;
    }


    /**
     * Parses a single term, which may be a keyword, tag, time expression, or a parenthesized subexpression.
     * This method is recursive when handling nested expressions.
     *
     * <pre>
     *     term ::= KEYWORD | TAG | TIME | (exp)
     * </pre>
     *
     * @return a {@link ValueExp} or nested {@link Exp} node
     * @throws IllegalProductionException if the term is malformed or incomplete
     */
    private Exp parseTerm() {
        Token currentToken = peek();
        if (currentToken == null) {
            // if no query, find all
            currentToken = new Token("", Token.Type.NULL);
            return new ValueExp((currentToken));
        }

        Token.Type curType = currentToken.getType();
        if (curType == Token.Type.KEYWORD || curType == Token.Type.TAG || curType == Token.Type.TIME) {
            // Handle KEYWORD, TAG, TIME
            currentToken = peek();
            pos++;
            return new ValueExp((currentToken));
        } else if (currentToken.getType() == Token.Type.LPAREN) {
            // Handle nested parentheses
            pos++;// consume '('
            List<Token> groupTokens = new ArrayList<>();
            int pick = 1;
            while (pick > 0) {
                currentToken = peek();
                if (currentToken == null)
                    throw new IllegalProductionException("Unmatched parentheses: check '(' and ')'");
                groupTokens.add(currentToken);
                pos++;
                if (currentToken.getType() == Token.Type.LPAREN) {
                    pick++;
                } else if (currentToken.getType() == Token.Type.RPAREN) {
                    pick--;
                }
            }
            groupTokens.remove(groupTokens.size() - 1);
            Parser groupParser = new Parser(groupTokens, this.dictionary);
            return groupParser.parseExp();
        } else if (currentToken.getType() == Token.Type.SORT_ASC || currentToken.getType() == Token.Type.SORT_DESC) {
            // Handle SORT_ASC / SORT_DESC
            sortField = currentToken.getValue();
            sortDirection = currentToken.getType() == Token.Type.SORT_ASC ? "asc" : "desc";
            pos++;
            return parseTerm();
        } else {
            throw new IllegalProductionException("Expected a term but found: " + currentToken.getValue());
        }

    }

    /**
     * Returns the current unprocessed token without consuming it.
     *
     * @return the current {@link Token}, or null if end of input is reached
     */
    private Token peek() {
        return pos < tokens.size() ? tokens.get(pos) : null;
    }

}
