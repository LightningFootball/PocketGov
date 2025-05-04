package com.pocketgov.search.util;


import java.util.Set;

/**
 * Stores the valid fields, tags, and keywords for a specific domain (e.g. Passport or User).
 *
 * @author Jinrui Liu
 */
public class ValidDictionary {
    private final Set<String> validFields;
    private final Set<String> validTags;
    private final Set<String> validKeywords;

    public ValidDictionary(Set<String> fields, Set<String> tags, Set<String> keywords) {
        this.validFields = fields;
        this.validTags = tags;
        this.validKeywords = keywords;
    }

    public Set<String> getValidFields() {
        return validFields;
    }

    public Set<String> getValidTags() {
        return validTags;
    }

    public Set<String> getValidKeywords() {
        return validKeywords;
    }
}