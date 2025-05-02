package com.pocketgov.search.model.engine;


import com.pocketgov.search.model.exp.Exp;
import com.pocketgov.search.model.parser.Parser;
import com.pocketgov.search.model.accessor.SearchFieldAccessor;
import com.pocketgov.search.model.parser.Tokenizer;

import java.util.List;
import java.util.stream.Collectors;

public class SearchEngineImpl<T> implements SearchEngine<T> {

    private final SearchFieldAccessor<T> accessor;

    public SearchEngineImpl(SearchFieldAccessor<T> accessor) {
        this.accessor = accessor;
    }

    @Override
    public List<T> search(String query, List<T> list) throws Exception {
        Tokenizer tokenizer = new Tokenizer(query);
        Parser parser = new Parser(tokenizer);
        Exp exp = parser.parseExp();

        return list.stream()
                .filter(item -> exp.evaluate(item, accessor))
                .collect(Collectors.toList());
    }
}