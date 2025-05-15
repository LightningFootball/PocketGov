package pocketgov.search;

import com.pocketgov.search.model.parser.Tokenizer;
import com.pocketgov.search.model.parser.Parser;
import com.pocketgov.search.model.exp.Exp;
import com.pocketgov.search.model.exp.ValueExp;
import com.pocketgov.search.model.exp.AndExp;
import com.pocketgov.search.model.exp.OrExp;
import com.pocketgov.search.util.ValidDictionary;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Parser}.
 *
 * @author Jinrui Liu @u7832189
 */
public class ParserTest {
    private final ValidDictionary dict = new ValidDictionary(
            Set.of("firstName", "lastName", "expiryDate"),
            Set.of("expired", "unexpired"),
            Set.of("noah", "smith", "china", "alice", "passport")
    );

    @Test
    public void testEmptyExpression() {
        Tokenizer tokenizer = new Tokenizer("", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertTrue(exp instanceof ValueExp);
        assertEquals("", exp.show());
        assertEquals("", parser.getSortField());
        assertEquals("", parser.getSortDirection());
    }

    @Test
    public void testSingleKeyword() {
        Tokenizer tokenizer = new Tokenizer("Noah", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertTrue(exp instanceof ValueExp);
        assertEquals("noah", exp.show());
    }

    @Test
    public void testAndExpression() {
        Tokenizer tokenizer = new Tokenizer("alice&noah and smith", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertTrue(exp instanceof AndExp);
        assertEquals("(alice & (noah & smith))", exp.show());
    }

    @Test
    public void testOrExpression() {
        Tokenizer tokenizer = new Tokenizer("#expired or china", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertTrue(exp instanceof OrExp);
        assertEquals("(expired | china)", exp.show());
    }

    @Test
    public void testMixedPrecedence() {
        Tokenizer tokenizer = new Tokenizer("noah | smith & china", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertEquals("(noah | (smith & china))", exp.show());
    }

    @Test
    public void testMissAndOption() {
        Tokenizer tokenizer = new Tokenizer("a b&c", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertEquals("(a & (b & c))", exp.show());

        tokenizer = new Tokenizer("a(b c)", dict);
        parser = new Parser(tokenizer.getTokens(), dict);
        exp = parser.parseExp();
        assertEquals("(a & (b & c))", exp.show());

        tokenizer = new Tokenizer("a(b|c)", dict);
        parser = new Parser(tokenizer.getTokens(), dict);
        exp = parser.parseExp();
        assertEquals("(a & (b | c))", exp.show());

        tokenizer = new Tokenizer("(b|c)a", dict);
        parser = new Parser(tokenizer.getTokens(), dict);
        exp = parser.parseExp();
        assertEquals("((b | c) & a)", exp.show());
    }

    @Test
    public void testParenthesesGrouping() {
        Tokenizer tokenizer = new Tokenizer("(a & b) | c", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertEquals("((a & b) | c)", exp.show());
    }

    @Test
    public void testMultiParentheses() {
        Tokenizer tokenizer = new Tokenizer("((a & b) | c)&d", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertEquals("(((a & b) | c) & d)", exp.show());

        tokenizer = new Tokenizer("(a & b) | (c&d)", dict);
        parser = new Parser(tokenizer.getTokens(), dict);
        exp = parser.parseExp();
        assertEquals("((a & b) | (c & d))", exp.show());

        tokenizer = new Tokenizer("e or((a & b) | (c&d))", dict);
        parser = new Parser(tokenizer.getTokens(), dict);
        exp = parser.parseExp();
        assertEquals("(e | ((a & b) | (c & d)))", exp.show());
        System.out.println();
    }

    @Test
    public void testSortDirective() {
        Tokenizer tokenizer = new Tokenizer("#desc+firstName noah", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp = parser.parseExp();
        assertTrue(exp instanceof ValueExp);
        assertEquals("noah", exp.show());
        assertEquals("firstName", parser.getSortField());
        assertEquals("desc", parser.getSortDirection());
    }

    @Test
    public void testMissingClosingBracketThrows() {
        Tokenizer tokenizer = new Tokenizer("(noah & smith", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp =parser.parseExp();
        assertEquals("(noah & smith)", exp.show());
    }

    @Test
    public void testUnexpectedTokenAfterExpressionThrows() {
        Tokenizer tokenizer = new Tokenizer("noah smith", dict);
        Parser parser = new Parser(tokenizer.getTokens(), dict);
        Exp exp =parser.parseExp();
        assertEquals("(noah & smith)", exp.show());
    }
}