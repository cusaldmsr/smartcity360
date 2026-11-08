package com.urbantech.smartcity360.interpreter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** A named city policy: DSL text plus its parsed expression tree. A TRUE result means a violation. */
public class PolicyRule {
    private final String name, ruleText, description;
    private final Expression expression;
    private final Map<String, String> variables = new LinkedHashMap<>();

    public PolicyRule(String name, String ruleText, String description) {
        this.name = name; this.ruleText = ruleText; this.description = description;
        this.expression = RuleParser.parse(ruleText);          // throws ParseException if invalid
        expression.collectVariables(variables);
    }

    public boolean violatedBy(Context ctx) { return expression.interpret(ctx); }

    public String getName() { return name; }
    public String getRuleText() { return ruleText; }
    public String getDescription() { return description; }
    public Expression getExpression() { return expression; }
    public String getVariableNames() { return String.join(", ", variables.keySet()); }
    public String getSampleContext() {
        return variables.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining(", "));
    }
}
