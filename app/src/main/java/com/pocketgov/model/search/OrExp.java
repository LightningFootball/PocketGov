package com.pocketgov.model.search;

public class OrExp extends Exp {

    private final Exp left;
    private final Exp right;

    public OrExp(Exp left, Exp right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public String show() {
        return "(" + left.show() + " | " + right.show() + ")";
    }

}
