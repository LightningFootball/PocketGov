package pocketgov.search;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.accessor.PassportFieldAccessor;
import com.pocketgov.search.model.accessor.TaxFieldAccessor;
import com.pocketgov.search.model.engine.SearchEngine;
import com.pocketgov.search.model.engine.SearchEngineImpl;
import com.pocketgov.tax.model.TaxInfo;
import com.pocketgov.util.IdCardNumberGenerator;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Unit tests for {@link SearchEngineImpl}.
 *
 * @author Jinrui Liu @u7832189
 */
public class SearchEngineTest {

    private SearchEngine<PassportInfo> searchEngine;
    private List<PassportInfo> testPassports;
    private List<PassportInfo> allPassports;
    private SearchEngine<TaxInfo> searchEngineTax;
    private List<TaxInfo> taxRecords;

    @Before
    public void setUp() {
        searchEngine = new SearchEngineImpl<>(new PassportFieldAccessor());

        testPassports = List.of(
                new PassportInfo("1", "Alice", "Smith", "P001", "AU", "2000-01-01", "2015-01-01", "2024-01-01"),
                new PassportInfo("2", "Bob", "Wong", "P002", "NZ", "1999-02-02", "2024-02-02", "2026-05-01"),
                new PassportInfo("3", "Charlie", "Zhou", "P003", "AU", "1995-03-03", "2010-03-03", "2023-12-31")
        );

        allPassports = new ArrayList<>();
        for (int i = 1; i <= 2500; i++) {
            String firstName = (i % 100 == 0) ? "Alice" : "User" + i;
            String lastName = "Test" + i;
            String passportId = String.format("P%04d", i);
            String nationality = (i % 2 == 0) ? "AU" : "NZ";

            String issueDate = "2010-01-01";
            String birthDate = "1990-01-01";

            String expiryDate = (i % 500 == 0) ? "2022-01-01" : "2025-12-31";

            allPassports.add(new PassportInfo("4",
                    firstName, lastName, passportId, nationality,
                    birthDate, issueDate, expiryDate
            ));
        }

        searchEngineTax = new SearchEngineImpl<>(new TaxFieldAccessor());
        taxRecords = new ArrayList<>();
        TaxInfo record1 = new TaxInfo(
                UUID.randomUUID(),
                IdCardNumberGenerator.generateRandomTestIdCard(),
                "Alice Johnson",
                "TP12345678",
                85000.00,
                12000.00,
                UUID.randomUUID(),
                "2023"
        );

        TaxInfo record2 = new TaxInfo(
                UUID.randomUUID(),
                IdCardNumberGenerator.generateRandomTestIdCard(),
                "Bob Smith",
                "TP87654321",
                92000.00,
                15000.00,
                UUID.randomUUID(),
                "2022"
        );

        TaxInfo record3 = new TaxInfo(
                UUID.randomUUID(),
                IdCardNumberGenerator.generateRandomTestIdCard(),
                "Charlie Lee",
                "TP99887766",
                78000.00,
                8000.00,
                UUID.randomUUID(),
                "2024"
        );

        taxRecords.add(record1);
        taxRecords.add(record2);
        taxRecords.add(record3);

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

    @Test
    public void testTax() throws Exception {
        List<TaxInfo> result = searchEngineTax.search("Alice Johnson", taxRecords);
        List<String> names = result.stream()
                .map(TaxInfo::getTaxPayerName)
                .collect(Collectors.toList());

        assertEquals(1, names.size());
        assertEquals("Alice Johnson", names.get(0));
    }

}