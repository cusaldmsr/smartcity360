package com.urbantech.smartcity360.flyweight;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Flyweight Factory: guarantees that equal configurations share one StreetLightType. */
public class StreetLightTypeFactory {
    private final Map<String, StreetLightType> cache = new HashMap<>();
    private long lookups = 0, hits = 0;

    public StreetLightType get(String model, int wattage, String bulbType, String schedule) {
        lookups++;
        String key = model + "|" + wattage + "|" + bulbType + "|" + schedule;
        StreetLightType type = cache.get(key);
        if (type != null) { hits++; return type; }
        type = new StreetLightType(model, wattage, bulbType, schedule);
        cache.put(key, type);
        return type;
    }

    public int typeCount() { return cache.size(); }
    public long getLookups() { return lookups; }
    public long getHits() { return hits; }
    public Map<String, StreetLightType> view() { return Collections.unmodifiableMap(cache); }
}
