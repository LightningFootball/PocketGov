package com.pocketgov.passport.service;

import com.pocketgov.passport.model.PassportInfo;
import com.pocketgov.search.model.accessor.SearchFieldAccessor;

import java.util.List;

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
    public String getExpiryDate(PassportInfo p) {
        return p.getExpiryDate();
    }
}