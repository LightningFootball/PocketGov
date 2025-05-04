package com.pocketgov.search.model.exp;


import com.pocketgov.search.model.accessor.SearchFieldAccessor;

public abstract class Exp {

    public abstract String show();

    public abstract <T> boolean evaluate(T obj, SearchFieldAccessor<T> accessor);

}
