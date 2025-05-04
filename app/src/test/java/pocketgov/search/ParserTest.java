package pocketgov.search;

import org.junit.Test;
import static org.junit.Assert.*;

import com.pocketgov.search.model.exp.Exp;
import com.pocketgov.search.model.parser.Parser;
import com.pocketgov.search.model.parser.Tokenizer;


public class ParserTest {

    @Test
    public void testSimpleAndExpression() {
        String input = "alice & #expired";
        Parser parser = new Parser(new Tokenizer(input));
        Exp expression = parser.parseExp();

        String expected = "(alice & expired)";
        assertEquals(expected, expression.show());
    }

    @Test
    public void testOrExpression() {
        String input = "bob | #unexpired";
        Parser parser = new Parser(new Tokenizer(input));
        Exp expression = parser.parseExp();

        String expected = "(bob | unexpired)";
        assertEquals(expected, expression.show());
    }

    @Test
    public void testGroupedExpression() {
        String input = "( alice | bob ) & #expired";
        Parser parser = new Parser(new Tokenizer(input));
        Exp expression = parser.parseExp();

        String expected = "((alice | bob) & expired)";
        assertEquals(expected, expression.show());
    }

    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidExpression() {
        String input = "alice &";
        Parser parser = new Parser(new Tokenizer(input));
        parser.parseExp(); // should throw due to incomplete expression
    }

    @Test(expected = Parser.IllegalProductionException.class)
    public void testMissingClosingBracket() {
        String input = "(alice & bob";
        Parser parser = new Parser(new Tokenizer(input));
        parser.parseExp(); // should throw due to missing ')'
    }
}

