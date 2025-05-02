package pocketgov.search;

import org.junit.Test;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.passport.service.PassportFieldAccessor;
import com.pocketgov.search.model.engine.SearchEngine;
import com.pocketgov.search.model.engine.SearchEngineFactory;
import com.pocketgov.search.model.engine.SearchEngineImpl;
import com.pocketgov.search.model.accessor.SearchFieldAccessor;
import com.pocketgov.search.presenter.SearchPresenter;
import com.pocketgov.search.presenter.SearchPresenterImpl;

import java.util.List;


public class SearchTest {

    @Test
    public void testSearch() throws Exception {

        List<PassportInfo> allPassports = List.of(
                new PassportInfo("Alice", "Smith", "P001", "AU", "2000-01-01", "2015-01-01", "2024-01-01"),
                new PassportInfo("Bob", "Wong", "P002", "NZ", "1999-02-02", "2014-02-02", "2026-05-01"),
                new PassportInfo("Charlie", "Zhou", "P003", "AU", "1995-03-03", "2010-03-03", "2023-12-31")
        );

        SearchPresenter<PassportInfo> presenter =
                new SearchPresenterImpl<>(SearchEngineFactory.forPassport());
        List<PassportInfo> result = presenter.onSearch("( alice | bob ) & #expired", allPassports);

        result.forEach(p ->
                System.out.println(p.getFirstName() + " - " + p.getExpiryDate())
        );
    }
}