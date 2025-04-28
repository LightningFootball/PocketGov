package com.pocketgov.search.model;

import com.pocketgov.repository.FileInfo;

import java.util.List;
import java.util.stream.Collectors;


/**
 * SearchProcessor is responsible for executing structured search queries
 * against a list of FileInfo documents.
 * <p>
 * The process includes:
 * 1. Tokenizing the input query string into meaningful tokens
 * 2. Parsing the tokens into a logical expression tree
 * 3. Evaluating the expression tree against searchable fields of each file
 * <p>
 *
 *
 * @author Jinrui Liu
 */
public class SearchProcessor {

    /**
     * Processes the search query against a list of files.
     *
     * @param query a structured query string
     * @param files the list of FileInfo documents to be searched
     * @return a list of FileInfo objects that match the search expression
     */
    public List<FileInfo> process(String query, List<FileInfo> files) {
        Tokenizer tokenizer = new Tokenizer(query);
        Parser parser = new Parser(tokenizer);
        Exp exp = parser.parseExp();

        Evaluator evaluator = new Evaluator();

        List<Evaluator.Searchable> searchables = files.stream()
                .map(f -> new FileInfoAdapter(f, List.of()))
                .collect(Collectors.toList());

        return evaluator.evaluate(exp, searchables).stream()
                .map(s -> ((FileInfoAdapter) s).getOriginalFile())
                .collect(Collectors.toList());
    }

}