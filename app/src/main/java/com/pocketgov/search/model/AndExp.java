package com.pocketgov.search.model;

import com.pocketgov.passport.model.PassportInfo;

public class AndExp extends Exp {
    private final Exp left;
    private final Exp right;

    public AndExp(Exp left, Exp right) {
        this.left = left;
        this.right = right;
    }

    public Exp getLeft() {
        return left;
    }

    public Exp getRight() {
        return right;
    }

    @Override
    public String show() {
        return "(" + left.show() + " & " + right.show() + ")";
    }

    @Override
    public boolean evaluate(PassportInfo passport) {
        return left.evaluate(passport) && right.evaluate(passport);
    }
}
