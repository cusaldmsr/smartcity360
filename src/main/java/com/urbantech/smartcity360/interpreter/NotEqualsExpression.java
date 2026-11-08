package com.urbantech.smartcity360.interpreter;

public class NotEqualsExpression extends ComparisonExpression {
    public NotEqualsExpression(String variable, String literalText, Double literalNumber) {
        super(variable, literalText, literalNumber);
    }
    @Override protected boolean compareNumbers(double a, double b) { return a != b; }
    @Override protected boolean compareText(String a, String b) { return !a.equalsIgnoreCase(b); }
    @Override protected String symbol() { return "!="; }
    @Override protected String name() { return "NotEquals"; }
}
