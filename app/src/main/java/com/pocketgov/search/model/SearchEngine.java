package com.pocketgov.search.model;

import com.pocketgov.passport.model.PassportInfo;

import java.io.File;
import java.io.InputStream;
import java.util.List;

public interface SearchEngine {
    List<PassportInfo> search(String query, List<PassportInfo> passportList) throws Exception;
}