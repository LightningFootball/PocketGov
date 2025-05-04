package com.pocketgov.search.model.engine;


import static java.util.Comparator.naturalOrder;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.exp.Exp;
import com.pocketgov.search.model.parser.Parser;
import com.pocketgov.search.model.accessor.SearchFieldAccessor;
import com.pocketgov.search.model.parser.Tokenizer;
import com.pocketgov.search.util.ValidDictionary;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.function.Function;

public class SearchEngineImpl<T> implements SearchEngine<T> {

    private final SearchFieldAccessor<T> accessor;
    private List<String> errors;

    public SearchEngineImpl(SearchFieldAccessor<T> accessor) {
        this.accessor = accessor;
        errors = new ArrayList<>();
    }

    @Override
    public List<T> search(String query, List<T> list) throws Exception {


        ValidDictionary dict = new ValidDictionary(
                accessor.getValidFields(), accessor.getValidTags(), accessor.setValidKeywords(list));

        Tokenizer tokenizer = new Tokenizer(query, dict);
        errors.addAll(tokenizer.getErrors());
        if(tokenizer.getTokens().isEmpty()){
            return List.of();
        }
        Parser parser = new Parser(tokenizer, dict);
        Exp exp = parser.parseExp();

        Stream<T> stream = list.stream().filter(item -> exp.evaluate(item, accessor));

        String sortDirection = parser.getSortDirection();
        if (sortDirection != "") {
            String sortField = parser.getSortField();

            Comparator<T> comparator = Comparator.comparing(accessor.getFieldGetter(sortField));

            if (sortDirection != null && sortDirection.equalsIgnoreCase("desc")) {
                comparator = comparator.reversed();
            }
            stream = stream.sorted(comparator);
        }

        return stream.collect(Collectors.toList());

    }

    public List<String> getErrors() {
        return errors;
    }
}