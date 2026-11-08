package com.urbantech.smartcity360.interpreter;

import java.util.Map;

/** Non-terminal expression: true if either operand is true (short-circuit). */
public class OrExpression implements Expression {
    private final Expression left, right;
    public OrExpression(Expression left, Expression right) { this.left = left; this.right = right; }

    @Override public boolean interpret(Context c) { return left.interpret(c) || right.interpret(c); }
    @Override public void collectVariables(Map<String, String> out) { left.collectVariables(out); right.collectVariables(out); }
    @Override public String toTree(int depth) {
        return Expression.branch(depth, "OR") + left.toTree(depth + 1) + right.toTree(depth + 1);
    }
    @Override public String toString() { return "(" + left + " OR " + right + ")"; }
}
