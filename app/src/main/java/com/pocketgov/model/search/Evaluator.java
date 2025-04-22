package com.pocketgov.model.search;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Evaluator for executing parsed search expressions (Exp) on documents.

 * <p>
 * The basic evaluation supports:
 * - ValueExp: keyword/token presence
 * - AndExp: logical conjunction (both sides must match)
 * - OrExp: logical disjunction (either side can match)
 * </p>
 *
 * @author Jinrui Liu
 */
public class Evaluator {

    /**
     * A basic interface for documents that can be searched.
     */
    public interface Searchable {
        List<SearchField> getSearchFields(); // instead of List<String>
    }

    /**
     * Evaluates the expression against all documents and returns those that match.
     *
     * @param exp the root of the parsed expression tree
     * @param allDocuments a list of documents to search
     * @return a filtered list of documents that satisfy the expression
     */
    public List<Searchable> evaluate(Exp exp, List<Searchable> allDocuments) {
        return allDocuments.stream()
                .filter(doc -> evaluateExp(exp, doc))
                .collect(Collectors.toList());
    }

    /**
     * Recursively evaluates a single document against an expression.
     *
     * @param exp the current expression node
     * @param doc the document to search
     * @return true if the document satisfies the expression, false otherwise
     */
    private boolean evaluateExp(Exp exp, Searchable doc) {
        if (exp instanceof ValueExp) {
            // Match a single token against the document's fields
            ValueExp valueExp = (ValueExp) exp;
            Token token = valueExp.getToken();
            String queryVal = token.getValue().toLowerCase();

            return doc.getSearchFields().stream().anyMatch(field -> {
                switch (token.getType()) {
                    case TAG:
                        return field.getType() == SearchField.Type.TAG
                                && field.getValue().equalsIgnoreCase(queryVal);
                    case KEYWORD:
                        return field.getType() == SearchField.Type.KEYWORD
                                && field.getValue().toLowerCase().contains(queryVal);
                    case YEAR:
                    case MONTH:
                    case TIME:
                        return field.getType() == SearchField.Type.TIME
                                && field.getValue().contains(queryVal);
                    default:
                        return false;
                }
            });

        } else if (exp instanceof AndExp) {
            // Logical AND: both sides must match
            AndExp andExp = (AndExp) exp;
            return evaluateExp(andExp.getLeft(), doc) && evaluateExp(andExp.getRight(), doc);
        } else if (exp instanceof OrExp) {
            // Logical OR: either side can match
            OrExp orExp = (OrExp) exp;
            return evaluateExp(orExp.getLeft(), doc) || evaluateExp(orExp.getRight(), doc);
        } else {
            return false;
        }
    }
}
