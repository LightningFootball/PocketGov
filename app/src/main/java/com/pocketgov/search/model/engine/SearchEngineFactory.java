package com.pocketgov.search.model.engine;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.accessor.PassportFieldAccessor;

public class SearchEngineFactory {

    public static SearchEngine<PassportInfo> forPassport() {
        return new SearchEngineImpl<>(new PassportFieldAccessor());
    }

    // more
    // public static SearchEngine<User> forUser() { ... }
}