package com.urbantech.smartcity360.interpreter;

import java.util.Map;

/**
 * Terminal expressions: "variable <operator> value". They have no sub-expressions,
 * so they end the recursion. Each operator is its own subclass.
 */
public abstract class ComparisonExpression implements Expression {
    protected final String variable;
    protected final String literalText;
    protected final Double literalNumber;   // null when the literal is text

    protected ComparisonExpression(String variable, String literalText, Double literalNumber) {
        this.variable = variable.toLowerCase();
        this.literalText = literalText;
        this.literalNumber = literalNumber;
    }

    @Override
    public boolean interpret(Context context) {
        Object value = context.get(variable);
        if (literalNumber != null) return compareNumbers(toNumber(value), literalNumber);
        return compareText(String.valueOf(value), literalText);
    }

    private double toNumber(Object value) {
        if (value instanceof Double d) return d;
        try { return Double.parseDouble(String.valueOf(value)); }
        catch (NumberFormatException e) {
            throw new EvaluationException("Variable '" + variable + "' must be a number but was '" + value + "'");
        }
    }

    protected abstract boolean compareNumbers(double actual, double expected);
    protected boolean compareText(String actual, String expected) {
        throw new EvaluationException("Operator " + symbol() + " only works with numbers, but '"
                + expected + "' is text");
    }
    protected abstract String symbol();
    protected abstract String name();

    @Override public void collectVariables(Map<String, String> out) { out.putIfAbsent(variable, literalText); }
    @Override public String toTree(int depth) { return Expression.branch(depth, name() + "  " + this); }
    @Override public String toString() { return variable + " " + symbol() + " " + literalText; }
}
