package com.pocketgov.search.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pocketgov.passport.model.PassportInfo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class SearchEngineImpl implements SearchEngine {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public File search(String query, InputStream jsonInput) throws Exception {
        Tokenizer tokenizer = new Tokenizer(query);
        Parser parser = new Parser(tokenizer);
        Exp expressionTree = parser.parseExp();

        List<PassportInfo> allPassports = mapper.readValue(jsonInput, new TypeReference<List<PassportInfo>>() {});

        List<PassportInfo> matched = allPassports.stream()
                .filter(expressionTree::evaluate)
                .sorted(Comparator.comparing(PassportInfo::getExpiryDate))
                .collect(Collectors.toList());

        File resultFile = Files.createTempFile("search_result_", ".json").toFile();
        try (OutputStream out = new FileOutputStream(resultFile)) {
            mapper.writerWithDefaultPrettyPrinter().writeValue(out, matched);
        }

        return resultFile;
    }
}