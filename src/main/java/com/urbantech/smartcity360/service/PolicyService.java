package com.urbantech.smartcity360.service;

import com.urbantech.smartcity360.interpreter.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stores city policies in memory and evaluates DSL text on demand. Rules can change at runtime. */
public class PolicyService {
    private static final PolicyService INSTANCE = new PolicyService();
    public static PolicyService getInstance() { return INSTANCE; }

    public static final String DEFAULT_RULE = "noise > 70 AND (time >= 22 OR time < 6)";
    public static final String DEFAULT_CONTEXT = "noise=75, time=23";

    private final Map<String, PolicyRule> policies = new LinkedHashMap<>();

    /** Result of evaluating one rule in the playground. Errors are captured, never thrown to the UI. */
    public static class Evaluation {
        private final String ruleText, contextText;
        private String error, caret, normalized, tree;
        private Boolean result;
        private final Map<String, String> variables = new LinkedHashMap<>();
        Evaluation(String r, String c) { ruleText = r; contextText = c; }
        public String getRuleText() { return ruleText; }
        public String getContextText() { return contextText; }
        public String getError() { return error; }
        public String getCaret() { return caret; }
        public String getNormalized() { return normalized; }
        public String getTree() { return tree; }
        public Boolean getResult() { return result; }
        public Map<String, String> getVariables() { return variables; }
    }

    public static class CheckRow {
        private final String name, status, detail, badge;
        CheckRow(String name, String status, String detail, String badge) {
            this.name = name; this.status = status; this.detail = detail; this.badge = badge;
        }
        public String getName() { return name; }
        public String getStatus() { return status; }
        public String getDetail() { return detail; }
        public String getBadge() { return badge; }
    }

    private PolicyService() {
        save("Noise limit", DEFAULT_RULE, "Night-time noise above 70 dB (time is decimal hours, 23 = 11 pm)");
        save("Residential parking", "parkingHours > 2 AND zone == RESIDENTIAL", "Parking longer than 2 hours in a residential zone");
        save("Public event permit", "crowd > 500 AND permit != YES", "Large gathering without a permit");
        save("Air quality alert", "aqi > 150 OR (aqi > 100 AND sensitiveZone == YES)", "Unhealthy air, stricter near schools and hospitals");
    }

    public synchronized String save(String name, String ruleText, String description) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Policy name is required");
        name = name.trim();
        if (name.length() > 40) throw new IllegalArgumentException("Policy name is too long (max 40 characters)");
        PolicyRule rule;
        try { rule = new PolicyRule(name, flatten(ruleText), description == null ? "" : description.trim()); }
        catch (ParseException e) { throw new IllegalArgumentException("Rule not saved. Syntax error at position " + (e.getPosition() + 1) + ": " + e.getMessage()); }
        boolean existed = policies.containsKey(name);
        policies.put(name, rule);
        return "Policy \"" + name + "\" " + (existed ? "updated" : "added") + ". It is active immediately.";
    }

    public synchronized String delete(String name) {
        if (policies.remove(name) == null) throw new IllegalArgumentException("Unknown policy: " + name);
        return "Policy \"" + name + "\" deleted.";
    }

    public synchronized List<PolicyRule> list() { return new ArrayList<>(policies.values()); }
    public synchronized PolicyRule find(String name) { return policies.get(name); }

    public Evaluation evaluate(String ruleText, String contextText) {
        String text = flatten(ruleText);
        Evaluation ev = new Evaluation(text, contextText == null ? "" : contextText);
        Expression expr;
        try { expr = RuleParser.parse(text); }
        catch (ParseException e) {
            ev.error = "Syntax error at position " + (e.getPosition() + 1) + ": " + e.getMessage();
            ev.caret = " ".repeat(Math.max(0, e.getPosition())) + "^";
            return ev;
        }
        ev.normalized = expr.toString();
        ev.tree = expr.toTree(0);
        expr.collectVariables(ev.variables);
        try { ev.result = expr.interpret(Context.fromText(contextText)); }
        catch (EvaluationException | IllegalArgumentException e) { ev.error = "Cannot evaluate: " + e.getMessage(); }
        return ev;
    }

    /** Runs every saved policy against one context; policies lacking inputs are skipped, not failed. */
    public synchronized List<CheckRow> checkAll(String contextText) {
        Context ctx;
        try { ctx = Context.fromText(contextText); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("Cannot read context: " + e.getMessage()); }
        List<CheckRow> rows = new ArrayList<>();
        for (PolicyRule p : policies.values()) {
            try {
                boolean violated = p.violatedBy(ctx);
                rows.add(violated ? new CheckRow(p.getName(), "VIOLATION", p.getDescription(), "danger")
                                  : new CheckRow(p.getName(), "COMPLIANT", "Rule is false for this context", "success"));
            } catch (EvaluationException e) {
                rows.add(new CheckRow(p.getName(), "SKIPPED", e.getMessage(), "secondary"));
            }
        }
        return rows;
    }

    private static String flatten(String s) { return s == null ? "" : s.replaceAll("[\\r\\n]", " "); }
}
