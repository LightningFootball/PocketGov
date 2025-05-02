package com.pocketgov.search.model.exp;


import com.pocketgov.search.model.accessor.SearchFieldAccessor;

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
    public <T> boolean evaluate(T obj, SearchFieldAccessor<T> accessor) {
        return left.evaluate(obj, accessor) && right.evaluate(obj, accessor);
    }
}
