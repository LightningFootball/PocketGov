package com.pocketgov.search.presenter;

import java.util.List;

public interface SearchPresenter<T> {
    List<T> onSearch(String query, List<T> data) throws Exception;
}