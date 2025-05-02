package com.pocketgov.passport.service;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.accessor.SearchFieldAccessor;

import java.util.List;
import java.util.function.Function;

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
        switch (str) {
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
}