package com.pocketgov.search.model;


import com.pocketgov.passport.model.PassportInfo;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class SearchEngineImpl implements SearchEngine {

    @Override
    public List<PassportInfo> search(String query, List<PassportInfo> passportList) throws Exception {
        Tokenizer tokenizer = new Tokenizer(query);
        Parser parser = new Parser(tokenizer);
        Exp expressionTree = parser.parseExp();

        return passportList.stream()
                .filter(expressionTree::evaluate)
                .sorted(Comparator.comparing(PassportInfo::getExpiryDate))
                .collect(Collectors.toList());
    }
}