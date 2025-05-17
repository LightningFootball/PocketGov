package com.pocketgov.search.model.engine;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.accessor.PassportFieldAccessor;
import com.pocketgov.search.model.accessor.TaxFieldAccessor;
import com.pocketgov.tax.model.TaxInfo;

/**
 * A factory class for creating {@link SearchEngine} instances tailored to specific data models.
 *
 * <p>
 * Each method in this class returns a configured {@code SearchEngine<T>} instance,
 * pre-wired with a {@link com.pocketgov.search.model.accessor.SearchFieldAccessor}
 * appropriate for the given data type.
 * </p>
 *
 * <p>
 * This allows consumers to easily create type-safe search engines for different models,
 * such as passports, users, etc.
 * </p>
 *
 * <h2>Example</h2>
 * <pre>{@code
 *     SearchEngine<PassportInfo> engine = SearchEngineFactory.forPassport();
 *     List<PassportInfo> results = engine.search("Noah & #expired", passportList);
 * }</pre>
 *
 * @author Jinrui Liu @u7832189
 */
public class SearchEngineFactory {

    public static SearchEngine<PassportInfo> forPassport() {
        return new SearchEngineImpl<>(new PassportFieldAccessor());
    }


    public static SearchEngine<TaxInfo> forTax() {
        return new SearchEngineImpl<>(new TaxFieldAccessor());
    }
}