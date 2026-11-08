package com.urbantech.smartcity360.interpreter;

import java.util.Map;

/** AbstractExpression: every node of the parsed rule (terminal or non-terminal) implements this. */
public interface Expression {
    boolean interpret(Context context);

    /** Multi-line tree view for the UI. */
    String toTree(int depth);

    /** Collects variable name -> example literal used with it (for the UI). */
    void collectVariables(Map<String, String> out);

    static String branch(int depth, String label) {
        return (depth == 0 ? "" : "    ".repeat(depth - 1) + "+- ") + label + "\n";
    }
}
