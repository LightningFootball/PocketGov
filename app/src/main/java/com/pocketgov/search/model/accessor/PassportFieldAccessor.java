package com.pocketgov.search.model.accessor;

import com.pocketgov.passport.model.PassportInfo;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PassportFieldAccessor implements SearchFieldAccessor<PassportInfo> {

    private Set<String> validKeyWords;

    private Set<String> validTags;

    public PassportFieldAccessor() {
        this.validKeyWords = null;
        validTags = Set.of("expired", "unexpired");
    }

    @Override
    public List<String> getSearchableFields(PassportInfo p) {
        return List.of(
                p.getFirstName(),
                p.getLastName(),
                p.getPassportNumber(),
                p.getNationality()
        );
    }

    @Override
    public List<String> getDateFields(PassportInfo p) {
        return List.of(
                p.getIssueDate(),
                p.getDateOfBirth(),
                p.getExpiryDate()
        );
    }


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

    @Override
    public Set<String> getValidKeywords() {
        return validKeyWords;
    }

    @Override
    public Set<String> getValidTags() {
        return validTags;
    }

    @Override
    public Set<String> getValidFields() {
        return Arrays.stream(PassportInfo.class.getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.toSet());
    }
}