package com.urbantech.smartcity360.interpreter;

public class LessOrEqualExpression extends ComparisonExpression {
    public LessOrEqualExpression(String variable, String literalText, Double literalNumber) {
        super(variable, literalText, literalNumber);
    }
    @Override protected boolean compareNumbers(double a, double b) { return a <= b; }
    @Override protected String symbol() { return "<="; }
    @Override protected String name() { return "LessOrEqual"; }
}
