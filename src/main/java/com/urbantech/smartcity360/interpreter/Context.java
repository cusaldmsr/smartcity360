package com.urbantech.smartcity360.interpreter;

import java.util.HashMap;
import java.util.Map;

/** Context: the global information the interpreter reads (noise, time, zone, ...). */
public class Context {
    private final Map<String, Object> variables = new HashMap<>();

    public void set(String name, Object value) { variables.put(name.toLowerCase(), value); }

    public Object get(String name) {
        Object v = variables.get(name.toLowerCase());
        if (v == null) throw new EvaluationException("No value supplied for variable '" + name + "'");
        return v;
    }

    /** Parses "noise=75, time=23, zone=RESIDENTIAL" (commas or new lines). Numbers become Double. */
    public static Context fromText(String text) {
        Context ctx = new Context();
        if (text == null || text.isBlank()) return ctx;
        for (String part : text.split("[,\\r\\n]+")) {
            if (part.isBlank()) continue;
            int eq = part.indexOf('=');
            if (eq <= 0) throw new IllegalArgumentException("Context entry '" + part.trim() + "' must look like name=value");
            String name = part.substring(0, eq).trim();
            String value = part.substring(eq + 1).trim();
            if (name.isEmpty() || value.isEmpty())
                throw new IllegalArgumentException("Context entry '" + part.trim() + "' must look like name=value");
            if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                    || value.startsWith("'") && value.endsWith("'"))) {
                value = value.substring(1, value.length() - 1);
                ctx.set(name, value);
                continue;
            }
            try { ctx.set(name, Double.parseDouble(value)); }
            catch (NumberFormatException e) { ctx.set(name, value); }
        }
        return ctx;
    }
}
