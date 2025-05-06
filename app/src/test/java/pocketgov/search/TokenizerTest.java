package pocketgov.search;

import com.pocketgov.search.model.parser.*;
import com.pocketgov.search.util.ValidDictionary;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Set;

/**
 * Unit tests for {@link Tokenizer}.
 */
public class TokenizerTest {
    private final ValidDictionary dict = new ValidDictionary(
            Set.of("firstName", "lastName", "expiryDate"),
            Set.of("expired", "unexpired"),
            Set.of("noah", "smith", "china", "passport")
    );

    @Test
    public void testSimpleKeyword() {
        Tokenizer tokenizer = new Tokenizer("Noah", dict);
        List<Token> tokens = tokenizer.getTokens();
        assertEquals(1, tokens.size());
        assertEquals(Token.Type.KEYWORD, tokens.get(0).getType());
        assertEquals("noah", tokens.get(0).getValue());
    }

    @Test
    public void testTag() {
        Tokenizer tokenizer = new Tokenizer("#expired", dict);
        List<Token> tokens = tokenizer.getTokens();
        assertEquals(1, tokens.size());
        assertEquals(Token.Type.TAG, tokens.get(0).getType());
        assertEquals("expired", tokens.get(0).getValue());
    }

    @Test
    public void testAndOrOperators() {
        Tokenizer tokenizer = new Tokenizer("noah and #expired or china", dict);
        List<Token> tokens = tokenizer.getTokens();
        assertEquals(5, tokens.size());
        assertEquals(Token.Type.KEYWORD, tokens.get(0).getType());
        assertEquals(Token.Type.AND, tokens.get(1).getType());
        assertEquals(Token.Type.TAG, tokens.get(2).getType());
        assertEquals(Token.Type.OR, tokens.get(3).getType());
        assertEquals(Token.Type.KEYWORD, tokens.get(4).getType());
    }

    @Test
    public  void testParenthesesAndPrecedence() {
        Tokenizer tokenizer = new Tokenizer("(noah & #expired) | china", dict);
        List<Token> tokens = tokenizer.getTokens();
        assertEquals(7, tokens.size());
        assertEquals(Token.Type.LPAREN, tokens.get(0).getType());
        assertEquals(Token.Type.KEYWORD, tokens.get(1).getType());
        assertEquals(Token.Type.AND, tokens.get(2).getType());
        assertEquals(Token.Type.TAG, tokens.get(3).getType());
        assertEquals(Token.Type.RPAREN, tokens.get(4).getType());
        assertEquals(Token.Type.OR, tokens.get(5).getType());
        assertEquals(Token.Type.KEYWORD, tokens.get(6).getType());
    }

    @Test
    public void testDateWithField() {
        Tokenizer tokenizer = new Tokenizer("@2025-03+expiryDate", dict);
        List<Token> tokens = tokenizer.getTokens();
        assertEquals(1, tokens.size());
        Token token = tokens.get(0);
        assertEquals(Token.Type.TIME, token.getType());
        assertEquals("2025-03", token.getValue());
        assertEquals("expiryDate", token.getField());
    }

    @Test
    public void testSortDescending() {
        Tokenizer tokenizer = new Tokenizer("#desc+firstName", dict);
        List<Token> tokens = tokenizer.getTokens();
        assertEquals(1, tokens.size());
        Token token = tokens.get(0);
        assertEquals(Token.Type.SORT_DESC, token.getType());
        assertEquals("firstName", token.getValue());
    }

    @Test
    public void testUnmatchedParenthesesError() {
        Tokenizer tokenizer = new Tokenizer("(noah & china", dict);
        assertTrue(tokenizer.getErrors().stream().anyMatch(e -> e.contains("Unmatched parentheses")));
    }

    @Test
    public void testInvalidOperatorPlacement() {
        Tokenizer tokenizer = new Tokenizer("noah & & china", dict);
        assertTrue(tokenizer.getErrors().stream().anyMatch(e -> e.contains("Operator")));
    }

    @Test
    public void testEmptyInput() {
        Tokenizer tokenizer = new Tokenizer("", dict);
        assertTrue(tokenizer.getTokens().isEmpty());
        assertTrue(tokenizer.getErrors().stream().anyMatch(e -> e.contains("Token list is empty")));
    }
}
