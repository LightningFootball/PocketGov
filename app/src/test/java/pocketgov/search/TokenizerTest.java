package pocketgov.search;

import com.pocketgov.search.model.parser.*;
import com.pocketgov.search.util.ValidDictionary;

import org.junit.Test;

import static org.junit.Assert.*;

import java.util.List;
import java.util.Set;

/**
 * Unit tests for {@link Tokenizer}.
 *
 * @author Jinrui Liu @u7832189
 */
public class TokenizerTest {
    private final ValidDictionary dict = new ValidDictionary(
            Set.of("firstName", "lastName", "expiryDate"),
            Set.of("expired", "unexpired"),
            Set.of("noah", "smith", "china", "alice", "passport")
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
    public void testLogicalWordsAndOr() {
        Tokenizer tok = new Tokenizer("noah and china or smith", dict);
        List<Token> tokens = tok.getTokens();
        assertEquals(5, tokens.size());
        assertEquals(Token.Type.KEYWORD, tokens.get(0).getType());
        assertEquals(Token.Type.AND, tokens.get(1).getType());
        assertEquals(Token.Type.KEYWORD, tokens.get(2).getType());
        assertEquals(Token.Type.OR, tokens.get(3).getType());
        assertEquals(Token.Type.KEYWORD, tokens.get(4).getType());
        assertTrue(tok.getErrors().isEmpty());
    }


    @Test
    public void testSortAscNoField() {
        Tokenizer tok = new Tokenizer("#asc", dict);
        List<Token> tokens = tok.getTokens();
        assertEquals(1, tokens.size());
        assertEquals(Token.Type.SORT_ASC, tokens.get(0).getType());
        assertEquals("", tokens.get(0).getValue());
        assertTrue(tok.getErrors().isEmpty());
    }

    @Test
    public void testSortDescEmptyField() {
        Tokenizer tok = new Tokenizer("#desc+", dict);
        List<Token> tokens = tok.getTokens();
        assertEquals(1, tokens.size());
        assertEquals(Token.Type.SORT_DESC, tokens.get(0).getType());
        assertEquals("", tokens.get(0).getValue());
        assertTrue(tok.getErrors().isEmpty());
    }


    @Test
    public void testSortAscMissingPlus() {
        Tokenizer tok = new Tokenizer("#ascfirstName", dict);
        List<Token> tokens = tok.getTokens();
        assertEquals(1, tokens.size());
        assertEquals(Token.Type.SORT_ASC, tokens.get(0).getType());
        assertEquals("firstName", tokens.get(0).getValue());
        assertTrue(tok.getErrors().stream()
                .anyMatch(e -> e.contains("Need + after tag")));
    }

    @Test
    public void testParenthesesAndPrecedence() {
        Tokenizer tokenizer = new Tokenizer("(noah&#expired)|china", dict);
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
    public void testSortFuzzyCorrection() {
        Tokenizer tok = new Tokenizer("#desc+fristName", dict);
        List<Token> tokens = tok.getTokens();
        assertEquals(1, tokens.size());
        assertEquals(Token.Type.SORT_DESC, tokens.get(0).getType());
        assertEquals("firstName", tokens.get(0).getValue());
        assertTrue(tok.getErrors().stream()
                .anyMatch(e -> e.contains("Field name corrected from 'fristname' to 'firstName'")));
    }

    @Test
    public void testTimeNoField() {
        Tokenizer tok = new Tokenizer("@2022-11", dict);
        List<Token> tokens = tok.getTokens();
        assertEquals(1, tokens.size());
        assertEquals(Token.Type.TIME, tokens.get(0).getType());
        assertEquals("2022-11", tokens.get(0).getValue());
        assertNull(tokens.get(0).getField());
        assertTrue(tok.getErrors().isEmpty());
    }

    @Test
    public void testInvalidDateTooManyParts() {
        Tokenizer tok = new Tokenizer("@2022-01-01-02+expiryDate", dict);
        assertFalse(tok.getErrors().isEmpty());
        assertTrue(tok.getErrors().stream()
                .anyMatch(e -> e.contains("Invalid date format")));
    }

    @Test
    public void testInvalidYearFormat() {
        Tokenizer tok = new Tokenizer("@22-11+expiryDate", dict);
        assertTrue(tok.getErrors().stream()
                .anyMatch(e -> e.contains("Invalid year format")));
    }

    @Test
    public void testMonthOutOfRange() {
        Tokenizer tok = new Tokenizer("@2022-13+expiryDate", dict);
        assertTrue(tok.getErrors().stream()
                .anyMatch(e -> e.contains("Month out of range")));
    }

    @Test
    public void testDayOutOfRange() {
        Tokenizer tok = new Tokenizer("@2022-12-32+expiryDate", dict);
        List<Token> tokens = tok.getTokens();
        assertEquals("2022-12", tokens.get(0).getValue());
        assertTrue(tok.getErrors().stream()
                .anyMatch(e -> e.contains("Day out of range")));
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
