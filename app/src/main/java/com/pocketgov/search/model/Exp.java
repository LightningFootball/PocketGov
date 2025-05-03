package com.pocketgov.search.model;

import com.pocketgov.passport.model.PassportInfo;

public abstract class Exp {

    public abstract String show();

    public abstract boolean evaluate(PassportInfo passport);

}
