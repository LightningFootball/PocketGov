//package pocketgov.search;
//
//import org.junit.Test;
//
//import static org.junit.Assert.*;
//
//import com.pocketgov.passport.model.PassportInfo;
//import com.pocketgov.search.SearchContract;
//import com.pocketgov.search.model.engine.SearchEngineFactory;
//import com.pocketgov.search.presenter.SearchPresenter;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//
//public class SearchTest {
//    private final List<PassportInfo> allPassports = List.of(
//            new PassportInfo("Alice", "Smith", "P001", "AU", "2000-01-01", "2015-01-01", "2024-01-01"),
//            new PassportInfo("Charlie", "Zhou", "P003", "AU", "1995-03-03", "2010-03-03", "2023-12-31"),
//            new PassportInfo("Bob", "Wong", "P002", "NZ", "1999-02-02", "2014-02-02", "2026-05-01")
//    );
//
//    private final SearchContract.Presenter<PassportInfo> presenter =
//            new SearchPresenter<>(SearchContract.View<PassportInfo> view, SearchEngine<PassportInfo> searchEngine);
//
//    @Test
//    public void testSearchFilterExpired() throws Exception {
//        List<PassportInfo> result = presenter.performSearch("( alice | bob ) & #expired", allPassports);
//        assertEquals(1, result.size());
//        assertEquals("Alice", result.get(0).getFirstName());
//    }
//
//    @Test
//    public void testSortByExpiryAsc() throws Exception {
//        List<PassportInfo> sorted = presenter.onSearch("#asc(expiryDate)", allPassports);
//        List<String> names = sorted.stream()
//                .map(PassportInfo::getFirstName)
//                .collect(Collectors.toList());
//        assertEquals(List.of("Charlie", "Alice", "Bob"), names);
//    }
//
//    @Test
//    public void testSortByExpiryDesc() throws Exception {
//        List<PassportInfo> sorted = presenter.onSearch("#desc(expiryDate)", allPassports);
//        List<String> names = sorted.stream()
//                .map(PassportInfo::getFirstName)
//                .collect(Collectors.toList());
//
//        assertEquals(List.of("Bob", "Alice", "Charlie"), names);
//    }
//
//    @Test
//    public void testSortByFirstNameAsc() throws Exception {
//        List<PassportInfo> sorted = presenter.onSearch("#asc(firstName)", allPassports);
//        List<String> names = sorted.stream()
//                .map(PassportInfo::getFirstName)
//                .collect(Collectors.toList());
//
//        assertEquals(List.of("Alice", "Bob", "Charlie"), names);
//    }
//    @Test
//    public void testSortByFirstNameDesc() throws Exception {
//        List<PassportInfo> sorted = presenter.onSearch("#desc(firstName)", allPassports);
//        List<String> names = sorted.stream()
//                .map(PassportInfo::getFirstName)
//                .collect(Collectors.toList());
//
//        assertEquals(List.of("Charlie", "Bob", "Alice"), names);
//    }
//
//    @Test
//    public void testInvalidSortFieldDefaultsToUnchanged() throws Exception {
//        List<PassportInfo> sorted = presenter.onSearch("#asc(nonExistentField)", allPassports);
//        List<String> names = sorted.stream()
//                .map(PassportInfo::getFirstName)
//                .collect(Collectors.toList());
//
//        assertEquals(List.of("Alice", "Bob", "Charlie"), names);
//    }
//}