package com.pocketgov.passport.service;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.accessor.SearchFieldAccessor;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PassportFieldAccessor implements SearchFieldAccessor<PassportInfo> {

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
    public Function<PassportInfo, String> getFieldGetter(String str) {
        switch (str.toLowerCase()) {
            case "expirydate":
                return PassportInfo::getExpiryDate;
            case "firstname":
                return PassportInfo::getFirstName;
            case "lastname":
                return PassportInfo::getLastName;
            default:
                return PassportInfo::getFirstName;
        }
    }

    @Override
    public Set<String> getValidKeywords() {
        return Collections.emptySet();
    }

    @Override
    public Set<String> getValidTags() {
        return Collections.emptySet();
    }

    @Override
    public Set<String> getValidFields() {
        return Arrays.stream(PassportInfo.class.getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.toSet());
    }
}