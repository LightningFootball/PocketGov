package pocketgov.search;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.accessor.PassportFieldAccessor;
import com.pocketgov.search.model.engine.SearchEngine;
import com.pocketgov.search.model.engine.SearchEngineImpl;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SearchEngineTest {

    private SearchEngine<PassportInfo> searchEngine;
    private List<PassportInfo> testPassports;
    private List<PassportInfo> allPassports;

    @Before
    public void setUp() {
        searchEngine = new SearchEngineImpl<>(new PassportFieldAccessor());

        testPassports = List.of(
                new PassportInfo("Alice", "Smith", "P001", "AU", "2000-01-01", "2015-01-01", "2024-01-01"),
                new PassportInfo("Bob", "Wong", "P002", "NZ", "1999-02-02", "2024-02-02", "2026-05-01"),
                new PassportInfo("Charlie", "Zhou", "P003", "AU", "1995-03-03", "2010-03-03", "2023-12-31")
        );

        allPassports = new ArrayList<>();
        for (int i = 1; i <= 2500; i++) {
            String firstName = (i % 100 == 0) ? "Alice" : "User" + i;
            String lastName = "Test" + i;
            String passportId = String.format("P%04d", i);
            String nationality = (i % 2 == 0) ? "AU" : "NZ";

            String issueDate = "2010-01-01";
            String birthDate = "1990-01-01";

            // 每 500 个设置一个过期护照
            String expiryDate = (i % 500 == 0) ? "2022-01-01" : "2025-12-31";

            allPassports.add(new PassportInfo(
                    firstName, lastName, passportId, nationality,
                    birthDate, issueDate, expiryDate
            ));
        }
    }

    @Test
    public void testKeywordSearch_Alice() throws Exception {
        List<PassportInfo> result = searchEngine.search("Alice", allPassports);
        assertFalse(result.isEmpty());
        for (PassportInfo info : result) {
            System.out.println(info.getFirstName() + " " + info.getPassportNumber());
        }
    }

    @Test
    public void testTagSearch_Expired() throws Exception {
        List<PassportInfo> result = searchEngine.search("#expired", allPassports);
        assertEquals(5, result.size()); // 2500 / 500 = 5 expired
    }


    @Test
    public void testKeywordSearch() throws Exception {
        List<PassportInfo> result = searchEngine.search("Alice", testPassports);
        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getFirstName());
    }

    @Test
    public void testTagSearch() throws Exception {
        List<PassportInfo> result = searchEngine.search("#expired", testPassports);
        assertEquals(2, result.size()); // Alice + Charlie expired
    }


    @Test
    public void testSortByExpiryAsc() throws Exception {
        List<PassportInfo> result = searchEngine.search("#asc+expiryDate", testPassports);
        assertEquals(List.of("Charlie", "Alice", "Bob"),
                result.stream().map(PassportInfo::getFirstName).toList());
    }

    @Test
    public void testSortByExpiryDesc() throws Exception {
        List<PassportInfo> result = searchEngine.search("#desc+expiryDate", testPassports);
        assertEquals(List.of("Bob", "Alice", "Charlie"),
                result.stream().map(PassportInfo::getFirstName).toList());
    }

    @Test
    public void testFuzzyMatch() throws Exception {
        List<PassportInfo> result = searchEngine.search("Alsic", testPassports); // intentionally misspelled "Alice"
        assertFalse(result.isEmpty());
        assertEquals("Alice", result.get(0).getFirstName());

        result = searchEngine.search("#desc+expiryDae", testPassports);
        assertEquals(List.of("Bob", "Alice", "Charlie"),
                result.stream().map(PassportInfo::getFirstName).toList());

        result = searchEngine.search("#asc+exiryDate", testPassports);
        assertEquals(List.of("Charlie", "Alice", "Bob"),
                result.stream().map(PassportInfo::getFirstName).toList());

        result = searchEngine.search("@2024-1+expirDate", testPassports);

        List<String> names = result.stream()
                .map(PassportInfo::getFirstName)
                .collect(Collectors.toList());

        assertEquals(1, names.size());
        assertEquals("Alice", names.get(0));
    }

    @Test
    public void testTimeSearchByExplicitField() throws Exception {
        List<PassportInfo> result = searchEngine.search("@2024-01+expiryDate", testPassports);

        List<String> names = result.stream()
                .map(PassportInfo::getFirstName)
                .collect(Collectors.toList());

        assertEquals(1, names.size());
        assertEquals("Alice", names.get(0));
    }


    @Test
    public void testTimeSearchWithoutField() throws Exception {
        List<PassportInfo> result = searchEngine.search("@2024", testPassports);

        List<String> names = result.stream()
                .map(PassportInfo::getFirstName)
                .collect(Collectors.toList());

        assertEquals(2, names.size());
        assertTrue(names.contains("Alice"));
        assertTrue(names.contains("Bob"));
    }


    @Test
    public void testFuzzyTagMatching_incorrectTag() throws Exception {
        List<PassportInfo> result = searchEngine.search("#expird", testPassports);
        assertEquals(2, result.size());
        List<String> names = result.stream()
                .map(PassportInfo::getFirstName)
                .collect(Collectors.toList());
        assertTrue(names.contains("Alice"));
        assertTrue(names.contains("Charlie"));

    }

}