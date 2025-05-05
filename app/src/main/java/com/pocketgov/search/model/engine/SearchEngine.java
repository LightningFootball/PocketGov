package com.pocketgov.search.model.engine;

import java.util.List;

public interface SearchEngine<T> {
    List<T> search(String query, List<T> list) throws Exception;

    List<String> getErrors();
}