package com.pocketgov.search.model.parser;

import com.pocketgov.search.model.exp.*;

import java.util.List;
import java.util.Scanner;

/**
 * A recursive descent parser for structured search expressions.
 * <p>
 * Grammar supported:
 * <pre>
 *     exp   ::= term | term&exp | term|exp
 *     term  ::= KEYWORD | TAG | YEAR | MONTH | (exp)
 * </pre>
 * <p>
 *
 * @author Jinrui Liu
 */
public class Parser {

    private final List<Token> tokens;
    private int pos = 0;

    private String sortField;
    private String sortDirection;

    public String getSortField() {
        return sortField;
    }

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
     * Constructs the parser using a Tokenizer.
     */
    public Parser(Tokenizer tokenizer) {
        this.tokens = tokenizer.getTokens();
        sortField = "";
        sortDirection = "";
    }


    /**
     * Parses the full query expression from tokens.
     * exp   ::= term | term&exp | term|exp
     *
     * @return the root expression node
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
                if (currentToken.getType() == Token.Type.KEYWORD)
                    throw new IllegalProductionException("Unexpected token after expression: " + currentToken.getValue());
            }
        }
        return leftTerm;
    }


    /**
     * Parses a term: keyword, tag, year, month, or grouped expression.
     * term  ::= KEYWORD | TAG | YEAR | MONTH | (exp)
     */
    private Exp parseTerm() {
        Token currentToken = peek();
        if (currentToken == null) {
            // if no query, find all
            currentToken = new Token("", Token.Type.NULL);
            return new ValueExp((currentToken));
        }

        Token.Type curType = currentToken.getType();
        if (curType == Token.Type.KEYWORD || curType == Token.Type.TAG || curType == Token.Type.YEAR || curType == Token.Type.MONTH || curType == Token.Type.TIME) {
            currentToken = peek();
            pos++;
            return new ValueExp((currentToken));
        } else if (currentToken.getType() == Token.Type.LPAREN) {
            pos++;// consume '('
            Exp exp = parseExp();
            currentToken = peek();
            if (currentToken != null && currentToken.getType() == Token.Type.RPAREN) {
                pos++; // consume ')'
                return (exp);
            } else {
                throw new IllegalProductionException("Missing closing bracket");
            }
        } else if (currentToken.getType() == Token.Type.SORT_ASC || currentToken.getType() == Token.Type.SORT_DESC) {
            sortField = currentToken.getValue();
            sortDirection = currentToken.getType() == Token.Type.SORT_ASC ? "asc" : "desc";
            pos++;
            return parseTerm();
        } else {
            throw new IllegalProductionException("Expected an integer or '('");
        }

    }

    /**
     * @returns current token
     */
    private Token peek() {
        return pos < tokens.size() ? tokens.get(pos) : null;
    }


    /**
     * Test main method for manual testing
     */
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNext()) {
            String input = scanner.nextLine();
            if (input.equals("q"))
                break;
            Tokenizer tokenizer = new Tokenizer(input);
//            System.out.println(tokenizer.getTokens());
            Parser parser = new Parser(tokenizer);
            Exp expression = parser.parseExp();
            System.out.println(expression.show());
        }
    }
}
