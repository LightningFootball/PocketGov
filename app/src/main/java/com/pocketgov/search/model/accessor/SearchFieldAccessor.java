package com.pocketgov.search.model.accessor;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

public interface SearchFieldAccessor<T> {

    List<String> getSearchableFields(T object);

    List<String> getDateFields(T object);

    Function<T, String> getFieldGetter(String str);

    Set<String> setValidKeywords(List<T> list);

    Set<String> getValidKeywords();

    Set<String> getValidTags();

    Set<String> getValidFields();


}