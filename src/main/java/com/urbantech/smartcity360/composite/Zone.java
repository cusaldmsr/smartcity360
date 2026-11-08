package com.urbantech.smartcity360.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Composite: City, District and Street are all Zones. A Zone stores child components
 * and forwards every operation to them, so a command works at any level.
 */
public class Zone implements CityComponent {
    private final String id, name;
    private final ZoneType type;
    private final List<CityComponent> children = new ArrayList<>();

    public Zone(String id, String name, ZoneType type) {
        if (type.childType() == null) throw new IllegalArgumentException("A building is not a zone");
        this.id = id; this.name = name; this.type = type;
    }

    /** Child management exists only on Zone (the "safe" Composite variant). */
    public void add(CityComponent child) {
        if (child.getType() != type.childType())
            throw new IllegalArgumentException(type.getLabel() + " can only contain "
                    + type.childType().getLabel() + " items");
        children.add(child);
    }

    /** Removes a descendant by id, searching recursively. */
    public boolean remove(String childId) {
        if (children.removeIf(c -> c.getId().equals(childId))) return true;
        for (CityComponent c : children)
            if (c instanceof Zone z && z.remove(childId)) return true;
        return false;
    }

    public List<CityComponent> getChildren() { return Collections.unmodifiableList(children); }

    @Override public String getId() { return id; }
    @Override public String getName() { return name; }
    @Override public ZoneType getType() { return type; }

    @Override public void shutdownPower() { children.forEach(CityComponent::shutdownPower); }
    @Override public void restorePower() { children.forEach(CityComponent::restorePower); }

    @Override public double reportUsage() {
        return children.stream().mapToDouble(CityComponent::reportUsage).sum();
    }

    @Override public int countBuildings() {
        return children.stream().mapToInt(CityComponent::countBuildings).sum();
    }

    @Override public PowerStatus getPowerStatus() {
        if (children.isEmpty()) return PowerStatus.EMPTY;
        boolean anyOn = false, anyOff = false;
        for (CityComponent c : children) {
            PowerStatus s = c.getPowerStatus();
            if (s == PowerStatus.ON) anyOn = true;
            else if (s == PowerStatus.OFF) anyOff = true;
            else if (s == PowerStatus.PARTIAL) { anyOn = true; anyOff = true; }
        }
        if (anyOn && anyOff) return PowerStatus.PARTIAL;
        if (anyOff) return PowerStatus.OFF;
        if (anyOn) return PowerStatus.ON;
        return PowerStatus.EMPTY;
    }
}
