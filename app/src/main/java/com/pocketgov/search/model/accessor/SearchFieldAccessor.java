package com.pocketgov.search.model.accessor;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * An abstraction for accessing searchable and filterable fields of objects used in structured search.
 *
 * <p>
 * This interface defines how to extract:
 * <ul>
 *   <li>String fields for keyword matching</li>
 *   <li>Date fields for time-based filtering (e.g., @2025-01)</li>
 *   <li>Field-specific getter functions for sorting</li>
 *   <li>Valid keywords, tags, and field names for validation and correction</li>
 * </ul>
 * </p>
 *
 * <p>
 * Each data model (e.g. {@code PassportInfo}) should have its own implementation.
 * </p>
 *
 * @param <T> the data model type to be accessed (e.g., PassportInfo)
 *
 * @author Jinrui Liu @u7832189
 */
public interface SearchFieldAccessor<T> {

    /**
     * Returns a list of string values from fields used in keyword matching.
     *
     * @param object the object to extract searchable fields from
     * @return list of string field values
     */
    List<String> getSearchableFields(T object);

    /**
     * Returns a list of ISO 8601 date strings for date-based filtering.
     *
     * @param object the object to extract date fields from
     * @return list of date string values
     */
    List<String> getDateFields(T object);

    /**
     * Returns a field getter function for the specified field name.
     * Used in sorting and field-specific comparisons.
     *
     * @param str the field name (case-insensitive)
     * @return function that extracts a string value from the object, or null if field not found
     */
    Function<T, String> getFieldGetter(String str);

    /**
     * Extracts a set of valid keywords from a list of objects for fuzzy matching.
     *
     * @param list the list of objects to scan for keyword values
     * @return a set of lowercase keyword strings
     */
    Set<String> setValidKeywords(List<T> list);

    /**
     * Returns the cached set of valid keywords from previous keyword extraction.
     *
     * @return set of valid keywords
     */
    Set<String> getValidKeywords();

    /**
     * Returns the set of valid tags supported in the domain (e.g., "expired").
     *
     * @return set of valid tag strings
     */
    Set<String> getValidTags();

    /**
     * Returns the set of all valid field names in the data model.
     * Used for validation and fuzzy correction of field input.
     *
     * @return set of valid field names
     */
    Set<String> getValidFields();


}