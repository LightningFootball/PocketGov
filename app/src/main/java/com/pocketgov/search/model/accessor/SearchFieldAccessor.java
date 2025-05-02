package com.pocketgov.search.model.accessor;

import java.util.List;

public interface SearchFieldAccessor<T> {

    List<String> getSearchableFields(T object);

    String getExpiryDate(T object);
}