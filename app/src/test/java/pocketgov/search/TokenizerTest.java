package pocketgov.search;

import org.junit.Test;
import static org.junit.Assert.*;

import com.pocketgov.search.model.parser.Token;
import com.pocketgov.search.model.parser.Tokenizer;


import java.util.List;


public class TokenizerTest {

    @Test
    public void testSimpleQuery() {
        String query = "alice & #expired";
        Tokenizer tokenizer = new Tokenizer(query);
        List<Token> tokens = tokenizer.getTokens();

        assertEquals(3, tokens.size());
        assertEquals("alice", tokens.get(0).getValue());
        assertEquals(Token.Type.KEYWORD, tokens.get(0).getType());

        assertEquals("&", tokens.get(1).getValue());
        assertEquals(Token.Type.AND, tokens.get(1).getType());

        assertEquals("expired", tokens.get(2).getValue());
        assertEquals(Token.Type.TAG, tokens.get(2).getType());
    }

    @Test
    public void testDateParsing() {
        String query = "@2024-01-15";
        Tokenizer tokenizer = new Tokenizer(query);
        List<Token> tokens = tokenizer.getTokens();

        assertEquals(1, tokens.size());
        assertEquals("2024-01-15", tokens.get(0).getValue());
        assertEquals(Token.Type.TIME, tokens.get(0).getType());
    }

    @Test
    public void testComplexExpression() {
        String query = "( alice | bob ) & #unexpired";
        Tokenizer tokenizer = new Tokenizer(query);
        List<Token> tokens = tokenizer.getTokens();
        tokens.forEach(p ->
                System.out.println(p)
        );

        assertEquals(7, tokens.size());
        assertEquals("(", tokens.get(0).getValue());
        assertEquals(Token.Type.LPAREN, tokens.get(0).getType());

        assertEquals("alice", tokens.get(1).getValue());
        assertEquals(Token.Type.KEYWORD, tokens.get(1).getType());

        assertEquals("|", tokens.get(2).getValue());
        assertEquals(Token.Type.OR, tokens.get(2).getType());

        assertEquals("bob", tokens.get(3).getValue());
        assertEquals(Token.Type.KEYWORD, tokens.get(3).getType());

        assertEquals(")", tokens.get(4).getValue());
        assertEquals(Token.Type.RPAREN, tokens.get(4).getType());

        assertEquals("&", tokens.get(5).getValue());
        assertEquals(Token.Type.AND, tokens.get(5).getType());

        assertEquals("unexpired", tokens.get(6).getValue());
        assertEquals(Token.Type.TAG, tokens.get(6).getType());
    }
}