package com.pocketgov.search.model.accessor;


import com.pocketgov.tax.model.TaxInfo;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * A concrete implementation of {@link SearchFieldAccessor} for the {@link TaxInfo} model.
 *
 * <p>
 * Provides access to searchable string fields and date fields from a {@code TaxInfo} object,
 * as well as valid keywords, tags, and field accessors used by the search engine.
 * </p>
 * by mapping the query components to actual fields in the {@code TaxInfo} model.
 * </p>
 *
 * <p>Supported fields include:</p>
 * <ul>
 *   <li>Searchable: firstName, lastName, passportNumber, nationality</li>
 *   <li>Date: issueDate, dateOfBirth, expiryDate</li>
 *   <li>Tags: expired, unexpired (based on expiryDate)</li>
 * </ul>
 *
 * @author Jinrui Liu @u7832189
 */
public class TaxFieldAccessor implements SearchFieldAccessor<TaxInfo> {

    private Set<String> validKeyWords;

    private Set<String> validTags;

    public TaxFieldAccessor() {
        this.validKeyWords = null;
        this.validTags = null;
    }

    /**
     * Returns a list of string fields that should be included in keyword-based search.
     *
     * @param info the tax object
     * @return list of values for searchable fields (e.g. name, payerId, year)
     */
    @Override
    public List<String> getSearchableFields(TaxInfo info) {
        List<String> fields = new ArrayList<>();
        String[] nameParts = info.getTaxPayerName().split("\\s+");
        for (String part : nameParts) {
            fields.add(part);
        }
        fields.add(info.getTaxPayerId());
        fields.add(info.getYear().toString());
        return fields;
    }

    /**
     * Returns a list of ISO 8601 date strings from the passport object,
     * used for evaluating @date-style expressions.
     *
     * @param info the tax object
     * @return list of date strings (e.g. year)
     */
    @Override
    public List<String> getDateFields(TaxInfo info) {
        return List.of(
                info.getYear().toString()
        );
    }

    /**
     * Returns a getter function for the specified field name.
     * Case-insensitive.
     *
     * @param str the field name (e.g. "firstName", "expiryDate")
     * @return a function that retrieves the corresponding value from the object, or null if not found
     */
    @Override
    public Function<TaxInfo, String> getFieldGetter(String str) {
        switch (str.toLowerCase()) {
            case "taxpayername":
                return TaxInfo::getTaxPayerName;
            case "taxpayerid":
                return TaxInfo::getTaxPayerId;
            case "year":
                return TaxInfo -> TaxInfo.getYear().toString();
            default:
                return null;
        }
    }

    /**
     * Builds and returns a set of valid keywords from a list of passport records.
     * Only runs once; subsequent calls reuse cached results.
     *
     * @param infos the list of passports used to extract keyword candidates
     * @return a set of normalized lowercase keywords
     */
    @Override
    public Set<String> setValidKeywords(List<TaxInfo> infos) {
        if (validKeyWords == null) {
            validKeyWords = new HashSet<>();
            for (TaxInfo info : infos) {
                String[] nameParts = info.getTaxPayerName().split("\\s+");
                for (String part : nameParts) {
                    validKeyWords.add(part);
                }
            }
        }
        return validKeyWords;
    }

    /**
     * Returns the set of valid keywords extracted from previous data.
     *
     * @return the keyword set
     */
    @Override
    public Set<String> getValidKeywords() {
        return validKeyWords;
    }

    /**
     * Returns the supported logical tags (not defined).
     *
     * @return a set of valid tag values
     */
    @Override
    public Set<String> getValidTags() {
        return validTags;
    }

    /**
     * Uses reflection to get all declared field names from {@link TaxInfo}.
     *
     * @return a set of field names
     */
    @Override
    public Set<String> getValidFields() {
        return Arrays.stream(TaxInfo.class.getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.toSet());
    }
}