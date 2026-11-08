package com.urbantech.smartcity360.interpreter;

import java.util.Map;

/** Non-terminal expression: negates its single operand. */
public class NotExpression implements Expression {
    private final Expression inner;
    public NotExpression(Expression inner) { this.inner = inner; }

    @Override public boolean interpret(Context c) { return !inner.interpret(c); }
    @Override public void collectVariables(Map<String, String> out) { inner.collectVariables(out); }
    @Override public String toTree(int depth) { return Expression.branch(depth, "NOT") + inner.toTree(depth + 1); }
    @Override public String toString() { return "NOT " + inner; }
}
