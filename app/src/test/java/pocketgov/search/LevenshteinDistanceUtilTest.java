package pocketgov.search;

import com.pocketgov.search.model.engine.SearchEngineImpl;
import com.pocketgov.search.util.LevenshteinDistanceUtil;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

/**
 * Unit tests for {@link LevenshteinDistanceUtil}.
 *
 * @author Jinrui Liu @u7832189
 */
public class LevenshteinDistanceUtilTest {

    @Test
    public void testCalculateExactMatch() {
        int distance = LevenshteinDistanceUtil.calculate("hello", "hello");
        assertEquals(0, distance);
    }

    @Test
    public void testCalculateSingleInsertion() {
        int distance = LevenshteinDistanceUtil.calculate("hello", "helloo");
        assertEquals(1, distance);
    }

    @Test
    public void testCalculateSingleDeletion() {
        int distance = LevenshteinDistanceUtil.calculate("hello", "hell");
        assertEquals(1, distance);
    }

    @Test
    public void testCalculateSingleSubstitution() {
        int distance = LevenshteinDistanceUtil.calculate("hello", "hallo");
        assertEquals(1, distance);
    }

    @Test
    public void testCalculateComplex() {
        int distance = LevenshteinDistanceUtil.calculate("kitten", "sitting");
        assertEquals(3, distance); // k→s, e→i, append g
    }

    @Test
    public void testCalculateEmptyString() {
        int distance = LevenshteinDistanceUtil.calculate("", "abc");
        assertEquals(3, distance);
    }

    @Test
    public void testCalculateBothEmpty() {
        int distance = LevenshteinDistanceUtil.calculate("", "");
        assertEquals(0, distance);
    }


    // Testing findClosest method
    @Test
    public void testFindClosestExactMatch() {
        String result = LevenshteinDistanceUtil.findClosest("hello", List.of("hello", "hell", "hallo"), 2);
        assertEquals("hello", result);
    }


    @Test
    public void testFindClosestThresholdExceeded() {
        String result = LevenshteinDistanceUtil.findClosest("helo", List.of("world", "java", "python"), 1);
        assertNull(result); // No match within the threshold
    }


    @Test
    public void testFindClosestNullCandidates() {
        String result = LevenshteinDistanceUtil.findClosest("test", null, 2);
        assertNull(result); // Null candidates list should return null
    }
}