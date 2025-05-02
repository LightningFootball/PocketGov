package com.pocketgov.search.model;

import java.io.File;
import java.io.InputStream;

public interface SearchEngine {
    File search(String query, InputStream jsonInput) throws Exception;
}