package com.pocketgov.search.model.accessor;

import com.pocketgov.passport.model.PassportInfo;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * A concrete implementation of {@link SearchFieldAccessor} for the {@link PassportInfo} model.
 *
 * <p>
 * Provides access to searchable string fields and date fields from a {@code PassportInfo} object,
 * as well as valid keywords, tags, and field accessors used by the search engine.
 * </p>
 *
 * <p>
 * This class enables structured queries like:
 * <pre>{@code
 *     Noah & #expired or @2026-1+expiryDate
 * }</pre>
 * by mapping the query components to actual fields in the {@code PassportInfo} model.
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
public class PassportFieldAccessor implements SearchFieldAccessor<PassportInfo> {

    private Set<String> validKeyWords;

    private Set<String> validTags;

    public PassportFieldAccessor() {
        this.validKeyWords = null;
        validTags = Set.of("expired", "unexpired");
    }

    /**
     * Returns a list of string fields that should be included in keyword-based search.
     *
     * @param p the passport object
     * @return list of values for searchable fields (e.g. name, passport number)
     */
    @Override
    public List<String> getSearchableFields(PassportInfo p) {
        return List.of(
                p.getFirstName(),
                p.getLastName(),
                p.getPassportNumber(),
                p.getNationality()
        );
    }

    /**
     * Returns a list of ISO 8601 date strings from the passport object,
     * used for evaluating @date-style expressions.
     *
     * @param p the passport object
     * @return list of date strings (e.g. issueDate, expiryDate)
     */
    @Override
    public List<String> getDateFields(PassportInfo p) {
        return List.of(
                p.getIssueDate(),
                p.getDateOfBirth(),
                p.getExpiryDate()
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
    public Function<PassportInfo, String> getFieldGetter(String str) {
        switch (str.toLowerCase()) {
            case "firstname":
                return PassportInfo::getFirstName;
            case "lastname":
                return PassportInfo::getLastName;
            case "passportnumber":
                return PassportInfo::getPassportNumber;
            case "nationality":
                return PassportInfo::getNationality;
            case "expirydate":
            case "":
                return PassportInfo::getExpiryDate;
            case "dateofbirth":
                return PassportInfo::getDateOfBirth;
            case "issuedate":
                return PassportInfo::getIssueDate;
            default:
                return null;
        }
    }

    /**
     * Builds and returns a set of valid keywords from a list of passport records.
     * Only runs once; subsequent calls reuse cached results.
     *
     * @param passportInfos the list of passports used to extract keyword candidates
     * @return a set of normalized lowercase keywords
     */
    @Override
    public Set<String> setValidKeywords(List<PassportInfo> passportInfos) {
        if (validKeyWords == null) {
            validKeyWords = new HashSet<>();
            for (PassportInfo p : passportInfos) {
                validKeyWords.add(p.getFirstName().toLowerCase());
                validKeyWords.add(p.getLastName().toLowerCase());
                validKeyWords.add(p.getNationality().toLowerCase());
                validKeyWords.add(p.getPassportNumber().toLowerCase());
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
     * Returns the supported logical tags (e.g. "expired", "unexpired").
     *
     * @return a set of valid tag values
     */
    @Override
    public Set<String> getValidTags() {
        return validTags;
    }

    /**
     * Uses reflection to get all declared field names from {@link PassportInfo}.
     *
     * @return a set of field names
     */
    @Override
    public Set<String> getValidFields() {
        return Arrays.stream(PassportInfo.class.getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.toSet());
    }
}