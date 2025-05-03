package pocketgov.search;
import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.accessor.PassportFieldAccessor;
import com.pocketgov.search.model.engine.SearchEngine;
import com.pocketgov.search.model.engine.SearchEngineImpl;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;


import java.util.List;
import java.util.stream.Collectors;

public class SearchEngineTest {

    private SearchEngine<PassportInfo> searchEngine;
    private List<PassportInfo> allPassports;

    @Before
    public void setUp() {
        searchEngine = new SearchEngineImpl<>(new PassportFieldAccessor());

        allPassports = List.of(
                new PassportInfo("Alice", "Smith", "P001", "AU", "2000-01-01", "2015-01-01", "2024-01-01"),
                new PassportInfo("Bob", "Wong", "P002", "NZ", "1999-02-02", "2024-02-02", "2026-05-01"),
                new PassportInfo("Charlie", "Zhou", "P003", "AU", "1995-03-03", "2010-03-03", "2023-12-31")
        );
    }

    @Test
    public void testKeywordSearch() throws Exception {
        List<PassportInfo> result = searchEngine.search("Alice", allPassports);
        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getFirstName());
    }

//    @Test
//    public void testTagSearch() throws Exception {
//        List<PassportInfo> result = searchEngine.search("#expired", allPassports);
//        assertEquals(2, result.size()); // Alice + Charlie expired
//    }


    @Test
    public void testSortByExpiryAsc() throws Exception {
        List<PassportInfo> result = searchEngine.search("#asc(expiryDate)", allPassports);
        assertEquals(List.of("Charlie", "Alice", "Bob"),
                result.stream().map(PassportInfo::getFirstName).toList());
    }

    @Test
    public void testSortByExpiryDesc() throws Exception {
        List<PassportInfo> result = searchEngine.search("#desc(expiryDate)", allPassports);
        assertEquals(List.of("Bob", "Alice", "Charlie"),
                result.stream().map(PassportInfo::getFirstName).toList());
    }

    @Test
    public void testFuzzyMatch() throws Exception {
        List<PassportInfo> result = searchEngine.search("Alsic", allPassports); // intentionally misspelled "Alice"
        assertFalse(result.isEmpty());
        assertEquals("Alice", result.get(0).getFirstName());

        result = searchEngine.search("#desc(expiryDae)", allPassports);
        assertEquals(List.of("Bob", "Alice", "Charlie"),
                result.stream().map(PassportInfo::getFirstName).toList());

        result = searchEngine.search("#asc(exiryDate)", allPassports);
        assertEquals(List.of("Charlie", "Alice", "Bob"),
                result.stream().map(PassportInfo::getFirstName).toList());

        result = searchEngine.search("@2024-1(expirDate)", allPassports);

        List<String> names = result.stream()
                .map(PassportInfo::getFirstName)
                .collect(Collectors.toList());

        assertEquals(1, names.size());
        assertEquals("Alice", names.get(0));
    }

    @Test
    public void testTimeSearchByExplicitField() throws Exception {
        List<PassportInfo> result = searchEngine.search("@2024-01(expiryDate)", allPassports);

        List<String> names = result.stream()
                .map(PassportInfo::getFirstName)
                .collect(Collectors.toList());

        assertEquals(1, names.size());
        assertEquals("Alice", names.get(0));
    }


    @Test
    public void testTimeSearchWithoutField() throws Exception {
        List<PassportInfo> result = searchEngine.search("@2024", allPassports);

        List<String> names = result.stream()
                .map(PassportInfo::getFirstName)
                .collect(Collectors.toList());

        assertEquals(2, names.size());
        assertTrue(names.contains("Alice"));
        assertTrue(names.contains("Bob"));
    }


    @Test
    public void testFuzzyTagMatching_incorrectTag() throws Exception {
        // 明显拼错的标签，无法模糊匹配
        List<PassportInfo> result = searchEngine.search("#expird", allPassports);
        assertEquals(2, result.size());
        List<String> names = result.stream()
                .map(PassportInfo::getFirstName)
                .collect(Collectors.toList());
        assertTrue(names.contains("Alice"));
        assertTrue(names.contains("Charlie"));

    }

}