package com.pocketgov.search.presenter;

import com.pocketgov.search.model.engine.SearchEngine;

import java.util.List;

public class SearchPresenterImpl<T> implements SearchPresenter<T> {

    private final SearchEngine<T> engine;

    public SearchPresenterImpl(SearchEngine<T> engine) {
        this.engine = engine;
    }

    @Override
    public List<T> onSearch(String query, List<T> data) throws Exception {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be empty.");
        }
        return engine.search(query, data);
    }
}
