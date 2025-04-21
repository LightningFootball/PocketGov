package com.pocketgov.model.search;

public class ValueExp extends Exp{
    private final Token token;

    public ValueExp(Token token) {
        this.token = token;
    }

    @Override
    public String show() {
        return token.getValue();
    }
}
