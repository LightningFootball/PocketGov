package com.pocketgov.search.util;


import java.util.Set;

/**
 * A container class that holds valid field names, tag values, and keyword candidates
 * used during query validation, fuzzy correction, and parsing.
 *
 * <p>
 * This dictionary is typically built based on a specific domain model,
 * such as {@code PassportInfo}, and is passed to {@link com.pocketgov.search.model.parser.Tokenizer}
 * and {@link com.pocketgov.search.model.parser.Parser} to assist with:
 * </p>
 * <ul>
 *   <li>Field name validation and fuzzy correction (e.g., "expirayDate" → "expiryDate")</li>
 *   <li>Tag validation (e.g., "expired", "unexpired")</li>
 *   <li>Keyword correction and search validation</li>
 * </ul>
 *
 * <p>
 * This class is immutable after construction.
 * </p>
 *
 * @author Jinrui Liu @u7832189
 */
public class ValidDictionary {
    private final Set<String> validFields;
    private final Set<String> validTags;
    private final Set<String> validKeywords;

    /**
     * Constructs a new dictionary with predefined sets of valid fields, tags, and keywords.
     *
     * @param fields   set of valid field names (e.g., "firstName", "expiryDate")
     * @param tags     set of valid tag values (e.g., "expired")
     * @param keywords set of valid search keywords (e.g., "Noah", "China")
     */
    public ValidDictionary(Set<String> fields, Set<String> tags, Set<String> keywords) {
        this.validFields = fields;
        this.validTags = tags;
        this.validKeywords = keywords;
    }

    /**
     * Returns the set of valid field names.
     *
     * @return field name set
     */
    public Set<String> getValidFields() {
        return validFields;
    }

    /**
     * Returns the set of valid tag values.
     *
     * @return tag value set
     */
    public Set<String> getValidTags() {
        return validTags;
    }

    /**
     * Returns the set of valid keyword candidates.
     *
     * @return keyword set
     */
    public Set<String> getValidKeywords() {
        return validKeywords;
    }
}